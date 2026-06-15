package ca.runster.data.repositories

import ca.runster.data.dao.IAvatarDao
import ca.runster.domain.Avatar
import ca.runster.domain.AvatarModel
import ca.runster.domain.WeeklyGoal

class AvatarRepository(
    private val avatarDao: IAvatarDao,
    private val avatarModel: AvatarModel = AvatarModel()
) : IAvatarRepository {
    
    override suspend fun getAvatar(userId: String): Avatar {

        val avatar = avatarDao.get(userId).getOrNull()
        return avatar ?: avatarModel.createDefaultAvatar(userId) 
    }
    
    override suspend fun saveAvatar(avatar: Avatar) {
        avatarDao.upsert(avatar).getOrThrow()
    }
    
    override suspend fun applyWeeklyProgress(userId: String, goal: WeeklyGoal, happiness: Float) {
        //get current avatar from DAO
        val current = avatarDao.get(userId).getOrNull() ?: avatarModel.createDefaultAvatar(userId) 
        //use domain model for business logic 
        val updated = avatarModel.applyWeeklyProgress(current, goal, happiness)
        //persist updated avatar from dao 
        avatarDao.upsert(updated).getOrThrow()
    }
}
