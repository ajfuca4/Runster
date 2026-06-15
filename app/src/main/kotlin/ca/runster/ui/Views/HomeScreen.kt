package ca.runster.ui.Views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import ca.runster.ui.theme.*
import ca.runster.ui.viewmodels.HomeViewModel
import ca.runster.ui.viewmodels.GameConfig
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.ContentScale
import ca.runster.ui.viewmodels.MonsterState
import ca.runster.ui.viewmodels.monsterDrawable
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import ca.runster.data.UserAuthService
import ca.runster.ui.Views.ManualRunEntryScreen
import ca.runster.domain.ActivityModel
import ca.runster.data.dao.RunnerDao
import ca.runster.data.repositories.RunnerRepository
import kotlinx.datetime.*
import kotlinx.coroutines.launch


//main home screen showing the runster monster and all its stats
@Composable
fun MonsterScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel
) {
    val monsterState by viewModel.monsterState.collectAsState()
    val databaseActivities by viewModel.databaseActivities.collectAsState()
    val showManualEntry = viewModel.showManualEntryDialog
    val saveError = viewModel.manualRunSaveError
    val saveSuccess = viewModel.manualRunSaveSuccess
    val context = LocalContext.current
    val userId = remember { UserAuthService.getUserId(context) }
    
    val achievementsState by viewModel.achievementsState.collectAsState()
    val showAchievements = viewModel.showAchievementsDialog
    val runsterMessage by viewModel.runsterMessage.collectAsState()
    
    val weeklyGoalState by viewModel.weeklyGoal.collectAsState()
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(userId) {
        if (userId != null) {
            viewModel.loadAchievements(userId)
            viewModel.checkAndUnlockAchievements(userId)
        }
    }
    
    // Generate message when screen loads or when key state changes
    LaunchedEffect(
        userId, 
        weeklyGoalState, 
        databaseActivities.size, 
        monsterState.level, 
        monsterState.xp,
        monsterState.happiness,
        monsterState.energy,
        monsterState.kmToday,
        achievementsState.unlockedCount,
        achievementsState.totalCount
    ) {
        if (userId != null && weeklyGoalState > 0) {
            viewModel.generateRunsterMessage(userId, weeklyGoalState)
        }
    }
    
//calculate weekly progress - resets every week automatically based on current week start
    val currentWeeklyProgress = remember(databaseActivities, weeklyGoalState, userId) {
        if (userId == null) {
            WeeklyProgressData(0.0, weeklyGoalState)
        } else {
            val activityModel = ActivityModel()
            val today = Clock.System.now().toLocalDateTime(TimeZone.UTC).date
            val dayOfWeek = today.dayOfWeek.value
            val weekStart = today.minus(DatePeriod(days = dayOfWeek - 1))
            val completedKm = activityModel.totalKmInWeek(databaseActivities, userId, weekStart)
            WeeklyProgressData(completedKm, weeklyGoalState)
        }
    }
    
    // Show error message if save failed
    saveError.value?.let { error ->
        LaunchedEffect(error) {
            kotlinx.coroutines.delay(5000)
            viewModel.manualRunSaveError.value = null
        }
    }
    
    if (showManualEntry.value) {
        ManualRunEntryScreen(
            onSave = { distanceKm, movingTimeMin, startTime ->
                val userId = UserAuthService.getUserId(context)
                if (userId == null) {
                    viewModel.manualRunSaveError.value = "Error: No user ID found. Please log in again."
                    return@ManualRunEntryScreen
                }
                viewModel.addManualRun(distanceKm, movingTimeMin, startTime, userId)
                viewModel.showManualEntryDialog.value = false
            },
            onCancel = {
                viewModel.showManualEntryDialog.value = false
                viewModel.manualRunSaveError.value = null
            },
            saveError = saveError.value,
            saveSuccess = saveSuccess.value
        )
        return
    }
    
    if (showAchievements.value) {
        AchievementsDialog(
            state = achievementsState,
            onDismiss = { viewModel.closeAchievementsDialog() }
        )
    }
    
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
                .testTag("monsterScreenColumn"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "MOOD:\n${monsterState.mood}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("monsterMoodText")
                )
                
                AchievementsButton(
                    unlockedCount = achievementsState.unlockedCount,
                    totalCount = achievementsState.totalCount,
                    onClick = { viewModel.openAchievementsDialog() }
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Runster Message Box
            runsterMessage?.let { message ->
                RunsterMessageBox(message = message)
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            MonsterDisplay(monsterState)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LevelProgressBar(
                level = monsterState.level,
                xpProgress = monsterState.xpProgress
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            WeeklyGoalProgressBar(
                completedKm = currentWeeklyProgress.completedKm,
                goalKm = currentWeeklyProgress.goalKm
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            StatsSection(
                happiness = monsterState.happiness.toInt(),
                maxHappiness = GameConfig.HAPPINESS_MAX,
                energy = monsterState.energy
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            RunEntryCard(
                isStravaConnected = monsterState.isStravaConnected,
                onSyncClick = { viewModel.syncActivities(context.applicationContext) },
                onManualEntryClick = { viewModel.showManualEntryDialog.value = true }
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            BottomActionButtons(
                canFeed = monsterState.canFeed,
                canPlay = monsterState.canPlay,
                feedCooldownRemaining = monsterState.feedCooldownRemaining,
                onFeedClick = { viewModel.feedMonster() },
                onPlayClick = { viewModel.playWithMonster() }
            )
        }
        
        if (achievementsState.newlyUnlocked.isNotEmpty()) {
            Box(
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                achievementsState.newlyUnlocked.firstOrNull()?.let { achievement ->
                    AchievementUnlockedToast(
                        achievement = achievement,
                        onDismiss = { viewModel.clearNewlyUnlockedAchievements() }
                    )
                }
            }
        }
    }
}

@Composable
fun RunsterMessageBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .border(2.dp, RunsterOrange, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = message,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 15.sp
        )
    }
}

//the actual monster image display box
@Composable
fun MonsterDisplay(monsterState: MonsterState) {
    Box(
        modifier = Modifier
            .size(width = 200.dp, height = 150.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .testTag("monsterDisplay"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(monsterDrawable(monsterState.avatarNum, monsterState.mood)),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}


data class WeeklyProgressData(
    val completedKm: Double,
    val goalKm: Double
)

// shows current level and progress to next level
@Composable
fun LevelProgressBar(level: Int, xpProgress: Float) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Level $level",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("currentLevelText")
        )
        
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.LightGray)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(xpProgress.coerceIn(0f, 1f))
                    .background(Color.Black)
            )
        }
        
        Text(
            text = "Level ${level + 1}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("nextLevelText")
        )
    }
}

//weekly km tracker, resets every monday
@Composable
fun WeeklyGoalProgressBar(completedKm: Double, goalKm: Double) {
    val progress = if (goalKm > 0) {
        (completedKm / goalKm).coerceIn(0.0, 1.0)
    } else {
        0.0
    }
    
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Weekly Goal",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("weeklyGoalLabel")
            )
            Text(
                text = String.format("%.1f / %.1f km", completedKm, goalKm),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = RunsterOrange,
                modifier = Modifier.testTag("weeklyGoalProgress")
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .testTag("weeklyGoalProgressBar")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.toFloat())
                    .background(RunsterOrange)
            )
        }
    }
}

// displays happiness and energy stat bars
@Composable
fun StatsSection(happiness: Int, maxHappiness: Int, energy: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        StatBar(
            icon = Icons.Default.EmojiEmotions,
            color = Color(245, 205, 0),
            label = "Happiness",
            value = happiness,
            maxValue = maxHappiness
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        StatBar(
            icon = Icons.Default.ElectricBolt,
            color = Color(100,200,100),
            label = "Energy",
            value = energy,
            maxValue = 100
        )
    }
}

@Composable
fun StatBar(icon: ImageVector, color: Color, label: String, value: Int, maxValue: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .testTag("statLabel_$label")
        )
        Text(
            text = "$value/$maxValue",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("statValue_$label")
        )
    }
    
    Spacer(modifier = Modifier.height(4.dp))
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.LightGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(value / maxValue.toFloat())
                .background(Color.Black)
        )
    }
}

//switches between strava card or manual entry card based on connection status
@Composable
fun RunEntryCard(
    isStravaConnected: Boolean,
    onSyncClick: () -> Unit,
    onManualEntryClick: () -> Unit
) {
    if (isStravaConnected) {
        StravaConnectionCard(
            isConnected = true,
            onSyncClick = onSyncClick
        )
    } else {
        ManualRunEntryCard(onManualEntryClick = onManualEntryClick)
    }
}

// card for users who aren't connected to strava
@Composable
fun ManualRunEntryCard(onManualEntryClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, RunsterOrange, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(RunsterOrange, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Run",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Column {
                    Text(
                        text = "Manual Entry",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Add your run manually",
                        fontSize = 11.sp,
                        color = RunsterGray,
                        modifier = Modifier.testTag("manualEntryStatus")
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
            onClick = onManualEntryClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .testTag("addManualRunButton"),
            colors = ButtonDefaults.buttonColors(
                containerColor = RunsterOrange
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon (
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = " Add Run",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

//strava integration card, shows connected status
@Composable
fun StravaConnectionCard(isConnected: Boolean, onSyncClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, RunsterOrange, RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(RunsterOrange, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                
                Spacer(modifier = Modifier.width(10.dp))
                
                Column {
                    Text(
                        text = "Strava",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isConnected) "Connected" else "Not Connected",
                        fontSize = 11.sp,
                        color = if (isConnected) RunsterOrange else RunsterGray,
                        modifier = Modifier.testTag("stravaConnectionStatus")
                    )
                }
            }
            
            if (isConnected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Connected",
                    tint = Color(50,100,50),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
            onClick = onSyncClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .testTag("syncActivitiesButton"),
            colors = ButtonDefaults.buttonColors(
                containerColor = RunsterOrange
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon (
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Sync",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = " Sync Activities",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// feed and play buttons at the bottom of the screen
@Composable
fun BottomActionButtons(
    canFeed: Boolean,
    canPlay: Boolean,
    feedCooldownRemaining: Long,
    onFeedClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionButton(
            icon = Icons.Default.LunchDining,
            color = Color(205, 0, 0),
            label = "Feed",
            enabled = canFeed,
            cooldownMs = feedCooldownRemaining,
            onClick = onFeedClick,
            modifier = Modifier
                .weight(1f)
                .testTag("feedButton")
        )
        ActionButton(
            icon = Icons.Default.VideogameAsset,
            color = Color(0,0,205),
            label = "Play",
            enabled = canPlay,
            onClick = onPlayClick,
            modifier = Modifier
                .weight(1f)
                .testTag("playButton")
        )
    }
}

// reusable action button with optional cooldown timer display
@Composable
fun ActionButton(
    icon: ImageVector,
    color: Color,
    label: String,
    enabled: Boolean = true,
    cooldownMs: Long = 0L,
    onClick: () -> Unit,
    modifier: Modifier
) {
    val backgroundColor = if (enabled) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
    val alpha = if (enabled) 1f else 0.5f
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled) { onClick() }
            .fillMaxWidth()
            .fillMaxHeight()
            .testTag("actionButton_$label"),
    ) {
        Icon(
            imageVector = icon,
            tint = color,
            contentDescription = label,
            modifier = Modifier
                .graphicsLayer(alpha = alpha)
                .size(18.dp)
        )
        if (cooldownMs > 0) {
            val minutes = (cooldownMs / 1000 / 60).toInt()
            Text(
                text = "${minutes}m",
                fontSize = 10.sp,
                color = RunsterGray,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.graphicsLayer(alpha = alpha)
            )
        }
    }
}

//golden trophy button showing achievement progress
@Composable
fun AchievementsButton(
    unlockedCount: Int,
    totalCount: Int,
    onClick: () -> Unit
) {
    val progress = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f
    
    Box(
        modifier = Modifier
            .size(52.dp)
            .shadow(6.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFD700),
                        Color(0xFFFFA000)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFE082),
                        Color(0xFFFF8F00)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .testTag("achievementsButton"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Achievements",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "$unlockedCount/$totalCount",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}
