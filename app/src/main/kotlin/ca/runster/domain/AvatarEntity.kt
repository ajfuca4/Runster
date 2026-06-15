package ca.runster.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.datetime.Instant

@Serializable
data class Avatar(
    @SerialName("user_id")
    val userId: String,
    val level: Int,
    val xp: Int,
    val happiness: Float,
    val mood: AvatarMood,
    @SerialName("last_updated")
    val lastUpdated: Instant,
    @SerialName("avatar_number")
    val avatarNumber: Int,
    val energy: Int = 50
)
