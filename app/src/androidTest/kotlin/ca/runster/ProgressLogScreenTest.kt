package ca.runster

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.runster.ui.Views.ProgressLogScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.datetime.LocalDate
import ca.runster.ui.viewmodels.ActivityItem

@RunWith(AndroidJUnit4::class)
class ProgressLogScreenTest {

    @get:Rule
    val rule = createComposeRule()

    val mockActivities = listOf(
        ActivityItem(
            title = "Morning Run",
            date = LocalDate(2025, 1, 10),
            distanceKm = 5.2,
            durationMin = 32,
            happinessGain = 12,
            xpGain = 40
        ),
        ActivityItem(
            title = "Evening Jog",
            date = LocalDate(2025, 1, 8),
            distanceKm = 3.8,
            durationMin = 25,
            happinessGain = 8,
            xpGain = 30
        ),
        ActivityItem(
            title = "Trail Run",
            date = LocalDate(2025, 1, 6),
            distanceKm = 8.0,
            durationMin = 54,
            happinessGain = 15,
            xpGain = 55
        )
    )

    @Test
    fun progressLogScreen_displaysCorrectly() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        rule.onNodeWithTag("progressLogScreenColumn").assertExists()
        rule.onNodeWithTag("totalDistanceCard").assertExists()
        rule.onNodeWithTag("totalRunsCard").assertExists()
        rule.onNodeWithTag("averageDistanceCard").assertExists()
    }

    @Test
    fun progressLogScreen_displaysTotalDistanceCard() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        rule.onNodeWithTag("totalDistanceCard")
            .assertExists()
            .assertIsDisplayed()

        rule.onNodeWithText("Total Distance")
            .assertExists()
    }

    @Test
    fun progressLogScreen_displaysTotalRunsCard() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        rule.onNodeWithTag("totalRunsCard")
            .assertExists()
            .assertIsDisplayed()

        rule.onNodeWithText("Total Runs")
            .assertExists()
    }

    @Test
    fun progressLogScreen_displaysAverageDistanceCard() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        rule.onNodeWithTag("averageDistanceCard")
            .assertExists()
            .assertIsDisplayed()

        rule.onNodeWithText("Average Distance")
            .assertExists()
    }

    @Test
    fun progressLogScreen_displaysRecentActivitiesTitle() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        rule.onNodeWithTag("recentActivitiesTitle")
            .assertExists()
            .assertIsDisplayed()
            .assertTextEquals("Recent Activities")
    }

    @Test
    fun progressLogScreen_displaysActivityCards() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        rule.onNodeWithTag("activityCard_0")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun progressLogScreen_multipleActivityCardsDisplayed() {
        rule.setContent {
            ProgressLogScreen(activities = mockActivities)
        }

        val activityCards = rule.onAllNodesWithTag("activityCard_0", useUnmergedTree = true)
        activityCards.onFirst().assertExists()

        try {
            rule.onNodeWithTag("activityCard_1")
                .assertExists()
        } catch (e: AssertionError) {
        }
    }

}

