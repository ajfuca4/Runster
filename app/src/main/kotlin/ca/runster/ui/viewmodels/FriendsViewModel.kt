package ca.runster.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ca.runster.domain.AvatarMood
import ca.runster.data.repositories.FriendsRepository
import ca.runster.data.repositories.RunnerRepository
import ca.runster.data.repositories.AvatarRepository
import ca.runster.data.repositories.ActivityRepository
import ca.runster.data.dao.FriendsDao
import ca.runster.data.dao.RunnerDao
import ca.runster.data.dao.AvatarDao
import ca.runster.data.dao.ActivityDao
import ca.runster.domain.FriendsService
import ca.runster.domain.AvatarModel
import ca.runster.domain.Runner

//friend data for display in the friends list
data class Friend(
    val id: String,
    val name: String,
    val avatarNum: Int,
    val avatarMood: AvatarMood,
    val totalDist: Float,
    val level: Int
)

// filters the friend list based on search text (case insensitive)
fun filterList(inputText: String, theList: List<Friend>): List<Friend> {
    return if (inputText.isBlank()) theList
    else theList.filter { it.name.contains(inputText.trim(), ignoreCase = true) }
}

// handles loading, searching, adding and removing friends
class FriendsViewModel : ViewModel() {
    private val friendsRepository = FriendsRepository(FriendsDao(), FriendsService(AvatarModel()))
    private val runnerRepository = RunnerRepository(RunnerDao())
    private val avatarRepository = AvatarRepository(AvatarDao(), AvatarModel())
    private val activityRepository = ActivityRepository(ActivityDao())
    
    private val _friends = MutableStateFlow<List<Friend>>(emptyList())
    val friends: StateFlow<List<Friend>> = _friends.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun loadFriends(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val friendIds = friendsRepository.getFriends(userId)
                
                val friendsList = friendIds.mapNotNull { friendId ->
                    val runner = runnerRepository.getRunner(friendId)
                    val avatar = avatarRepository.getAvatar(friendId)
                    val activities = activityRepository.getAllActivitiesByUser(friendId)
                    val totalDistance = activities.sumOf { it.distanceKm }.toFloat()
                    
                    if (runner != null) {
                        Friend(
                            id = friendId,
                            name = runner.displayName,
                            avatarNum = avatar.avatarNumber,
                            avatarMood = avatar.mood,
                            totalDist = totalDistance,
                            level = avatar.level
                        )
                    } else {
                        null
                    }
                }
                
                _friends.value = friendsList
            } catch (e: Exception) {
                _friends.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
//removes friendship from both sides
    fun removeFriend(userId: String, friendId: String) {
        viewModelScope.launch {
            try {
                friendsRepository.removeFriend(userId, friendId, mutual = true)
                loadFriends(userId)
            } catch (e: Exception) {
            }
        }
    }
    
    fun refreshFriends(userId: String) {
        loadFriends(userId)
    }
    
    private val _searchResults = MutableStateFlow<List<Runner>>(emptyList())
    val searchResults: StateFlow<List<Runner>> = _searchResults.asStateFlow()
    
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()
    
    private val _addFriendError = MutableStateFlow<String?>(null)
    val addFriendError: StateFlow<String?> = _addFriendError.asStateFlow()
    
    private val _addFriendSuccess = MutableStateFlow(false)
    val addFriendSuccess: StateFlow<Boolean> = _addFriendSuccess.asStateFlow()
    
    //searches for users by name, excludes current user and existing friends
    fun searchUsers(query: String, currentUserId: String) {
        viewModelScope.launch {
            if (query.isBlank()) {
                _searchResults.value = emptyList()
                return@launch
            }
            
            _isSearching.value = true
            try {
                val results = runnerRepository.searchUsersByName(query)
                val currentFriends = friendsRepository.getFriends(currentUserId)
                val filteredResults = results.filter { 
                    it.id != currentUserId && !currentFriends.contains(it.id)
                }
                _searchResults.value = filteredResults
            } catch (e: Exception) {
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }
    
    // adds a mutual friendship between two users
    fun addFriend(currentUserId: String, friendId: String) {
        viewModelScope.launch {
            _addFriendError.value = null
            _addFriendSuccess.value = false
            try {
                friendsRepository.addFriend(currentUserId, friendId, mutual = true)
                _addFriendSuccess.value = true
                loadFriends(currentUserId)
                kotlinx.coroutines.delay(2000)
                _addFriendSuccess.value = false
            } catch (e: Exception) {
                _addFriendError.value = "Failed to add friend: ${e.message}"
            }
        }
    }
    
    fun clearSearch() {
        _searchResults.value = emptyList()
        _addFriendError.value = null
        _addFriendSuccess.value = false
    }
}
