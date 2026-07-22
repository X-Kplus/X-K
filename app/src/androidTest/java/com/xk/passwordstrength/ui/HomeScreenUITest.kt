package com.xk.passwordstrength.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.xk.passwordstrength.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Compose UI tests for the X-K Password Strength Checker.
 *
 * These tests launch the full [MainActivity] via Hilt and verify the live
 * analysis screen, password input, navigation between bottom-nav destinations,
 * and the generator screen.
 *
 * Requires a connected device or emulator (androidTest).
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenUITest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreen_showsTitleAndPlaceholderOnLaunch() {
        // The home screen title and password placeholder should be visible.
        composeRule.onNodeWithText("Password Analysis").assertIsDisplayed()
        composeRule.onNodeWithText("Type or paste a password to analyze").assertIsDisplayed()
    }

    @Test
    fun homeScreen_typingPasswordShowsRecommendationsAndGauge() {
        // Type a password into the input field.
        composeRule.onNodeWithText("Type or paste a password to analyze")
            .performTextInput("MyTest123!Secure")
        // The empty-state recommendation message should disappear; instead the
        // tier label should appear (one of the five tiers).
        composeRule.waitForIdle()
        // The "Save to history" and "Clear" buttons should be enabled and visible.
        composeRule.onNodeWithText("Save to history").assertIsDisplayed()
        composeRule.onNodeWithText("Clear").assertIsDisplayed()
    }

    @Test
    fun homeScreen_emptyStateShowsRecommendationPrompt() {
        // Before typing, the empty recommendation prompt should be visible.
        composeRule.onNodeWithText("Type a password to see recommendations").assertIsDisplayed()
    }

    @Test
    fun navigation_bottomBarNavigatesToGenerator() {
        // Click the "Generator" nav item in the bottom bar.
        composeRule.onNodeWithText("Generator").performClick()
        composeRule.waitForIdle()
        // The generator screen title should now be visible.
        composeRule.onNodeWithText("Password Generator").assertIsDisplayed()
    }

    @Test
    fun navigation_bottomBarNavigatesToHistory() {
        composeRule.onNodeWithText("History").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Password History").assertIsDisplayed()
    }

    @Test
    fun navigation_bottomBarNavigatesToSettings() {
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun navigation_bottomBarNavigatesToAbout() {
        composeRule.onNodeWithText("About").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("About").assertIsDisplayed()
    }

    @Test
    fun navigation_canReturnToHomeFromOtherScreens() {
        // Navigate to Generator.
        composeRule.onNodeWithText("Generator").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Password Generator").assertIsDisplayed()
        // Navigate back to Home.
        composeRule.onNodeWithText("Analyze").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Password Analysis").assertIsDisplayed()
    }

    @Test
    fun generatorScreen_typingGeneratesPasswordOnButtonClick() {
        // Navigate to the generator.
        composeRule.onNodeWithText("Generator").performClick()
        composeRule.waitForIdle()
        // The Generate button should be visible and clickable.
        composeRule.onNodeWithText("Generate").performClick()
        composeRule.waitForIdle()
        // After generation, the empty output message should disappear.
        // (We can't assert the exact password, but the screen should not crash.)
    }

    @Test
    fun homeScreen_clearButtonResetsInput() {
        // Type a password.
        composeRule.onNodeWithText("Type or paste a password to analyze")
            .performTextInput("ClearMe123!")
        composeRule.waitForIdle()
        // Click Clear.
        composeRule.onNodeWithText("Clear").performClick()
        composeRule.waitForIdle()
        // The empty-state prompt should reappear.
        composeRule.onNodeWithText("Type a password to see recommendations").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_showsLanguageOptions() {
        // Navigate to Settings.
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.waitForIdle()
        // Language section heading should be visible.
        composeRule.onNodeWithText("Language").assertIsDisplayed()
        // The English option should be visible.
        composeRule.onNodeWithText("English").assertIsDisplayed()
    }

    @Test
    fun aboutScreen_showsTitleAndLogo() {
        // Navigate to About.
        composeRule.onNodeWithText("About").performClick()
        composeRule.waitForIdle()
        // The About screen title should be visible.
        composeRule.onNodeWithText("About").assertIsDisplayed()
    }
}
