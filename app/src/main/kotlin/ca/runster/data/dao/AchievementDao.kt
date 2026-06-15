package ca.runster.data.dao

import ca.runster.data.SupabaseClient
import ca.runster.domain.Achievement
import ca.runster.domain.UserAchievement
import io.github.jan.supabase.postgrest.from
import kotlinx.datetime.Clock

class AchievementDao : IAchievementDao {
    private val supabase = SupabaseClient.client

    override suspend fun getAllAchievements(): List<Achievement> {
        return try {
            supabase.from("achievements")
                .select()
                .decodeList<Achievement>()
                .sortedBy { it.sortOrder }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getAchievementById(id: String): Achievement? {
        return try {
            supabase.from("achievements")
                .select {
                    filter { eq("id", id) }
                }
                .decodeSingleOrNull<Achievement>()
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getUserAchievements(userId: String): List<UserAchievement> {
        return try {
            supabase.from("user_achievements")
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<UserAchievement>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun unlockAchievement(userId: String, achievementId: String): Boolean {
        return try {
            if (isAchievementUnlocked(userId, achievementId)) {
                return false
            }
            
            val userAchievement = mapOf(
                "user_id" to userId,
                "achievement_id" to achievementId,
                "unlocked_at" to Clock.System.now().toString()
            )
            
            supabase.from("user_achievements")
                .insert(userAchievement)
            
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun isAchievementUnlocked(userId: String, achievementId: String): Boolean {
        return try {
            val result = supabase.from("user_achievements")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("achievement_id", achievementId)
                    }
                }
                .decodeList<UserAchievement>()
            
            result.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getUnlockedCount(userId: String): Int {
        return try {
            supabase.from("user_achievements")
                .select {
                    filter { eq("user_id", userId) }
                }
                .decodeList<UserAchievement>()
                .size
        } catch (e: Exception) {
            0
        }
    }
}




