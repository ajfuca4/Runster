package ca.runster.ui.Views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Diversity3
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ca.runster.domain.AchievementProgress
import ca.runster.ui.theme.RunsterCream
import ca.runster.ui.theme.RunsterOrange
import ca.runster.ui.viewmodels.AchievementsState
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

//achievement badge colors
val AchievementGold = Color(0xFFFFD700)
val AchievementSilver = Color(0xFFC0C0C0)
val AchievementBronze = Color(0xFFCD7F32)
val AchievementLocked = Color(0xFF9E9E9E)
val AchievementPurple = Color(0xFF9C27B0)
val AchievementBlue = Color(0xFF2196F3)
val AchievementGreen = Color(0xFF4CAF50)
val AchievementRed = Color(0xFFE91E63)
val AchievementTeal = Color(0xFF009688)

// formats the unlock date for display
private fun formatUnlockedDate(instant: Instant): String {
    val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val monthAbbr = dateTime.month.name.substring(0, 3)
    val month = monthAbbr.lowercase().replaceFirstChar { char -> char.uppercaseChar() }
    return "Unlocked $month ${dateTime.dayOfMonth}, ${dateTime.year}"
}

//maps icon names to material icons
private fun getAchievementIcon(iconName: String): ImageVector {
    return when (iconName) {
        "directions_run" -> Icons.Default.DirectionsRun
        "straighten" -> Icons.Default.Straighten
        "repeat" -> Icons.Default.Repeat
        "fitness_center" -> Icons.Default.FitnessCenter
        "emoji_events" -> Icons.Default.EmojiEvents
        "military_tech" -> Icons.Default.MilitaryTech
        "explore" -> Icons.Default.Explore
        "local_fire_department" -> Icons.Default.LocalFireDepartment
        "stars" -> Icons.Default.Stars
        "rocket_launch" -> Icons.Default.RocketLaunch
        "diamond" -> Icons.Default.Diamond
        "bolt" -> Icons.Outlined.Bolt
        "whatshot" -> Icons.Default.Whatshot
        "auto_awesome" -> Icons.Default.AutoAwesome
        "workspace_premium" -> Icons.Default.WorkspacePremium
        "shield" -> Icons.Default.Shield
        "person_add" -> Icons.Default.PersonAdd
        "groups" -> Icons.Default.Groups
        "diversity_3" -> Icons.Outlined.Diversity3
        "sports_martial_arts" -> Icons.Default.SportsMartialArts
        "crown" -> Icons.Default.EmojiEvents
        "pets" -> Icons.Default.Pets
        "catching_pokemon" -> Icons.Default.Pets
        "mood" -> Icons.Default.Mood
        "flag" -> Icons.Default.Flag
        "route" -> Icons.Default.Route
        "timeline" -> Icons.Default.Timeline
        "trophy" -> Icons.Default.EmojiEvents
        else -> Icons.Default.EmojiEvents
    }
}

//full screen dialog showing all achievements with filtering
@Composable
fun AchievementsDialog(
    state: AchievementsState,
    onDismiss: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedAchievement by remember { mutableStateOf<AchievementProgress?>(null) }
    
    val categories = listOf(
        "ALL" to "All",
        "DISTANCE" to "Distance",
        "RUNS" to "Runs",
        "STREAK" to "Streaks",
        "SOCIAL" to "Social",
        "CHALLENGE" to "Challenges",
        "MONSTER" to "Monster",
        "SPECIAL" to "Special"
    )
    
    val filteredAchievements = if (selectedCategory == null || selectedCategory == "ALL") {
        state.achievements
    } else {
        state.achievements.filter { it.achievement.category == selectedCategory }
    }
    
    val unlockedInCategory = filteredAchievements.count { it.isUnlocked }
    val totalInCategory = filteredAchievements.size

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxSize(0.85f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RunsterCream)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RunsterOrange)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Achievements",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${state.unlockedCount}/${state.totalCount} Unlocked",
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                        
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White
                            )
                        }
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.forEach { (key, label) ->
                            val isSelected = selectedCategory == key || (selectedCategory == null && key == "ALL")
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) RunsterOrange else Color.Transparent)
                                    .clickable { 
                                        selectedCategory = if (key == "ALL") null else key 
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else Color.DarkGray
                                )
                            }
                        }
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Progress: $unlockedInCategory/$totalInCategory",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                        
                        val progress = if (totalInCategory > 0) {
                            unlockedInCategory.toFloat() / totalInCategory.toFloat()
                        } else 0f
                        
                        Box(
                            modifier = Modifier
                                .width(100.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.LightGray)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(6.dp)
                                    .background(RunsterOrange)
                            )
                        }
                    }
                    
                    if (state.isLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Loading...",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = filteredAchievements,
                                key = { it.achievement.id }
                            ) { achievementProgress ->
                                AchievementCard(
                                    achievementProgress = achievementProgress,
                                    onClick = { selectedAchievement = achievementProgress }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    // Description dialog
    selectedAchievement?.let { achievement ->
        AchievementDescriptionDialog(
            achievement = achievement,
            onDismiss = { selectedAchievement = null }
        )
    }
}

// single achievement card in the grid
@Composable
private fun AchievementCard(
    achievementProgress: AchievementProgress,
    onClick: () -> Unit
) {
    val achievement = achievementProgress.achievement
    val isUnlocked = achievementProgress.isUnlocked
    
    val icon = getAchievementIcon(achievement.iconName)
    
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isUnlocked) Color.White else Color.LightGray.copy(alpha = 0.3f))
            .border(
                width = if (isUnlocked) 2.dp else 1.dp,
                color = if (isUnlocked) RunsterOrange else Color.Gray,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) RunsterOrange.copy(alpha = 0.2f) else Color.Gray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Icon(
                        imageVector = icon,
                        contentDescription = achievement.name,
                        tint = RunsterOrange,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = achievement.name,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = if (isUnlocked) Color.DarkGray else Color.Gray,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 11.sp
            )
            
            if (!isUnlocked && achievementProgress.progressPercentage > 0) {
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.LightGray)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(achievementProgress.progressPercentage)
                            .height(3.dp)
                            .background(RunsterOrange)
                    )
                }
                Text(
                    text = "${(achievementProgress.progressPercentage * 100).toInt()}%",
                    fontSize = 7.sp,
                    color = Color.Gray
                )
            } else if (isUnlocked) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "+${achievement.xpReward} XP",
                    fontSize = 8.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

//detail popup when tapping an achievement
@Composable
private fun AchievementDescriptionDialog(
    achievement: AchievementProgress,
    onDismiss: () -> Unit
) {
    val ach = achievement.achievement
    val icon = getAchievementIcon(ach.iconName)
    
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(0.85f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = RunsterCream)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = RunsterOrange,
                        modifier = Modifier.size(48.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = ach.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = ach.description,
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        textAlign = TextAlign.Center
                    )
                    
                    if (achievement.isUnlocked && achievement.unlockedAt != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = formatUnlockedDate(achievement.unlockedAt),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = RunsterOrange)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

// toast notification when achievement is unlocked
@Composable
fun AchievementUnlockedToast(
    achievement: ca.runster.domain.Achievement,
    onDismiss: () -> Unit
) {
    val icon = getAchievementIcon(achievement.iconName)
    
    LaunchedEffect(achievement.id) {
        kotlinx.coroutines.delay(4000)
        onDismiss()
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onDismiss() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = RunsterOrange),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Achievement Unlocked!",
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = achievement.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Text(
                text = "+${achievement.xpReward} XP",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}




