package ca.runster

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.ui.Views.ChallengesScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChallengesScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun challengesScreen_displaysCorrectly() {
        rule.setContent {
            ChallengesScreen()
        }

        rule.onNodeWithTag("challengesScreenColumn").assertExists()
    }

    @Test
    fun challengesScreen_displaysActiveTab() {
        rule.setContent {
            ChallengesScreen()
        }

        rule.onNodeWithText("Active")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun challengesScreen_displaysCompletedTab() {
        rule.setContent {
            ChallengesScreen()
        }

        rule.onNodeWithText("Completed")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun challengesScreen_activeTabIsClickable() {
        rule.setContent {
            ChallengesScreen()
        }

        rule.onNodeWithText("Active")
            .assertExists()
            .assertHasClickAction()
    }

    @Test
    fun challengesScreen_completedTabIsClickable() {
        rule.setContent {
            ChallengesScreen()
        }

        rule.onNodeWithText("Completed")
            .assertExists()
            .assertHasClickAction()
    }

}

