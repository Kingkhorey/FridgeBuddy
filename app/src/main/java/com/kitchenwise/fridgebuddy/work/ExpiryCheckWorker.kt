package com.kitchenwise.fridgebuddy.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kitchenwise.fridgebuddy.R
import com.kitchenwise.fridgebuddy.data.repository.FoodRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * WorkManager task that checks for items expiring soon and raises notifications.
 *
 * This worker runs in the background and uses the repository to access
 * the current inventory snapshot.
 */
@HiltWorker
class ExpiryCheckWorker @AssistedInject constructor(
    // Application context supplied by WorkManager.
    @Assisted appContext: Context,
    // Worker parameters supplied by WorkManager.
    @Assisted workerParams: WorkerParameters,
    // Repository providing access to local items and related logic.
    private val foodRepository: FoodRepository
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        // Number of calendar days ahead to include in the reminder window.
        const val DAYS_AHEAD: Long = 3L

        // Milliseconds in one day, kept as a constant for clarity.
        private const val MILLIS_PER_DAY: Long = 86_400_000L

        // Identifier for the notification channel used for expiry reminders.
        private const val NOTIFICATION_CHANNEL_ID: String = "expiry_reminders"

        // Numeric identifier used to post the notification.
        private const val NOTIFICATION_ID: Int = 1001
    }

    /**
     * Executes the background check for expiring items.
     *
     * @return [Result.success] when the work finishes without error.
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result {
        // Calculates the time window for upcoming expiries.
        val now = System.currentTimeMillis()
        val windowEnd = now + DAYS_AHEAD * MILLIS_PER_DAY

        // Retrieves items that are due to expire within the configured window.
        val expiringItems = foodRepository.getItemsExpiringBetweenSnapshot(
            fromTimestamp = now,
            toTimestamp = windowEnd
        )

        // Exits early when there is nothing to report.
        if (expiringItems.isEmpty()) {
            return Result.success()
        }

        // Builds a concise message summarising the expiring items.
        val firstItemName = expiringItems.first().name
        val remainingCount = expiringItems.size - 1
        val title = applicationContext.getString(R.string.notification_expiry_title)

        val contentText = if (remainingCount > 0) {
            // Message for multiple items.
            applicationContext.getString(
                R.string.notification_expiry_multiple,
                firstItemName,
                remainingCount
            )
        } else {
            // Message for a single item.
            applicationContext.getString(
                R.string.notification_expiry_single,
                firstItemName
            )
        }

        // Ensures that the notification channel exists on Android O and above.
        createNotificationChannelIfNeeded()

        // Builds the notification instance.
        val notification = NotificationCompat.Builder(
            applicationContext,
            NOTIFICATION_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_fridge_logo)
            .setContentTitle(title)
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        // Dispatches the notification using the system's notification manager.
        val notificationManager = NotificationManagerCompat.from(applicationContext)

        // Checks the POST_NOTIFICATIONS permission on Android 13+ before posting.
        if (
            ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return Result.success()
        }

        notificationManager.notify(NOTIFICATION_ID, notification)

        return Result.success()
    }

    /**
     * Creates the notification channel for expiry reminders if required.
     *
     * This operation is ignored on platforms earlier than Android O.
     */
    private fun createNotificationChannelIfNeeded() {
        // Channel creation is only necessary on Android O and above.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = applicationContext.getString(
                R.string.notification_channel_expiry_name
            )
            val channelDescription = applicationContext.getString(
                R.string.notification_channel_expiry_description
            )

            val importance = NotificationManager.IMPORTANCE_DEFAULT

            // Constructs a channel object with descriptive metadata.
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                channelName,
                importance
            ).apply {
                description = channelDescription
            }

            val notificationManager = applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            notificationManager.createNotificationChannel(channel)
        }
    }
}