package com.kitchenwise.fridgebuddy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kitchenwise.fridgebuddy.domain.model.FoodItem

/**
 * Card component that displays a single [FoodItem] in the inventory list.
 *
 * The card shows name, category, location and a simple expiry indicator.
 *
 * @param item domain level food item to display.
 * @param daysUntilExpiry number of whole days until expiry, negative when expired.
 * @param modifier modifier instance applied to the card.
 * @param onClick callback invoked when the card is tapped.
 */
@Composable
fun ItemCard(
    item: FoodItem,
    daysUntilExpiry: Long,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Determines the colour of the status indicator based on time to expiry.
    val statusColor = when {
        daysUntilExpiry < 0L -> MaterialTheme.colorScheme.error
        daysUntilExpiry <= 2L -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }

    // Builds a human readable label describing the expiry state.
    val expiryLabel = when {
        daysUntilExpiry < 0L -> "Expired"
        daysUntilExpiry == 0L -> "Expires today"
        daysUntilExpiry == 1L -> "Expires in 1 day"
        else -> "Expires in $daysUntilExpiry days"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${item.category}  •  ${item.location}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = expiryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(0.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular indicator that reflects the freshness status.
                Spacer(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusColor)
                        .height(12.dp)
                        .fillMaxWidth(fraction = 0.08f)
                )
            }
        }
    }
}