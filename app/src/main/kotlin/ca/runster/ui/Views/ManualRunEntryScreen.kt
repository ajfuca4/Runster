package ca.runster.ui.Views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.CheckCircle
import ca.runster.ui.theme.*
import kotlinx.datetime.*

//form for entering a run manually when not using strava
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualRunEntryScreen(
    modifier: Modifier = Modifier,
    onSave: (distanceKm: Double, movingTimeMin: Int, startTime: Instant) -> Unit,
    onCancel: () -> Unit,
    saveError: String? = null,
    saveSuccess: Boolean = false
) {
    var distanceText by remember { mutableStateOf("") }
    var timeHoursText by remember { mutableStateOf("") }
    var timeMinutesText by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(Clock.System.now().toLocalDateTime(TimeZone.UTC).date) }
    var selectedTime by remember { mutableStateOf(Clock.System.now().toLocalDateTime(TimeZone.UTC).time) }
    
    val distance = distanceText.toDoubleOrNull() ?: 0.0
    val hours = timeHoursText.toIntOrNull() ?: 0
    val minutes = timeMinutesText.toIntOrNull() ?: 0
    val totalMinutes = hours * 60 + minutes
    
    val isFormValid = distance > 0 && totalMinutes > 0
    
    val startTimeInstant = remember(selectedDate, selectedTime) {
        val dateTime = LocalDateTime(selectedDate, selectedTime)
        dateTime.toInstant(TimeZone.UTC)
    }


    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp)
        ) {
            Text(
                text = "Add Run Manually",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = RunsterOrange,
                modifier = Modifier.padding(bottom = 24.dp)
            )

        OutlinedTextField(
            value = distanceText,
            onValueChange = { newValue ->
                if (newValue.isEmpty() || newValue.toDoubleOrNull() != null) {
                    distanceText = newValue
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Distance (km)") },
            placeholder = { Text("e.g., 5.5") },
            singleLine = true,
            supportingText = {
                if (distance > 0) {
                    Text("${String.format("%.2f", distance)} km")
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RunsterOrange,
                focusedLabelColor = RunsterOrange
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Duration",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = timeHoursText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.toIntOrNull() != null) {
                        timeHoursText = newValue
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Hours") },
                placeholder = { Text("0") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )

            OutlinedTextField(
                value = timeMinutesText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.toIntOrNull() != null) {
                        timeMinutesText = newValue
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Minutes") },
                placeholder = { Text("30") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )
        }

        if (totalMinutes > 0) {
            Text(
                text = "Total: ${totalMinutes} minutes",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Date & Time",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            var yearText by remember { mutableStateOf(selectedDate.year.toString()) }
            var monthText by remember { mutableStateOf(selectedDate.monthNumber.toString()) }
            var dayText by remember { mutableStateOf(selectedDate.dayOfMonth.toString()) }

            OutlinedTextField(
                value = yearText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || (newValue.toIntOrNull()?.let { it in 1900..2100 } == true)) {
                        yearText = newValue
                        val year = yearText.toIntOrNull() ?: selectedDate.year
                        val month = monthText.toIntOrNull() ?: selectedDate.monthNumber
                        val day = dayText.toIntOrNull() ?: selectedDate.dayOfMonth
                        try {
                            selectedDate = LocalDate(year, month, day.coerceIn(1, 28))
                        } catch (_: Exception) {}
                    }
                },
                modifier = Modifier.weight(1.2f),
                label = { Text("Year") },
                placeholder = { Text("2025") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )

            OutlinedTextField(
                value = monthText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || (newValue.toIntOrNull()?.let { it in 1..12 } == true)) {
                        monthText = newValue
                        val year = yearText.toIntOrNull() ?: selectedDate.year
                        val month = monthText.toIntOrNull() ?: selectedDate.monthNumber
                        val day = dayText.toIntOrNull() ?: selectedDate.dayOfMonth
                        try {
                            selectedDate = LocalDate(year, month, day.coerceIn(1, 28))
                        } catch (_: Exception) {}
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Month") },
                placeholder = { Text("1-12") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )

            OutlinedTextField(
                value = dayText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || (newValue.toIntOrNull()?.let { it in 1..31 } == true)) {
                        dayText = newValue
                        val year = yearText.toIntOrNull() ?: selectedDate.year
                        val month = monthText.toIntOrNull() ?: selectedDate.monthNumber
                        val day = dayText.toIntOrNull() ?: selectedDate.dayOfMonth
                        try {
                            selectedDate = LocalDate(year, month, day)
                        } catch (_: Exception) {}
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Day") },
                placeholder = { Text("1-31") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            var hourText by remember { mutableStateOf(selectedTime.hour.toString()) }
            var minuteText by remember { mutableStateOf(selectedTime.minute.toString()) }

            OutlinedTextField(
                value = hourText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || (newValue.toIntOrNull()?.let { it in 0..23 } == true)) {
                        hourText = newValue
                        selectedTime = LocalTime(hourText.toIntOrNull() ?: 0, selectedTime.minute)
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Hour (0-23)") },
                placeholder = { Text("12") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )

            Text(
                text = ":",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = minuteText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || (newValue.toIntOrNull()?.let { it in 0..59 } == true)) {
                        minuteText = newValue
                        selectedTime = LocalTime(selectedTime.hour, minuteText.toIntOrNull() ?: 0)
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Minute (0-59)") },
                placeholder = { Text("30") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RunsterOrange,
                    focusedLabelColor = RunsterOrange
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        //error card shows db save failures
        saveError?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        //success message shown briefly after save
        if (saveSuccess) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Run saved successfully!",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(
                    text = "Cancel",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Button(
                onClick = {
                    onSave(distance, totalMinutes, startTimeInstant)
                },
                enabled = isFormValid,
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RunsterOrange
                )
            ) {
                Text(
                    text = "Save Run",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        }
    }
}


