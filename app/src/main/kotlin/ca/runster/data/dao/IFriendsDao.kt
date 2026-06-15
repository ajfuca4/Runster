package ca.runster.data.dao

interface IFriendsDao {
    suspend fun addFriendship(userIdA: String, userIdB: String): Result<Unit>
    suspend fun removeFriendship(userIdA: String, userIdB: String): Result<Unit>
    suspend fun getFriendshipsAsUserA(userId: String): Result<List<Friendship>>
    suspend fun getFriendshipsAsUserB(userId: String): Result<List<Friendship>>
    suspend fun getFriendship(userIdA: String, userIdB: String): Result<Friendship?>
}
