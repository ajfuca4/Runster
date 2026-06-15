package ca.runster.data.repositories

interface IFriendsRepository {
    suspend fun addFriend(a: String, b: String, mutual: Boolean = true)
    suspend fun removeFriend(a: String, b: String, mutual: Boolean = true)
    suspend fun getFriends(userId: String): Set<String>
    suspend fun areFriends(a: String, b: String): Boolean
}