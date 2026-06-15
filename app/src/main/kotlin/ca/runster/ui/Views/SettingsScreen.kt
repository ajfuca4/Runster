package ca.runster.ui.Views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.runster.data.UserAuthService
import ca.runster.data.ThemePreferenceManager
import ca.runster.data.dao.RunnerDao
import ca.runster.data.repositories.RunnerRepository
import ca.runster.ui.theme.RunsterBackground
import ca.runster.ui.theme.RunsterCream
import ca.runster.ui.theme.RunsterOrange
import ca.runster.ui.theme.ThemeMode
import kotlinx.coroutines.launch

//simple label-value row used throughout settings
@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier
                .weight(0.4f)
                .wrapContentWidth(Alignment.Start)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(0.6f)
                .wrapContentWidth(Alignment.End)
                .padding(start = 8.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// info row with edit icon that opens a dialog when tapped
@Composable
fun EditableInfoRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier
                .weight(0.4f)
                .wrapContentWidth(Alignment.Start)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(0.6f)
                .wrapContentWidth(Alignment.End)
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit",
                tint = RunsterOrange,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

//settings page with user info, theme toggle, and logout
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: ca.runster.ui.viewmodels.HomeViewModel? = null,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    val userId = remember { UserAuthService.getUserId(context) }
    val userName = remember { UserAuthService.getUserName(context) }
    val isStravaUser = remember { UserAuthService.isStravaUser(context) }
    
    val monsterState = viewModel?.monsterState?.collectAsState()?.value
    
    var runner by remember { mutableStateOf<ca.runster.domain.Runner?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    val runnerRepository = remember { RunnerRepository(RunnerDao()) }
    val scope = rememberCoroutineScope()
    
    fun loadUserData() {
        if (userId != null) {
            scope.launch {
                isLoading = true
                try {
                    runner = runnerRepository.getRunner(userId)
                } catch (e: Exception) {
                    // Handle error silently or show message
                } finally {
                    isLoading = false
                }
            }
        } else {
            isLoading = false
        }
    }
    
    LaunchedEffect(userId) {
        loadUserData()
    }
    
    var showLogoutConfirmation by remember { mutableStateOf(false) }
    var showEditWeeklyGoalDialog by remember { mutableStateOf(false) }
    
    // Themeing
    var currentThemeMode by remember { mutableStateOf(ThemePreferenceManager.getThemeMode(context)) }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .testTag("settingsScreenColumn"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "User Information",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // User Information Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(16.dp)
                        )
                    } else {
                        // User ID
                        InfoRow("User ID", userId ?: "Not available")
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Username/Display Name
                        val displayName = runner?.displayName ?: userName ?: "Not set"
                        InfoRow("Username", displayName)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        monsterState?.let { state ->
                            InfoRow("Level", state.level.toString())
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // XP
                            InfoRow("XP", state.xp.toString())
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Happiness
                            InfoRow("Happiness", String.format("%.1f", state.happiness))
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Energy
                            InfoRow("Energy", state.energy.toString())
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Mood
                            InfoRow("Mood", state.mood.name)
                        }
                        
                        // Weekly Goal
                        runner?.let {
                            Spacer(modifier = Modifier.height(12.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            EditableInfoRow(
                                label = "Weekly Goal",
                                value = String.format("%.1f km", it.weeklyGoalKm),
                                onClick = { showEditWeeklyGoalDialog = true }
                            )
                        }
                        
                        // Strava Connection
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        val stravaStatus = if (isStravaUser || runner?.stravaAthleteId != null) {
                            "Connected" + (runner?.stravaAthleteId?.let { " (ID: $it)" } ?: "")
                        } else {
                            "Not connected"
                        }
                        InfoRow("Strava", stravaStatus)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Appearance",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            //light/dark/auto theme selector
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Theme",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    ThemeMode.values().forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    currentThemeMode = mode
                                    ThemePreferenceManager.setThemeMode(context, mode)
                                    // Recreate activity to apply theme immediately
                                    (context as? ComponentActivity)?.recreate()
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentThemeMode == mode,
                                onClick = {
                                    currentThemeMode = mode
                                    ThemePreferenceManager.setThemeMode(context, mode)
                                    // Recreate activity to apply theme immediately
                                    (context as? ComponentActivity)?.recreate()
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (mode) {
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.DARK -> "Dark"
                                    ThemeMode.AUTOMATIC -> "Automatic (System Default)"
                                },
                                fontSize = 14.sp,
                                fontWeight = if (currentThemeMode == mode) FontWeight.Bold else FontWeight.Normal,
                                color = if (currentThemeMode == mode) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Account",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            )
            
            // Logout Button
            Button(
                onClick = { showLogoutConfirmation = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("logoutButton"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC3545)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Log Out",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Log Out",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onError
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // App version info
            Text(
                text = "Runster v1.0",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
    
    // Edit Weekly Goal Dialog
    if (showEditWeeklyGoalDialog && runner != null && userId != null) {
        EditWeeklyGoalDialog(
            currentGoal = runner!!.weeklyGoalKm,
            onDismiss = { showEditWeeklyGoalDialog = false },
            onSave = { newGoal ->
                scope.launch {
                    try {
                        runnerRepository.updateWeeklyGoal(userId, newGoal)
                        loadUserData() // Refresh the runner data
                        showEditWeeklyGoalDialog = false
                    } catch (e: Exception) {
                        // Handle error - could show a snackbar here
                    }
                }
            }
        )
    }
    
//logout confirmation dialog
    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = {
                Text(
                    text = "Log Out",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to log out?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmation = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC3545)
                    )
                ) {
                    Text("Log Out", color = MaterialTheme.colorScheme.onError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// dialog to change weekly km goal
@Composable
fun EditWeeklyGoalDialog(
    currentGoal: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var goalText by remember(currentGoal) { mutableStateOf(currentGoal.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Weekly Goal",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { 
                        goalText = it
                        errorMessage = null
                    },
                    label = { Text("Weekly Goal (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { 
                        { Text(it, color = Color(0xFFDC3545)) }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Minimum: 0.01 km",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val goalValue = goalText.toDoubleOrNull()
                    when {
                        goalValue == null -> {
                            errorMessage = "Please enter a valid number"
                        }
                        goalValue < 0.01 -> {
                            errorMessage = "Goal must be at least 0.01 km"
                        }
                        else -> {
                            onSave(goalValue)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = RunsterOrange
                )
            ) {
                Text("Save", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


