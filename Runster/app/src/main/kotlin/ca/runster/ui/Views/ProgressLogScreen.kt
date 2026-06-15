package ca.runster.ui.Views

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ca.runster.ui.theme.RunsterBackground
import ca.runster.ui.theme.RunsterCream
import ca.runster.ui.theme.RunsterGray
import ca.runster.ui.theme.RunsterOrange
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import ca.runster.ui.viewmodels.ProgressLogViewModel
import ca.runster.ui.viewmodels.ActivityItem

val vm = ProgressLogViewModel()
@Composable
fun ProgressLogScreen(modifier: Modifier = Modifier) {
    var currentWeekStart by remember { mutableStateOf(vm.startOfWeek(LocalDate.now())) }
    val weekData = remember(currentWeekStart) { vm.sampleWeek(currentWeekStart) }
    val activities = remember(weekData) { vm.buildActivitiesFromWeek(weekData) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RunsterBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        StatGrid(
            totalDistance = weekData.totalKm,
            totalRuns = activities.size
        )

        Spacer(modifier = Modifier.height(12.dp))

        AverageDistanceCard(
            averageKmPerRun = if (activities.isNotEmpty()) weekData.totalKm / activities.size else 0.0
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Recent Activities",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        activities.forEach { activity ->
            ActivityCard(activity)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatGrid(totalDistance: Double, totalRuns: Int) {
    Row(modifier = Modifier.fillMaxWidth()) {
        StatCard(
            title = "Total Distance",
            value = String.format("%.1f km", totalDistance),
            icon = Icons.Default.DirectionsRun,
            color = RunsterOrange,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        StatCard(
            title = "Total Runs",
            value = totalRuns.toString(),
            icon = Icons.Default.ShowChart,
            color = RunsterOrange,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(RunsterCream)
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
        Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AverageDistanceCard(averageKmPerRun: Double) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(RunsterCream)
            .border(1.dp, RunsterOrange.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(text = "Average Distance", fontSize = 14.sp, color = RunsterOrange, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = String.format("%.1f km per run", averageKmPerRun), fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

private data class ActivityItem(
    val title: String,
    val date: LocalDate,
    val distanceKm: Double,
    val durationMin: Int,
    val happinessGain: Int,
    val  xpGain: Int
)

@Composable
private fun ActivityCard(item: ActivityItem) {
    val dateText = item.date.format(DateTimeFormatter.ofPattern("MMM d"))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.9f))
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
                        tint = Color.White,
                        contentDescription = "Run"
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = item.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = dateText, fontSize = 12.sp, color = RunsterGray)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = String.format("%.1f km", item.distanceKm), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RunsterOrange)
                Text(text = "⏲ ${item.durationMin}m", fontSize = 12.sp, color = RunsterGray)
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
                text = "+${item.happinessGain} Happiness  •  +${item. xpGain} XP",
                fontSize = 14.sp,
                color = Color(0xFF8B4513)
            )
        }
    }
}