package ca.runster.domain

import kotlinx.serialization.Serializable

//where the activity data came from
@Serializable
enum class ActivitySource { STRAVA, MANUAL }

// weekly goal completion status
@Serializable
enum class GoalStatus { BEHIND, ON_TRACK, ACHIEVED }

//monster mood affects which sprite is shown
@Serializable
enum class AvatarMood { TIRED, NEUTRAL, HAPPY }

