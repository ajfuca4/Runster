package ca.runster.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ca.runster.data.repositories.RunnerRepository
import ca.runster.data.repositories.AvatarRepository
import ca.runster.data.dao.RunnerDao
import ca.runster.data.dao.AvatarDao
import ca.runster.domain.AvatarModel
import ca.runster.domain.Runner
import ca.runster.data.PasswordHasher
import java.util.UUID

// sealed class for login outcomes
sealed class LoginResult {
    data class Success(val userId: String, val isNewUser: Boolean) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

//handles user signup and login with password validation
class LoginViewModel : ViewModel() {
    private val runnerRepository = RunnerRepository(RunnerDao())
    private val avatarRepository = AvatarRepository(AvatarDao(), AvatarModel())
    
    private val _loginResult = MutableStateFlow<LoginResult?>(null)
    val loginResult: StateFlow<LoginResult?> = _loginResult.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    fun signUp(displayName: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginResult.value = null
            
            try {
                val trimmedName = displayName.trim()
                if (trimmedName.isBlank()) {
                    _loginResult.value = LoginResult.Error("Name cannot be empty")
                    return@launch
                }
                
                if (password.isBlank()) {
                    _loginResult.value = LoginResult.Error("Password cannot be empty")
                    return@launch
                }
                
                if (password.length < 4) {
                    _loginResult.value = LoginResult.Error("Password must be at least 4 characters")
                    return@launch
                }
                
                val existingRunner = runnerRepository.findRunnerByDisplayName(trimmedName)
                if (existingRunner != null) {
                    _loginResult.value = LoginResult.Error("A user with this name already exists. Please log in instead.")
                    return@launch
                }
                
                val userId = UUID.randomUUID().toString()
                val salt = PasswordHasher.generateSalt()
                val passwordHash = PasswordHasher.hashPassword(password, salt)
                
                val runner = Runner(
                    id = userId,
                    displayName = trimmedName,
                    stravaAthleteId = null,
                    weeklyGoalKm = 10.0,
                    passwordHash = passwordHash,
                    passwordSalt = salt
                )
                
                runnerRepository.saveRunner(runner)
                
                val avatarModel = AvatarModel()
                val avatar = avatarModel.createDefaultAvatar(userId)
                avatarRepository.saveAvatar(avatar)
                
                _loginResult.value = LoginResult.Success(userId, isNewUser = true)
            } catch (e: Exception) {
                _loginResult.value = LoginResult.Error("Failed to create account: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
//attempts login with existing username and password
    fun login(displayName: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _loginResult.value = null
            
            try {
                val trimmedName = displayName.trim()
                if (trimmedName.isBlank()) {
                    _loginResult.value = LoginResult.Error("Name cannot be empty")
                    return@launch
                }
                
                if (password.isBlank()) {
                    _loginResult.value = LoginResult.Error("Password cannot be empty")
                    return@launch
                }
                
                val runner = runnerRepository.findRunnerByDisplayName(trimmedName)
                if (runner == null) {
                    _loginResult.value = LoginResult.Error("No account found with this name. Please sign up instead.")
                    return@launch
                }
                
                if (runner.passwordHash == null || runner.passwordSalt == null) {
                    _loginResult.value = LoginResult.Error("This account does not have a password set. Please contact support.")
                    return@launch
                }
                
                val isValid = PasswordHasher.verifyPassword(password, runner.passwordHash, runner.passwordSalt)
                if (!isValid) {
                    _loginResult.value = LoginResult.Error("Incorrect password")
                    return@launch
                }
                
                _loginResult.value = LoginResult.Success(runner.id, isNewUser = false)
            } catch (e: Exception) {
                _loginResult.value = LoginResult.Error("Failed to log in: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearResult() {
        _loginResult.value = null
    }
}

