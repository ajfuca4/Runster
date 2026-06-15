package ca.runster.data.repositories

import ca.runster.domain.Avatar
import ca.runster.domain.WeeklyGoal

interface IAvatarRepository {
    suspend fun getAvatar(userId: String): Avatar
    suspend fun saveAvatar(avatar: Avatar)
    suspend fun applyWeeklyProgress(userId: String, goal: WeeklyGoal, happiness: Float)
} 
