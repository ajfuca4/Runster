package ca.runster
import org.junit.Assert.*
import org.junit.Test
import ca.runster.domain.*

internal class FriendsModelTest {
    @Test fun addFriend_mutual_true_addsBothWays() {
        val m = FriendsModel()
        m.addFriend("u1", "u2", mutual = true)
        assertTrue(m.areFriends("u1", "u2"))
        assertTrue(m.areFriends("u2", "u1"))
    }

    @Test fun addFriend_self_noop() {
        val m = FriendsModel()
        m.addFriend("u1", "u1")
        assertTrue(m.friendsOf("u1").isEmpty())
    }

    @Test fun removeFriend_mutual_true_removesBothWays() {
        val m = FriendsModel()
        m.addFriend("u1", "u2")
        m.removeFriend("u1", "u2", mutual = true)
        assertFalse(m.areFriends("u1", "u2"))
        assertFalse(m.areFriends("u2", "u1"))
    }
}
