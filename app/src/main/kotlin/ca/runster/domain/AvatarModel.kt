package ca.runster.domain

import kotlinx.datetime.Instant
import kotlinx.datetime.Clock

/**
 * Domain model for avatar business logic.
 * Contains pure business logic operations - no storage.
 */
class AvatarModel {
    // Business logic: calculates level from XP
    private fun levelFor(xp: Int): Int = 1 + xp / 100

    /**
     * Creates a default avatar for a user.
     * Pure business logic - factory method.
     */
    fun createDefaultAvatar(userId: String): Avatar {
        return Avatar(
            userId = userId,
            level = 1,
            xp = 0,
            happiness = 50f,
            mood = AvatarMood.NEUTRAL,
            lastUpdated = Clock.System.now(),
            avatarNumber = 1,
            energy = 50
        )
    }

    /**
     * Business logic: applies weekly progress to an avatar.
     * Pure business logic - accepts data as parameters and returns computed result.
     */
    fun applyWeeklyProgress(current: Avatar, goal: WeeklyGoal, happiness: Float): Avatar {
        val gainedXp = (goal.completedKm * 10).toInt()
        val newXp = (current.xp + gainedXp).coerceAtLeast(0)
        val newLevel = levelFor(newXp)
        val mood = when (happiness) {
            in 70f..100f -> AvatarMood.HAPPY
            in 40f..69f -> AvatarMood.NEUTRAL
            else -> AvatarMood.TIRED
        }
        return current.copy(
            level = newLevel,
            xp = newXp,
            mood = mood,
            lastUpdated = Clock.System.now(),
            happiness = happiness
        )
    }
}
