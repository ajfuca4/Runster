package ca.runster.ui.Views

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.runster.data.UserAuthService
import ca.runster.domain.AvatarMood
import ca.runster.domain.ChallengeStatus
import ca.runster.domain.ChallengeType
import ca.runster.domain.ChallengeUI
import ca.runster.ui.theme.*
import ca.runster.ui.viewmodels.ChallengesViewModel
import ca.runster.ui.viewmodels.Friend
import ca.runster.ui.viewmodels.monsterDrawable

// Custom colors for challenges
val ChallengeGold = Color(0xFFFFD700)
val ChallengeBronze = Color(0xFFCD7F32)
val ChallengeVictory = Color(0xFF4CAF50)
val ChallengeDefeat = Color(0xFF9E9E9E)
val ChallengeFireOrange = Color(0xFFFF5722)
val ChallengePurple = Color(0xFF9C27B0)

// main challenges screen with active and completed tabs
@Composable
fun ChallengesScreen(
    modifier: Modifier = Modifier,
    viewModel: ChallengesViewModel = viewModel(),
    currentUserName: String = "Runner",
    currentUserAvatar: Int = 1,
    onNavigateToFriends: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val userId = remember { UserAuthService.getUserId(context) }
    val state by viewModel.state.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Active", "Completed")
    
    LaunchedEffect(userId) {
        userId?.let { viewModel.loadChallenges(it) }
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
                .testTag("challengesScreenColumn"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ChallengeTabSelector(
                        tabs = tabs,
                        selectedTab = selectedTab,
                        onTabSelected = { selectedTab = it },
                        pendingCount = state.pendingReceived.size
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = { viewModel.refreshChallenges() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RunsterOrange)
                        .testTag("refreshChallengesButton")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh challenges",
                        tint = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Success/Error messages
            AnimatedVisibility(
                visible = state.successMessage != null,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                state.successMessage?.let { msg ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = ChallengeVictory.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = ChallengeVictory
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = msg, color = ChallengeVictory, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            
            //Content based on tab
            when (selectedTab) {
                0 -> ActiveChallengesList(
                    challenges = state.activeChallenges,
                    pendingChallenges = state.pendingReceived,
                    isLoading = state.isLoading,
                    onAccept = { viewModel.acceptChallenge(it) },
                    onDecline = { viewModel.declineChallenge(it) },
                    onCancel = { viewModel.cancelChallenge(it) },
                    onNavigateToFriends = onNavigateToFriends
                )
                1 -> CompletedChallengesList(
                    challenges = state.completedChallenges,
                    isLoading = state.isLoading
                )
            }
        }
        
        //Create Challenge Dialog
        if (state.showCreateDialog && state.createDialogFriend != null) {
            CreateChallengeDialog(
                friend = state.createDialogFriend!!,
                onDismiss = { viewModel.hideCreateChallengeDialog() },
                onCreate = { type, target, days ->
                    viewModel.createChallenge(
                        challengedId = state.createDialogFriend!!.id,
                        challengeType = type,
                        targetValue = target,
                        durationDays = days,
                        challengerName = currentUserName,
                        challengedName = state.createDialogFriend!!.name,
                        challengerAvatar = currentUserAvatar,
                        challengedAvatar = state.createDialogFriend!!.avatarNum
                    )
                }
            )
        }
    }
}

//tab selector at top with badge for pending challenges
@Composable
fun ChallengeTabSelector(
    tabs: List<String>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    pendingCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = selectedTab == index
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) RunsterOrange else Color.Transparent)
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp
                    )
                    
                    // Pending badge
                    if (index == 0 && pendingCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(ChallengeFireOrange, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pendingCount.toString(),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// list of active and pending challenges with action buttons
@Composable
fun ActiveChallengesList(
    challenges: List<ChallengeUI>,
    pendingChallenges: List<ChallengeUI>,
    isLoading: Boolean,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onCancel: (String) -> Unit,
    onNavigateToFriends: (() -> Unit)?
) {
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = RunsterOrange)
        }
        return
    }
    
    val allChallenges = pendingChallenges + challenges.filter { 
        it.challenge.status == ChallengeStatus.ACTIVE || 
        (it.challenge.status == ChallengeStatus.PENDING && it.isChallenger)
    }
    
    if (allChallenges.isEmpty()) {
        EmptyChallengesState(
            icon = Icons.Default.SportsScore,
            title = "No Active Challenges",
            subtitle = "Challenge a friend to start competing!",
            actionLabel = "Find Friends",
            onAction = onNavigateToFriends
        )
        return
    }
    
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Pending challenges received (can respond)
        if (pendingChallenges.isNotEmpty()) {
            item {
                Text(
                    text = "Incoming Challenges",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChallengeFireOrange,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(pendingChallenges, key = { it.challenge.id }) { challenge ->
                PendingChallengeCard(
                    challenge = challenge,
                    onAccept = { onAccept(challenge.challenge.id) },
                    onDecline = { onDecline(challenge.challenge.id) }
                )
            }
        }
        
        // Active and sent pending challenges
        val activeChallenges = challenges.filter { 
            it.challenge.status == ChallengeStatus.ACTIVE || 
            (it.challenge.status == ChallengeStatus.PENDING && it.isChallenger)
        }
        
        if (activeChallenges.isNotEmpty()) {
            item {
                Text(
                    text = "Your Battles",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(activeChallenges, key = { it.challenge.id }) { challenge ->
                ActiveChallengeCard(
                    challenge = challenge,
                    onCancel = if (challenge.challenge.status == ChallengeStatus.PENDING) {
                        { onCancel(challenge.challenge.id) }
                    } else null
                )
            }
        }
    }
}

// scrollable list of finished challenges with win/loss status
@Composable
fun CompletedChallengesList(
    challenges: List<ChallengeUI>,
    isLoading: Boolean
) {
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = RunsterOrange)
        }
        return
    }
    
    if (challenges.isEmpty()) {
        EmptyChallengesState(
            icon = Icons.Default.History,
            title = "No Challenge History",
            subtitle = "Completed challenges will appear here",
            actionLabel = null,
            onAction = null
        )
        return
    }
    
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(challenges, key = { it.challenge.id }) { challenge ->
            CompletedChallengeCard(challenge = challenge)
        }
    }
}

//shows incoming challenge with accept/decline buttons
@Composable
fun PendingChallengeCard(
    challenge: ChallengeUI,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        ChallengeFireOrange,
                        ChallengeGold
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header with challenger info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Opponent avatar
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(
                            monsterDrawable(challenge.opponentAvatar, AvatarMood.HAPPY)
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(40.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${challenge.opponentName} challenges you!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = challenge.typeLabel,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                // Swords icon
                Icon(
                    imageVector = Icons.Default.SportsMartialArts,
                    contentDescription = null,
                    tint = ChallengeFireOrange,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Challenge details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ChallengeDetailItem(
                    icon = Icons.Default.Flag,
                    label = "Goal",
                    value = challenge.targetLabel
                )
                ChallengeDetailItem(
                    icon = Icons.Default.Schedule,
                    label = "Duration",
                    value = "${challenge.challenge.durationDays} days"
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Decline")
                }
                
                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChallengeVictory
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Accept!")
                }
            }
        }
    }
}

// active challenge card with progress bars
@Composable
fun ActiveChallengeCard(
    challenge: ChallengeUI,
    onCancel: (() -> Unit)?
) {
    val isPending = challenge.challenge.status == ChallengeStatus.PENDING
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = challenge.typeLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RunsterOrange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "vs ${challenge.opponentName}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                
                if (!isPending) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (challenge.isWinning) ChallengeVictory.copy(alpha = 0.2f)
                                else ChallengeFireOrange.copy(alpha = 0.2f)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = challenge.statusText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (challenge.isWinning) ChallengeVictory else ChallengeFireOrange
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (!isPending) {
                // Progress comparison
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // My progress
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "You",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = challenge.myProgressLabel,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (challenge.isWinning) ChallengeVictory else Color.DarkGray
                        )
                    }
                    
                    // VS badge
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "VS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RunsterOrange
                        )
                    }
                    
                    // Opponent progress
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = challenge.opponentName,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            maxLines = 1
                        )
                        Text(
                            text = challenge.opponentProgressLabel,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!challenge.isWinning) ChallengeFireOrange else Color.DarkGray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Progress bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // My progress bar
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(challenge.progressPercentage)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(ChallengeVictory, ChallengeVictory.copy(alpha = 0.7f))
                                    )
                                )
                        )
                    }
                    
                    // Opponent progress bar
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(challenge.opponentProgressPercentage)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(ChallengeFireOrange, ChallengeFireOrange.copy(alpha = 0.7f))
                                    )
                                )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Goal indicator
                Text(
                    text = "Goal: ${challenge.targetLabel}",
                    fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Waiting for ${challenge.opponentName} to respond...",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f)
                    )
                    
                    if (onCancel != null) {
                        TextButton(onClick = onCancel) {
                            Text("Cancel", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

//shows final results with trophy icon if won
@Composable
fun CompletedChallengeCard(challenge: ChallengeUI) {
    val isWinner = challenge.challenge.winnerId == 
        if (challenge.isChallenger) challenge.challenge.challengerId else challenge.challenge.challengedId
    val wasDeclined = challenge.challenge.status == ChallengeStatus.DECLINED
    val wasCancelled = challenge.challenge.status == ChallengeStatus.CANCELLED
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (wasDeclined || wasCancelled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            else if (isWinner) ChallengeVictory.copy(alpha = 0.1f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Result icon
                    when {
                        wasDeclined -> Icon(
                            Icons.Default.Block,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        wasCancelled -> Icon(
                            Icons.Default.Cancel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        isWinner -> Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = ChallengeGold,
                            modifier = Modifier.size(24.dp)
                        )
                        else -> Icon(
                            Icons.Default.SentimentDissatisfied,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Column {
                        Text(
                            text = challenge.typeLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "vs ${challenge.opponentName}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                
                // Result badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                wasDeclined || wasCancelled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                isWinner -> ChallengeGold.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = when {
                            wasDeclined -> "Declined"
                            wasCancelled -> "Cancelled"
                            isWinner -> "Victory!"
                            else -> "Defeat"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            wasDeclined || wasCancelled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            isWinner -> ChallengeGold
                            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        }
                    )
                }
            }
            
            if (!wasDeclined && !wasCancelled) {
                Spacer(modifier = Modifier.height(12.dp))
                
                // Final scores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("You", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(
                            text = challenge.myProgressLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isWinner) ChallengeVictory else Color.DarkGray
                        )
                    }
                    Text("—", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(challenge.opponentName, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), maxLines = 1)
                        Text(
                            text = challenge.opponentProgressLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isWinner) ChallengeVictory else Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}

//small detail item showing icon + label + value
@Composable
fun ChallengeDetailItem(
    icon: ImageVector,
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RunsterOrange,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// empty state shown when no challenges exist
@Composable
fun EmptyChallengesState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(40.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = subtitle,
                fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = RunsterOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel)
                }
            }
        }
    }
}

// dialog for creating a new challenge with type, target, and duration options
@Composable
fun CreateChallengeDialog(
    friend: Friend,
    onDismiss: () -> Unit,
    onCreate: (ChallengeType, Double, Int) -> Unit
) {
    var selectedType by remember { mutableStateOf(ChallengeType.DISTANCE) }
    var targetValue by remember { mutableStateOf("10") }
    var durationDays by remember { mutableStateOf(7) }
    
    val durationOptions = listOf(3, 7, 14, 30)
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = "Challenge ${friend.name}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Set your challenge terms",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Challenge Type Selection
                Text(
                    text = "Challenge Type",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChallengeType.entries.take(2).forEach { type ->
                        val isSelected = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = 2.dp,
                                    color = if (isSelected) RunsterOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(if (isSelected) RunsterOrange.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
                                .clickable { selectedType = type }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = when (type) {
                                        ChallengeType.DISTANCE -> Icons.Default.DirectionsRun
                                        ChallengeType.DURATION -> Icons.Default.Timer
                                        ChallengeType.RUNS_COUNT -> Icons.Default.Numbers
                                        ChallengeType.STREAK -> Icons.Default.LocalFireDepartment
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) RunsterOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when (type) {
                                        ChallengeType.DISTANCE -> "Distance"
                                        ChallengeType.DURATION -> "Time"
                                        ChallengeType.RUNS_COUNT -> "Runs"
                                        ChallengeType.STREAK -> "Streak"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) RunsterOrange else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Target Value Input
                Text(
                    text = when (selectedType) {
                        ChallengeType.DISTANCE -> "Target Distance (km)"
                        ChallengeType.DURATION -> "Target Time (minutes)"
                        ChallengeType.RUNS_COUNT -> "Number of Runs"
                        ChallengeType.STREAK -> "Streak Days"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = targetValue,
                    onValueChange = { if (it.all { c -> c.isDigit() || c == '.' }) targetValue = it },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    placeholder = {
                        Text(
                            when (selectedType) {
                                ChallengeType.DISTANCE -> "e.g., 50"
                                ChallengeType.DURATION -> "e.g., 300"
                                ChallengeType.RUNS_COUNT -> "e.g., 10"
                                ChallengeType.STREAK -> "e.g., 7"
                            }
                        )
                    },
                    trailingIcon = {
                        Text(
                            text = when (selectedType) {
                                ChallengeType.DISTANCE -> "km"
                                ChallengeType.DURATION -> "min"
                                ChallengeType.RUNS_COUNT -> "runs"
                                ChallengeType.STREAK -> "days"
                            },
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Duration Selection
                Text(
                    text = "Challenge Duration",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    durationOptions.forEach { days ->
                        val isSelected = durationDays == days
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) RunsterOrange else MaterialTheme.colorScheme.surface)
                                .clickable { durationDays = days }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${days}d",
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            val target = targetValue.toDoubleOrNull() ?: 10.0
                            onCreate(selectedType, target, durationDays)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = RunsterOrange),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Challenge!")
                    }
                }
            }
        }
    }
}

