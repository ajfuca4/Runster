package ca.runster.ui.Views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.runster.ui.theme.*
import ca.runster.ui.viewmodels.HomeViewModel
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.ContentScale
import ca.runster.ui.viewmodels.MonsterState
import ca.runster.ui.viewmodels.monsterDrawable
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector


@Composable
fun MonsterScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel
) {
    val monsterState by viewModel.monsterState.collectAsState()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RunsterBackground)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(32.dp))
                .background(RunsterCream)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "MOOD:\n${monsterState.mood}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            MonsterDisplay(monsterState)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LevelProgressBar(
                level = monsterState.level,
                xpProgress = monsterState.xpProgress
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            StatsSection(
                happiness = monsterState.happiness.toInt(),
                maxHappiness = monsterState.maxHappiness,
                energy = monsterState.energy
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            StravaConnectionCard(
                isConnected = monsterState.isStravaConnected,
                onSyncClick = { viewModel.syncActivities() }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            BottomActionButtons(
                canFeed = monsterState.canFeed,
                canPlay = monsterState.canPlay,
                feedCooldownRemaining = monsterState.feedCooldownRemaining,
                onFeedClick = { viewModel.feedMonster() },
                onPlayClick = { viewModel.playWithMonster() }
            )
        }
    }
}

@Composable
fun MonsterDisplay(monsterState: MonsterState) {

    Box(
        modifier = Modifier
            .size(200.dp)
            .background(RunsterBeige, RoundedCornerShape(16.dp)),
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
            fontWeight = FontWeight.Bold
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
            fontWeight = FontWeight.Bold
        )
    }
}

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
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$value/$maxValue",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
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

@Composable
fun StravaConnectionCard(isConnected: Boolean, onSyncClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, RunsterOrange, RoundedCornerShape(16.dp))
            .background(RunsterBeige)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(RunsterOrange, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column {
                    Text(
                        text = "Strava",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isConnected) "Connected" else "Not Connected",
                        fontSize = 12.sp,
                        color = if (isConnected) RunsterOrange else RunsterGray
                    )
                }
            }
            
            if (isConnected) {
                Text(
                    text = "✓",
                    fontSize = 24.sp,
                    color = Color.Green
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text =  "Sync your latest Strava Runs!",
            fontSize = 12.sp,
            color = RunsterGray
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
            onClick = onSyncClick,
            modifier = Modifier
                .fillMaxWidth(),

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
                    tint = Color.White
                )
                Text(
                    text = " Sync Activities",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun BottomActionButtons(
    canFeed: Boolean,
    canPlay: Boolean,
    feedCooldownRemaining: Long,
    onFeedClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionButton(
            icon = Icons.Default.LunchDining,
            color = Color(205, 0, 0),
            label = "Feed",
            enabled = canFeed,
            cooldownMs = feedCooldownRemaining,
            onClick = onFeedClick,
            modifier = Modifier.weight(1f)
        )
        ActionButton(
            icon = Icons.Default.VideogameAsset,
            color = Color(0,0,205),
            label = "Play",
            enabled = canPlay,
            onClick = onPlayClick,
            modifier = Modifier.weight(1f)
        )
    }
}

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
    val backgroundColor = if (enabled) Color.White else Color.LightGray
    val alpha = if (enabled) 1f else 0.5f
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(enabled = enabled) { onClick() }
            .padding(16.dp)
    ) {
        Icon(
            imageVector = icon,
            tint = color,
            contentDescription = label,
            modifier = Modifier
                .graphicsLayer(alpha = alpha)
                .size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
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
