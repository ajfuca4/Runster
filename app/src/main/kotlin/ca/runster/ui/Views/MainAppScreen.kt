package ca.runster.ui.Views

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.runster.ui.theme.*
import ca.runster.ui.viewmodels.HomeViewModel
import ca.runster.ui.viewmodels.ProgressLogViewModel
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import ca.runster.BuildConfig
import ca.runster.ui.viewmodels.ChallengesViewModel
import ca.runster.ui.viewmodels.Friend
import ca.runster.domain.AvatarMood


//simple data class for navigation items in bottom bar
data class NavItem(
    val title: String,
    val icon: ImageVector
)

//main app container with bottom navigation and horizontal pager
@Composable
fun MainAppScreen(
    modifier: Modifier = Modifier.background(MaterialTheme.colorScheme.background).statusBarsPadding(),
    viewModel: HomeViewModel = viewModel(),
    progressLogViewModel: ProgressLogViewModel = viewModel(),
    challengesViewModel: ChallengesViewModel = viewModel(),
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    // Don't cache these - they need to update when switching accounts
    val userId = ca.runster.data.UserAuthService.getUserId(context)
    val userName = ca.runster.data.UserAuthService.getUserName(context)
    val isStravaUser = ca.runster.data.UserAuthService.isStravaUser(context)
    val monsterState by viewModel.monsterState.collectAsState()
    val refreshTrigger by viewModel.activityRefreshTrigger.collectAsState()
    
    LaunchedEffect(userId, refreshTrigger) {
        userId?.let {
            viewModel.loadDatabaseActivities(it)
            viewModel.loadAvatarFromDatabase(it)
            progressLogViewModel.loadActivities(it)
            challengesViewModel.loadChallenges(it)
        }
    }
    
    val databaseActivities by viewModel.databaseActivities.collectAsState()
    val stravaActivities = viewModel.activities
    
    // merge database activities with any strava activities for display
    val uiActivities = remember(databaseActivities, stravaActivities) {
        val dbItems = databaseActivities.map { runActivity ->
            val date = runActivity.startTimeUtc.toLocalDateTime(TimeZone.UTC).date
            val happinessGain = (runActivity.distanceKm * 2).toInt().coerceAtLeast(5)
            val xpGain = (runActivity.distanceKm * 3).toInt().coerceAtLeast(8)
            val title = when (runActivity.source) {
                ca.runster.domain.ActivitySource.MANUAL -> "Manual Run"
                ca.runster.domain.ActivitySource.STRAVA -> "Strava Run"
                else -> "Run"
            }
            
            ca.runster.ui.viewmodels.ActivityItem(
                title = title,
                date = date,
                distanceKm = runActivity.distanceKm,
                durationMin = runActivity.movingTimeMin,
                happinessGain = happinessGain,
                xpGain = xpGain,
                source = runActivity.source.name
            )
        }
        
        val stravaItems = stravaActivities.map { a ->
            ca.runster.ui.viewmodels.ActivityItem(
                title = a.name,
                date = a.startDate?.let {
                    Instant.parse(it).toLocalDateTime(TimeZone.currentSystemDefault()).date
                } ?: Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date,
                distanceKm = (a.distance ?: 0.0) / 1000.0,
                durationMin = (a.movingTime ?: 0) / 60,
                happinessGain = 10,
                xpGain = 20,
                source = "STRAVA"
            )
        }
        
        (dbItems + stravaItems).sortedByDescending { it.date }
    }




    val navItems = listOf(
        NavItem("Friends", Icons.Default.Group),
        NavItem("Challenges", Icons.Default.EmojiEvents),
        NavItem("Monster", Icons.Default.Pets),
        NavItem("Progress Log", Icons.Default.Assessment),
        NavItem("Settings", Icons.Default.Settings)
    )
    
    val pagerState = rememberPagerState(
        initialPage = 2,
        pageCount = { navItems.size }
    )
    
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        viewModel.performDailyCheckIn()
    }
    
    Scaffold(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        topBar = {
            TopBar(
                title = navItems[pagerState.currentPage].title
            )
        },
        bottomBar = {
            BottomNavigationBar(
                items = navItems,
                currentPage = pagerState.currentPage,
                onItemClick = { index ->
                    scope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag("horizontalPager")
        ) { page ->
            when (page) {
                0 -> FriendsScreen(
                    onChallengeFriend = { friend ->
                        challengesViewModel.showCreateChallengeDialog(friend)
                        scope.launch {
                            pagerState.animateScrollToPage(1)
                        }
                    }
                )
                1 -> ChallengesScreen(
                    viewModel = challengesViewModel,
                    currentUserName = userName ?: "Runner",
                    currentUserAvatar = monsterState.avatarNum,
                    onNavigateToFriends = {
                        scope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    }
                )
                2 -> MonsterScreen(viewModel = viewModel)
                3 -> ProgressLogScreen(
                    activities = uiActivities,
                    viewModel = progressLogViewModel,
                    userId = userId
                )
                4 -> SettingsScreen(viewModel = viewModel, onLogout = onLogout)
            }
        }
    }
}

// simple top bar that shows current screen name
@Composable
fun TopBar(
    title: String
) {
    Box(
        modifier = Modifier
            .height(59.dp)
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.testTag("topBarTitle")
            )
        }
    }
}

// bottom nav with animated selection indicator
@Composable
fun BottomNavigationBar(
    items: List<NavItem>,
    currentPage: Int,
    onItemClick: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 12.dp, horizontal = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface)
                .testTag("bottomNavigationBar"),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                BottomNavItem(
                    icon = item.icon,
                    isSelected = currentPage == index,
                    onClick = { onItemClick(index) },
                    testTag = "bottomNavItem_$index"
                )
            }
        }
    }
}

//individual nav item with animated color and size
@Composable
fun BottomNavItem(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String = "bottomNavItem"
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) RunsterOrange else Color.Transparent,
        animationSpec = tween(durationMillis = 300),
        label = "background"
    )
    
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        animationSpec = tween(durationMillis = 300),
        label = "icon"
    )
    
    val size by animateDpAsState(
        targetValue = if (isSelected) 56.dp else 48.dp,
        animationSpec = tween(durationMillis = 300),
        label = "size"
    )
    
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(
                onClick = onClick,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(28.dp)
        )
    }
}

//wrapper for compose color animation
@Composable
private fun animateColorAsState(
    targetValue: Color,
    animationSpec: androidx.compose.animation.core.AnimationSpec<Color>,
    label: String
): State<Color> {
    return androidx.compose.animation.animateColorAsState(
        targetValue = targetValue,
        animationSpec = animationSpec,
        label = label
    )
}