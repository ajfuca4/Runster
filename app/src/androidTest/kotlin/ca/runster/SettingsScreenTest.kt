package ca.runster

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.ui.Views.SettingsScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun settingsScreen_displaysCorrectly() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithTag("settingsScreenColumn").assertExists()
        rule.onNodeWithTag("logoutButton").assertExists()
    }

    @Test
    fun settingsScreen_displaysUserInformationSection() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithText("User Information")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysAppearanceSection() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithText("Appearance")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysThemeSection() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithText("Theme")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysAccountSection() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithText("Account")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_logoutButtonIsClickable() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithTag("logoutButton")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun settingsScreen_logoutButtonShowsConfirmationOnClick() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithTag("logoutButton")
            .performClick()

        rule.onNodeWithText("Are you sure you want to log out?")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysAppVersion() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithText("Runster v1.0")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_themeOptionsExist() {
        rule.setContent {
            SettingsScreen()
        }

        rule.onNodeWithText("Light")
            .assertExists()
        rule.onNodeWithText("Dark")
            .assertExists()
        rule.onNodeWithText("Automatic (System Default)")
            .assertExists()
    }
}



