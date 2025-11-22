package com.kitchenwise.fridgebuddy.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Top app bar used across FridgeBuddy screens.
 *
 * This composable supports an optional back navigation button and
 * displays a centered title.
 *
 * @param title text shown as the app bar title.
 * @param modifier modifier instance applied to the app bar.
 * @param onBackClick callback invoked when the back icon is pressed,
 *                    or null when no back icon should be shown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FridgeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            // Shows a back arrow only when a handler is provided.
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null
                    )
                }
            }
        }
    )
}