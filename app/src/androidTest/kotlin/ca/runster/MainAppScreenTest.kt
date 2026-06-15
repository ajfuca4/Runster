package ca.runster

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.ui.Views.MainAppScreen
import ca.runster.ui.viewmodels.HomeViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainAppScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun mainAppScreen_displaysCorrectly() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("topBarTitle").assertExists()
        rule.onNodeWithTag("bottomNavigationBar").assertExists()
        rule.onNodeWithTag("horizontalPager").assertExists()
    }

    @Test
    fun mainAppScreen_displaysTopBarTitle() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("topBarTitle")
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals("Monster")
    }

    @Test
    fun mainAppScreen_bottomNavigationBarExists() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("bottomNavigationBar")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun mainAppScreen_bottomNavItemsAreClickable() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("bottomNavItem_0")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()

        rule.onNodeWithTag("bottomNavItem_1")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()

        rule.onNodeWithTag("bottomNavItem_2")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun mainAppScreen_navigateToProgressLogScreen() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("bottomNavItem_3")
            .performClick()

        rule.waitForIdle()

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Progress Log")
    }

    @Test
    fun mainAppScreen_navigateToMonsterScreen() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("bottomNavItem_2")
            .performClick()

        rule.waitForIdle()

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Monster")
    }

    @Test
    fun mainAppScreen_navigateToFriendsScreen() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("bottomNavItem_0")
            .performClick()

        rule.waitForIdle()

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Friends")
    }

    @Test
    fun mainAppScreen_navigationUpdatesTitle() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Monster")

        rule.onNodeWithTag("bottomNavItem_3")
            .performClick()
        rule.waitForIdle()

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Progress Log")

        rule.onNodeWithTag("bottomNavItem_0")
            .performClick()
        rule.waitForIdle()

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Friends")

        rule.onNodeWithTag("bottomNavItem_2")
            .performClick()
        rule.waitForIdle()

        rule.onNodeWithTag("topBarTitle")
            .assertTextEquals("Monster")
    }

    @Test
    fun mainAppScreen_horizontalPagerExists() {
        rule.setContent {
            MainAppScreen(viewModel = HomeViewModel())
        }

        rule.onNodeWithTag("horizontalPager")
            .assertExists()
    }
}

