package ca.runster
import org.junit.Assert.*
import org.junit.Test
import ca.runster.domain.*


internal class FriendsServiceTest {
    @Test fun friendAvatarStatuses_returnsDisplayNameAndAvatar() {
        val avatars = AvatarModel()
        val svc = FriendsService(avatars)

        val friendIds = setOf("u2")
        val friendRunners = mapOf("u2" to Runner("u2", "Anthony"))
        val friendAvatars = mapOf("u2" to avatars.createDefaultAvatar("u2"))

        val list = svc.friendAvatarStatuses(friendIds, friendRunners, friendAvatars)
        assertEquals(1, list.size)
        assertEquals("u2", list[0].userId)
        assertEquals("Anthony", list[0].displayName)
        assertTrue(list[0].level >= 1)
    }
}
