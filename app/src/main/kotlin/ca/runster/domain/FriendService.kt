package ca.runster.domain

class FriendsService(
    private val avatarModel: AvatarModel
) {
    
    //validate that two users are different 
    fun validateDifferentUsers(a: String, b: String): Boolean {
        return a != b
    }
    
    //normalize user ids for storage (consistency: always store with smaller ID first) 
    fun normalizeUserIds(a: String, b: String): Pair<String, String> {
        return if (a < b) Pair(a, b) else Pair(b, a)
    }
    

    //merge friendships from both directions (user_id_a and user_id_b) 
    fun mergeFriendships(
        friendsAsUserA: List<String>,
        friendsAsUserB: List<String>
    ): Set<String> {
        val friends = mutableSetOf<String>()
        friends.addAll(friendsAsUserA)
        friends.addAll(friendsAsUserB)
        return friends
    }
    
    // builds list of friend statuses with their avatar/level info  
    fun friendAvatarStatuses(
        friendIds: Set<String>,
        friendRunners: Map<String, Runner?>,
        friendAvatars: Map<String, Avatar>
    ): List<FriendAvatarStatus> {
        val out = mutableListOf<FriendAvatarStatus>()

        for (friendId in friendIds) {
            val runner = friendRunners[friendId]
            val avatar = friendAvatars[friendId] ?: avatarModel.createDefaultAvatar(friendId)

            out.add(
                FriendAvatarStatus(
                    userId = friendId,
                    displayName = runner?.displayName ?: friendId,
                    level = avatar.level,
                    xp = avatar.xp,
                    mood = avatar.mood,
                    lastUpdated = avatar.lastUpdated
                )
            )
        }

        // sort by displayName, case-insensitive
        out.sortBy { it.displayName.lowercase() }
        return out
    }
}

