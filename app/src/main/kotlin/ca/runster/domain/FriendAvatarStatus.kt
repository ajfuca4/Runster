package ca.runster.domain

import kotlinx.datetime.Instant

data class FriendAvatarStatus(
    val userId: String,
    val displayName: String,
    val level: Int,
    val xp: Int,
    val mood: AvatarMood,
    val lastUpdated: Instant
)
