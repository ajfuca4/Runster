package ca.runster
import org.junit.Assert.*
import org.junit.Test
import ca.runster.domain.*


internal class FriendsServiceTest {
    @Test fun friendAvatarStatuses_returnsDisplayNameAndAvatar() {
        val runners = RunnerModel()
        val avatars = AvatarModel()
        val friends = FriendsModel()
        val svc = FriendsService(friends, runners, avatars)

        runners.upsert(Runner("u1", "Satya"))
        runners.upsert(Runner("u2", "Anthony"))
        friends.addFriend("u1", "u2")

        val list = svc.friendAvatarStatuses("u1")
        assertEquals(1, list.size)
        assertEquals("u2", list[0].userId)
        assertEquals("Anthony", list[0].displayName)
        assertTrue(list[0].level >= 1)
    }
}
