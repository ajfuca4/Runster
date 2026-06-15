package ca.runster.domain

class FriendsService(
    private val friendsModel: FriendsModel,
    private val runnerModel: RunnerModel,
    private val avatarModel: AvatarModel
) {
    fun friendAvatarStatuses(userId: String): List<FriendAvatarStatus> {
        val friendIds: Set<String> = friendsModel.friendsOf(userId)
        val out = mutableListOf<FriendAvatarStatus>()

        for (friendId in friendIds) {
            val runner = runnerModel.get(friendId)
            val avatar = avatarModel.get(friendId)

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
