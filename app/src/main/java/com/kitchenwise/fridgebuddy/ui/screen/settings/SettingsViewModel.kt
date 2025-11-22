package com.kitchenwise.fridgebuddy.ui.screen.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Minimum number of days allowed before expiry for reminder configuration.
private const val MIN_NOTIFICATION_DAYS: Int = 1

// Maximum number of days allowed before expiry for reminder configuration.
private const val MAX_NOTIFICATION_DAYS: Int = 14

/**
 * UI state container for the settings screen.
 *
 * This state tracks theme preferences and notification configuration.
 */
data class SettingsUiState(
    // Flag indicating whether dark theme is preferred.
    val darkThemeEnabled: Boolean = false,
    // Flag indicating whether expiry reminders are enabled.
    val notificationsEnabled: Boolean = true,
    // Number of days before expiry when reminders should be raised.
    val notificationDaysBeforeExpiry: Int = 3
)

/**
 * ViewModel responsible for managing in-memory application settings.
 *
 * These settings can later be wired to a persistent store such as DataStore.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    // Backing state flow for settings.
    private val _uiState: MutableStateFlow<SettingsUiState> =
        MutableStateFlow(SettingsUiState())

    // Public read-only view of the settings state.
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    /**
     * Toggles the dark theme preference.
     */
    fun onToggleDarkTheme() {
        _uiState.update { current ->
            current.copy(darkThemeEnabled = !current.darkThemeEnabled)
        }
    }

    /**
     * Toggles whether notifications are enabled.
     */
    fun onToggleNotifications() {
        _uiState.update { current ->
            current.copy(notificationsEnabled = !current.notificationsEnabled)
        }
    }

    /**
     * Updates the desired number of days before expiry for reminders.
     *
     * @param value new numeric value requested by the user.
     */
    fun onNotificationDaysChange(value: Int) {
        val normalised = value
            .coerceAtLeast(MIN_NOTIFICATION_DAYS)
            .coerceAtMost(MAX_NOTIFICATION_DAYS)

        _uiState.update { current ->
            current.copy(notificationDaysBeforeExpiry = normalised)
        }
    }
}