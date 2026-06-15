package ca.runster.domain

import java.time.Instant

data class Avatar(
    val userId: String,
    val level: Int,
    val xp: Int,
    val happiness: Float,
    val mood: AvatarMood,
    val lastUpdated: Instant,
    val avatarNumber: Int
)
