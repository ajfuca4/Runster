package ca.runster

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.ui.Views.FriendsScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FriendsScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun friendsScreen_displaysCorrectly() {
        rule.setContent {
            FriendsScreen()
        }

        rule.onNodeWithTag("friendsScreenColumn").assertExists()
        rule.onNodeWithTag("searchFriendsTextField").assertExists()
        rule.onNodeWithTag("addFriendButton").assertExists()
        rule.onNodeWithTag("friendsList").assertExists()
    }

    @Test
    fun friendsScreen_searchTextFieldIsDisplayed() {
        rule.setContent {
            FriendsScreen()
        }

        rule.onNodeWithTag("searchFriendsTextField")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun friendsScreen_addFriendButtonIsClickable() {
        rule.setContent {
            FriendsScreen()
        }

        rule.onNodeWithTag("addFriendButton")
            .assertExists()
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()
    }

}

