package com.kitchenwise.fridgebuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main entry activity for the FridgeBuddy application.
 *
 * This activity hosts the root composable and delegates lifecycle
 * concerns to the Android framework.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * Standard activity creation callback.
     *
     * This method sets the Compose content to [FridgeBuddyAppRoot].
     *
     * @param savedInstanceState previously saved instance state bundle.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FridgeBuddyAppRoot()
        }
    }
}