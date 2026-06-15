package ca.runster.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.datetime.Instant

/**
 * Challenge status enum - represents the state of a challenge
 */
@Serializable
enum class ChallengeStatus {
    PENDING,    // Challenge sent but not yet accepted
    ACTIVE,     // Challenge is ongoing
    COMPLETED,  // Challenge has ended (has a winner)
    DECLINED,   // Challenge was declined by the challenged user
    CANCELLED   // Challenge was cancelled by the challenger
}

/**
 * Challenge type enum - represents what metric the challenge uses
 */
@Serializable
enum class ChallengeType {
    DISTANCE,       // Total distance in km
    DURATION,       // Total running time in minutes
    RUNS_COUNT,     // Number of runs completed
    STREAK          // Consecutive days running
}

/**
 * Challenge entity - represents a challenge between two users
 */
@Serializable
data class Challenge(
    val id: String,
    @SerialName("challenger_id")
    val challengerId: String,
    @SerialName("challenged_id")
    val challengedId: String,
    @SerialName("challenge_type")
    val challengeType: ChallengeType = ChallengeType.DISTANCE,
    @SerialName("target_value")
    val targetValue: Double,  // e.g., 50.0 for 50km
    @SerialName("challenger_progress")
    val challengerProgress: Double = 0.0,
    @SerialName("challenged_progress")
    val challengedProgress: Double = 0.0,
    val status: ChallengeStatus = ChallengeStatus.PENDING,
    @SerialName("winner_id")
    val winnerId: String? = null,
    @SerialName("created_at")
    val createdAt: Instant,
    @SerialName("start_date")
    val startDate: Instant? = null,
    @SerialName("end_date")
    val endDate: Instant? = null,
    @SerialName("duration_days")
    val durationDays: Int = 7,  // Challenge duration in days
    @SerialName("challenger_name")
    val challengerName: String? = null,
    @SerialName("challenged_name")
    val challengedName: String? = null,
    @SerialName("challenger_avatar")
    val challengerAvatar: Int = 1,
    @SerialName("challenged_avatar")
    val challengedAvatar: Int = 1
)

/**
 * UI-friendly challenge representation with computed properties
 */
data class ChallengeUI(
    val challenge: Challenge,
    val isChallenger: Boolean,
    val opponentName: String,
    val opponentAvatar: Int,
    val myProgress: Double,
    val opponentProgress: Double,
    val progressPercentage: Float,
    val opponentProgressPercentage: Float,
    val isWinning: Boolean,
    val daysRemaining: Int?,
    val statusText: String,
    val canRespond: Boolean  // For pending challenges received
) {
    val typeLabel: String get() = when (challenge.challengeType) {
        ChallengeType.DISTANCE -> "Distance Challenge"
        ChallengeType.DURATION -> "Time Challenge"
        ChallengeType.RUNS_COUNT -> "Runs Challenge"
        ChallengeType.STREAK -> "Streak Challenge"
    }
    
    val targetLabel: String get() = when (challenge.challengeType) {
        ChallengeType.DISTANCE -> "${challenge.targetValue.toInt()} km"
        ChallengeType.DURATION -> "${challenge.targetValue.toInt()} min"
        ChallengeType.RUNS_COUNT -> "${challenge.targetValue.toInt()} runs"
        ChallengeType.STREAK -> "${challenge.targetValue.toInt()} days"
    }
    
    val myProgressLabel: String get() = when (challenge.challengeType) {
        ChallengeType.DISTANCE -> String.format("%.1f km", myProgress)
        ChallengeType.DURATION -> "${myProgress.toInt()} min"
        ChallengeType.RUNS_COUNT -> "${myProgress.toInt()} runs"
        ChallengeType.STREAK -> "${myProgress.toInt()} days"
    }
    
    val opponentProgressLabel: String get() = when (challenge.challengeType) {
        ChallengeType.DISTANCE -> String.format("%.1f km", opponentProgress)
        ChallengeType.DURATION -> "${opponentProgress.toInt()} min"
        ChallengeType.RUNS_COUNT -> "${opponentProgress.toInt()} runs"
        ChallengeType.STREAK -> "${opponentProgress.toInt()} days"
    }
}

