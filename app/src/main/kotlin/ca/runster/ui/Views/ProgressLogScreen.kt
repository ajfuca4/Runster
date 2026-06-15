package ca.runster.ui.Views

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import ca.runster.ui.theme.RunsterBackground
import ca.runster.ui.theme.RunsterCream
import ca.runster.ui.theme.RunsterGray
import ca.runster.ui.theme.RunsterOrange
import kotlinx.datetime.*
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import ca.runster.ui.viewmodels.ProgressLogViewModel
import ca.runster.ui.viewmodels.ActivityItem
import androidx.lifecycle.viewmodel.compose.viewModel

//displays running history with stats and activity cards
@Composable
fun ProgressLogScreen(
    modifier: Modifier = Modifier,
    activities: List<ActivityItem>,
    viewModel: ProgressLogViewModel = viewModel(),
    userId: String? = null
) {
    val databaseActivities by viewModel.activities.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    val displayActivities = if (databaseActivities.isNotEmpty()) databaseActivities else activities
    
    var currentWeekStart by remember { mutableStateOf(viewModel.startOfWeek(Clock.System.now().toLocalDateTime(TimeZone.UTC).date)) }
    val weekData = remember(currentWeekStart, displayActivities, userId) { 
        userId?.let { 
            viewModel.getWeekProgress(it, currentWeekStart, goalKm = 20.0) 
        } ?: viewModel.getWeekProgress("", currentWeekStart, goalKm = 20.0)
    }
    
    LaunchedEffect(userId) {
        userId?.let { viewModel.loadActivities(it) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("progressLogScreenColumn")
    ) {
        StatGrid(
            totalDistance = viewModel.calcTotal(displayActivities),
            totalRuns = displayActivities.size
        )

        Spacer(modifier = Modifier.height(12.dp))

        AverageDistanceCard(
            averageKmPerRun = if (displayActivities.isNotEmpty()) viewModel.calcTotal(displayActivities) / displayActivities.size else 0.0,
            modifier = Modifier.testTag("averageDistanceCard")
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Recent Activities",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("recentActivitiesTitle")
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading activities...", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        } else if (displayActivities.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No activities yet. Add your first run!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        } else {
            displayActivities.forEachIndexed { index, activity ->
                ActivityCard(activity, modifier = Modifier.testTag("activityCard_$index"))
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

// top stats row showing total distance and run count
@Composable
private fun StatGrid(totalDistance: Double, totalRuns: Int) {
    Row(modifier = Modifier.fillMaxWidth()) {
        StatCard(
            title = "Total Distance",
            value = String.format("%.1f km", totalDistance),
            icon = Icons.Default.DirectionsRun,
            color = RunsterOrange,
            modifier = Modifier
                .weight(1f)
                .testTag("totalDistanceCard")
        )
        Spacer(modifier = Modifier.width(12.dp))
        StatCard(
            title = "Total Runs",
            value = totalRuns.toString(),
            icon = Icons.Default.ShowChart,
            color = RunsterOrange,
            modifier = Modifier
                .weight(1f)
                .testTag("totalRunsCard")
        )
    }
}

//reusable stat card component with icon and value
@Composable
private fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, RunsterOrange.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, fontSize = 14.sp, color = RunsterOrange, fontWeight = FontWeight.SemiBold)
            Icon(
                imageVector = icon,
                contentDescription = "Run",
                tint = color
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

// shows average km per run across all activities
@Composable
private fun AverageDistanceCard(averageKmPerRun: Double, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, RunsterOrange.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(text = "Average Distance", fontSize = 14.sp, color = RunsterOrange, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = String.format("%.1f km per run", averageKmPerRun), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

// individual activity card with distance, time and rewards
@Composable
private fun ActivityCard(item: ActivityItem, modifier: Modifier = Modifier) {
    val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val dateText = "${monthNames[item.date.monthNumber - 1]} ${item.date.dayOfMonth}"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, RunsterGray.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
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
                        .background(RunsterOrange, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        contentDescription = "Run"
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("activityTitle").widthIn(max=200.dp)
                    )
                    Text(
                        text = dateText,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.testTag("activityDate")
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format("%.1f km", item.distanceKm),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = RunsterOrange,
                    modifier = Modifier.testTag("activityDistance")
                )
                Text(
                    text = "⏲ ${item.durationMin}m",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.testTag("activityDuration")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(RunsterOrange.copy(alpha = 0.15f))
                .padding(12.dp)
        ) {
            Text(
                text = "+${item.happinessGain} Happiness  •  +${item.xpGain} XP",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("activityRewards")
            )
        }
    }
}