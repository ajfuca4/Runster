package ca.runster.data.repositories

import ca.runster.data.dao.IFriendsDao
import ca.runster.data.dao.Friendship
import ca.runster.domain.FriendsService

//handles friend relationships, normalizes user ids for consistency
class FriendsRepository(
    private val friendsDao: IFriendsDao,
    private val friendsService: FriendsService
) : IFriendsRepository {
    
    override suspend fun addFriend(a: String, b: String, mutual: Boolean) {
        // Use domain service to validate
        if (!friendsService.validateDifferentUsers(a, b)) return
        
        // Use domain service to normalize IDs
        val (userIdA, userIdB) = friendsService.normalizeUserIds(a, b)
        
        // Persist friendship
        friendsDao.addFriendship(userIdA, userIdB).getOrThrow()
    }
    
    override suspend fun removeFriend(a: String, b: String, mutual: Boolean) {
        // Use domain service to normalize IDs
        val (userIdA, userIdB) = friendsService.normalizeUserIds(a, b)
        
        // Remove friendship
        friendsDao.removeFriendship(userIdA, userIdB).getOrThrow()
    }
    
    override suspend fun getFriends(userId: String): Set<String> {
        // Get friendships where user is user_id_a
        val friendshipsA = friendsDao.getFriendshipsAsUserA(userId).getOrElse { emptyList() }
        // Get friendships where user is user_id_b
        val friendshipsB = friendsDao.getFriendshipsAsUserB(userId).getOrElse { emptyList() }
        
        // Extract friend IDs from friendships
        val friendsAsUserA = friendshipsA.map { it.user_id_b }
        val friendsAsUserB = friendshipsB.map { it.user_id_a }
        
        // Use domain service to merge friendships (contains business logic)
        return friendsService.mergeFriendships(friendsAsUserA, friendsAsUserB)
    }
    
    override suspend fun areFriends(a: String, b: String): Boolean {
        // Use domain service to normalize IDs
        val (userIdA, userIdB) = friendsService.normalizeUserIds(a, b)
        
        // Check if friendship exists
        return friendsDao.getFriendship(userIdA, userIdB).getOrNull() != null
    }
}
