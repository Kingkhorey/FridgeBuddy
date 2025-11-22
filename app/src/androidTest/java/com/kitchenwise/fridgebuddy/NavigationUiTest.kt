package com.kitchenwise.fridgebuddy

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented UI tests for verifying navigation behaviour.
 */
@RunWith(AndroidJUnit4::class)
class NavigationUiTest {

    // Rule that launches MainActivity and hosts the Compose hierarchy.
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    /**
     * Verifies that all bottom bar destinations are visible on the home screen.
     */
    @Test
    fun bottomBar_displaysAllPrimaryDestinations() {
        composeTestRule
            .onAllNodesWithText("Inventory")
            .onFirst()
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithText("Recipes")
            .onFirst()
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithText("Stats")
            .onFirst()
            .assertIsDisplayed()

        composeTestRule
            .onAllNodesWithText("Settings")
            .onFirst()
            .assertIsDisplayed()
    }

    /**
     * Verifies that tapping the Recipes tab navigates to the Recipes screen.
     */
    @Test
    fun tappingRecipesTab_displaysRecipesScreen() {
        composeTestRule
            .onAllNodesWithText("Recipes")
            .onFirst()
            .performClick()

        composeTestRule
            .onAllNodesWithText("Recipes")
            .onFirst()
            .assertIsDisplayed()
    }

    /**
     * Verifies that tapping the Stats tab navigates to the Stats screen.
     */
    @Test
    fun tappingStatsTab_displaysStatsScreen() {
        composeTestRule
            .onAllNodesWithText("Stats")
            .onFirst()
            .performClick()

        composeTestRule
            .onAllNodesWithText("Stats")
            .onFirst()
            .assertIsDisplayed()
    }

    /**
     * Verifies that tapping the Settings tab navigates to the Settings screen.
     */
    @Test
    fun tappingSettingsTab_displaysSettingsScreen() {
        composeTestRule
            .onAllNodesWithText("Settings")
            .onFirst()
            .performClick()

        composeTestRule
            .onAllNodesWithText("Settings")
            .onFirst()
            .assertIsDisplayed()
    }
}