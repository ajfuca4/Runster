package ca.runster.domain

class FriendsModel {
    //userId -> set of friend userIds
    private val graph: MutableMap<String, MutableSet<String>> = mutableMapOf()

    //Ensure friends exist
    private fun friends(id: String): MutableSet<String> {
        var s = graph[id]
        if (s == null) {
            s = mutableSetOf()
            graph[id] = s
        }
        return s
    }

    //Add friends
    fun addFriend(a: String, b: String, mutual: Boolean = true) {
        if (a == b) return
        friends(a).add(b)
        if (mutual) friends(b).add(a)
    }

    // Remove friends
    fun removeFriend(a: String, b: String, mutual: Boolean = true) {
        val setA = graph[a]
        if (setA != null) setA.remove(b)

        if (mutual) {
            val setB = graph[b]
            if (setB != null) setB.remove(a)
        }
    }

    fun friendsOf(userId: String): Set<String> {
        val set = graph[userId]
        return if (set != null) set.toSet() else emptySet()
    }

    fun areFriends(a: String, b: String): Boolean {
        val setA = graph[a]
        return setA != null && setA.contains(b)
    }
}
