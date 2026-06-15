package ca.runster

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.ui.Views.MonsterScreen
import ca.runster.ui.viewmodels.HomeViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MonsterScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun monsterScreen_displaysCorrectly() {
        rule.setContent {
            MonsterScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("monsterScreenColumn").assertExists()
        rule.onNodeWithTag("monsterMoodText").assertExists()
        rule.onNodeWithTag("monsterDisplay").assertExists()
    }


    @Test
    fun monsterScreen_displaysMonsterImage() {
        rule.setContent {
            MonsterScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("monsterDisplay")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun monsterScreen_displaysManualEntryStatus() {
        rule.setContent {
            MonsterScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("manualEntryStatus")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun monsterScreen_addManualRunButtonIsClickable() {
        rule.setContent {
            MonsterScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("addManualRunButton")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()
    }


}

