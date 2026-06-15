package ca.runster.ui.viewmodels

import ca.runster.domain.*
import org.junit.Test
import org.junit.Assert.*

class FriendsViewModelTest {

    private val friends = listOf(
        Friend("Anthony Fuce",1, AvatarMood.NEUTRAL,12.4f,12),
        Friend("Gurjot Kooner",2, AvatarMood.TIRED,123.1f,100),
        Friend("Henil Desai",3, AvatarMood.HAPPY,12.0f,12),
        Friend("Satya Patel",1, AvatarMood.TIRED,0f,1)
    )

    @Test
    fun `returns full array when input is blank`() {
        val result = filterList("", friends)
        assertEquals(friends, result)
    }

    @Test
    fun `returns appropriate items for normal input`() {
        val result = filterList("sa", friends)
        assertEquals(listOf(friends[2],friends[3]), result)
    }

    @Test
    fun `removes whitespace when filtering`() {
        val result = filterList("  Anthony ", friends)
        println(result)
        assertEquals(listOf(friends[0]), result)
    }

    @Test
    fun `case doesnt matter`() {
        val result = filterList("URJ", friends)
        assertEquals(listOf(friends[1]), result)
    }

    @Test
    fun `returns empty list when no matches`() {
        val result = filterList("zzz", friends)
        assertEquals(emptyList<Friend>(), result)
    }
}