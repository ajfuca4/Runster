package ca.runster.ui.viewmodels
import ca.runster.domain.AvatarMood


data class Friend(
        val name: String,
        val avatarNum: Int,
        val avatarMood: AvatarMood,
        val totalDist: Float,
        val level: Int
)
fun filterList(inputText: String, theList: List<Friend>): List<Friend> {
        return if (inputText.isBlank()) theList
        else theList.filter { it.name.contains(inputText.trim(), ignoreCase = true) }
}
