package ca.runster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import ca.runster.ui.Views.MainAppScreen
import ca.runster.ui.theme.RunsterTheme
import ca.runster.data.ThemePreferenceManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ca.runster.data.SupabaseClient
import ca.runster.data.DataSeeder

import android.content.Intent
import ca.runster.ui.Views.LoginScreen
import ca.runster.ui.viewmodels.HomeViewModel
import androidx.activity.viewModels
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import ca.runster.ui.theme.ThemeMode
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import ca.runster.data.UserAuthService
import ca.runster.data.dao.RunnerDao
import ca.runster.data.dao.AvatarDao
import ca.runster.domain.Runner
import ca.runster.domain.AvatarModel
import java.util.UUID

class MainActivity : ComponentActivity() {

    // main entry point for the app, handles strava redirects and user session
    private val homeViewModel: HomeViewModel by viewModels()
    private val runnerDao = RunnerDao()
    private val avatarDao = AvatarDao()

    private var toHome by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if user is already logged in
        toHome = UserAuthService.isLoggedIn(this)

        //REMOVE: force database initialization
        lifecycleScope.launch {
            SupabaseClient.client

            if (BuildConfig.DEBUG) {
                try {
                    DataSeeder.seedDatabase()
                    android.util.Log.d("MainActivity", "Database seeded successfully")
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Failed to seed database: ${e.message}", e)
                }
            }

            // Initialize user data if logged in but not in database
            if (toHome) {
                initializeUserData()
                val userId = UserAuthService.getUserId(this@MainActivity)
                val isStravaUser = UserAuthService.isStravaUser(this@MainActivity)
                userId?.let {
                    homeViewModel.loadAvatarFromDatabase(it, isStravaConnected = isStravaUser)
                    homeViewModel.loadDatabaseActivities(it)
                }
            }
        }

        handleStravaRedirect(intent)
        enableEdgeToEdge()
        setContent {
            val currentThemeMode = remember { ThemePreferenceManager.getThemeMode(this@MainActivity) }
            RunsterTheme(themeMode = currentThemeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (toHome) {
                        MainAppScreen(
                            viewModel = homeViewModel,
                            onLogout = {
                                logout()
                            }
                        )
                    }
                    else {
                        LoginScreen(onLoginSuccess = {
                            toHome = true
                            lifecycleScope.launch {
                                initializeUserData()
                                val userId = UserAuthService.getUserId(this@MainActivity)
                                val isStravaUser = UserAuthService.isStravaUser(this@MainActivity)
                                userId?.let {
                                    homeViewModel.loadAvatarFromDatabase(it, isStravaConnected = isStravaUser)
                                    homeViewModel.loadDatabaseActivities(it)
                                }
                            }
                        })
                    }

                }
            }
        }
    }

    //creates runner and avatar records for new users
    private suspend fun initializeUserData() {
        val userId = UserAuthService.getUserId(this) ?: return
        val isStravaUser = UserAuthService.isStravaUser(this)

        // Check if runner exists in database
        val existingRunner = runnerDao.get(userId).getOrNull()
        
        if (existingRunner == null) {
            // Create runner record for both Strava and non-Strava users
            val userName = UserAuthService.getUserName(this) ?: if (isStravaUser) "Strava User" else "Runner"
            
            val runner = Runner(
                id = userId,
                displayName = userName,
                stravaAthleteId = null,
                weeklyGoalKm = 10.0
            )
            
            runnerDao.upsert(runner).onFailure { e ->
                android.util.Log.e("MainActivity", "Failed to create runner: ${e.message}", e)
            }
        } else {
            // Update display name if it changed
            val userName = UserAuthService.getUserName(this)
            if (userName != null && userName != existingRunner.displayName) {
                val updatedRunner = existingRunner.copy(displayName = userName)
                runnerDao.upsert(updatedRunner)
            }
        }
        
        // Check avatar separately - only create if it doesn't exist
        val existingAvatar = avatarDao.get(userId).getOrNull()
        if (existingAvatar == null) {
            val avatarModel = AvatarModel()
            val avatar = avatarModel.createDefaultAvatar(userId)
            avatarDao.upsert(avatar).onFailure { e ->
                android.util.Log.e("MainActivity", "Failed to create avatar: ${e.message}", e)
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleStravaRedirect(intent)
    }

    //handles the deep link callback when user authenticates with strava
    private fun handleStravaRedirect(intent: Intent?) {
        val uri = intent?.data ?: return

        if (uri.scheme == "runster" && uri.host == "strava-callback") {
            val code = uri.getQueryParameter("code")
            val error = uri.getQueryParameter("error")

            if (error != null) return
            if (code == null) return

            toHome = true

            lifecycleScope.launch {
                try {
                    // Exchange code for access token
                    val token = StravaApi.exchangeCodeForToken(code)

                    // Use Strava athlete ID as stable user ID to retain data across logins
                    val userId = token.athlete?.id?.let { "strava_$it" } 
                        ?: UUID.randomUUID().toString()
                    UserAuthService.setUserId(this@MainActivity, userId, isStravaUser = true)
                    
                    val athleteName = token.athlete?.let { athlete ->
                        listOfNotNull(athlete.firstname, athlete.lastname)
                            .joinToString(" ")
                            .ifBlank { athlete.username ?: "Strava User" }
                    } ?: "Strava User"
                    UserAuthService.setUserName(this@MainActivity, athleteName)
                    UserAuthService.setStravaTokens(
                        this@MainActivity,
                        token.accessToken,
                        token.refreshToken,
                        token.expiresAt
                    )

                    // Fetch activities
                    val activities = StravaApi.getActivities(token.accessToken)

                    // Store them in ViewModel
                    homeViewModel.setActivities(activities)
                    
                    // Update monster state
                    homeViewModel.onStravaAuthCodeReceived(code)
                    
                    // Initialize user data
                    initializeUserData()
                    
                    // Load avatar from database to sync with stored state
                    homeViewModel.loadAvatarFromDatabase(userId, isStravaConnected = true)
                    homeViewModel.loadDatabaseActivities(userId)

                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "ERROR FETCHING STRAVA DATA: ${e.message}", e)
                }
            }
        }
    }

//saves state and clears session when user logs out
    private fun logout() {
        lifecycleScope.launch {
            homeViewModel.saveAndClearState()
            
            // Clear user session
            UserAuthService.clearSession(this@MainActivity)
            
            // Navigate back to login screen
            toHome = false
        }
    }
}
