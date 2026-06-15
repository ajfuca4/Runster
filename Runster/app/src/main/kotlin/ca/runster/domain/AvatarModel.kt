package ca.runster.domain

import java.time.Instant

class AvatarModel {
    private val avatars: MutableMap<String, Avatar> = mutableMapOf()

    private fun levelFor(xp: Int): Int = 1 + xp / 100

    fun get(userId: String): Avatar =
        avatars[userId] ?: Avatar(userId, level = 1, xp = 0,100.toFloat(), mood = AvatarMood.NEUTRAL, lastUpdated = Instant.now(), 1,)

    fun applyWeekly(userId: String, goal: WeeklyGoal, happiness: Float) {
        val current = get(userId)
        val gainedXp = (goal.completedKm * 10).toInt()
        val newXp = (current.xp + gainedXp).coerceAtLeast(0)
        val newLevel = levelFor(newXp)
        val mood = when (happiness) {
            in 70f..100f -> AvatarMood.HAPPY
            in 40f..69f -> AvatarMood.NEUTRAL
            else -> AvatarMood.TIRED
        }
        avatars[userId] = current.copy(level = newLevel, xp = newXp, mood = mood, lastUpdated = Instant.now())
    }
}
