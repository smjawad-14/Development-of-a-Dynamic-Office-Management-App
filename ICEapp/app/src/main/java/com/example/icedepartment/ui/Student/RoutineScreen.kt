package com.example.icedepartment.ui.Student

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.icedepartment.viewmodel.RoutineViewModel
import com.example.icedepartment.viewmodel.RoutineItem
import org.threeten.bp.LocalDate
import org.threeten.bp.format.TextStyle
import java.util.Locale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.util.Log
import androidx.navigation.NavController
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineScreen(
    modifier: Modifier = Modifier,
    currentUserBatch: String = "",
    navController: NavController? = null // Add navController for navigation
) {
    val daysOfWeek = listOf(
        "Saturday", "Sunday", "Monday", "Tuesday", "Wednesday"
    )

    val viewModel: RoutineViewModel = viewModel()
    val routines by viewModel.routines.collectAsState()
    var selectedDay by remember { mutableStateOf("Saturday") }
    var selectedBatchFilter by remember { mutableStateOf(currentUserBatch) }

    // Automatically fetch routines for the selected batch when batch changes
    LaunchedEffect(selectedBatchFilter) {
        Log.d("ROUTINE_DEBUG", "RoutineScreen: selectedBatchFilter changed to '$selectedBatchFilter'")
        if (selectedBatchFilter.isNotBlank()) {
            viewModel.fetchRoutinesForBatch(selectedBatchFilter)
        }
    }

    // Improved batch filtering logic
    val filteredRoutines = if (selectedBatchFilter.isBlank()) {
        emptyList()
    } else {
        val userBatchNormalized = selectedBatchFilter.trim().lowercase().replace(" ", "")
        routines.filter { routine ->
            val routineBatchNormalized = routine.batch.trim().lowercase().replace(" ", "")
            Log.d("ROUTINE_DEBUG", "Comparing selected batch '$userBatchNormalized' with routine batch '$routineBatchNormalized'")
            routineBatchNormalized == userBatchNormalized
        }
    }

    // Get today's day name
    val today = LocalDate.now()
    val todayEnglish = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

    // Get tomorrow's day name
    val tomorrow = today.plusDays(1)
    val tomorrowEnglish = tomorrow.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)

    // Get class counts
    val todayClasses = filteredRoutines.filter { it.day == todayEnglish }
    val todayClassCount = todayClasses.size
    val tomorrowClasses = filteredRoutines.filter { it.day == tomorrowEnglish }
    val tomorrowClassCount = tomorrowClasses.size
    val totalWeeklyClasses = filteredRoutines.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            // Header with batch info and filter
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "My Routine",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Batch Filter Dropdown
                    var batchFilterExpanded by remember { mutableStateOf(false) }
                    val batchOptions = listOf(
                        "1st Year 1st Semester",
                        "1st Year 2nd Semester",
                        "2nd Year 1st Semester",
                        "2nd Year 2nd Semester",
                        "3rd Year 1st Semester",
                        "3rd Year 2nd Semester",
                        "4th Year 1st Semester",
                        "4th Year 2nd Semester"
                    )

                    // In the Row, wrap the OutlinedTextField with a Box and apply Modifier.weight(2f) to the Box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Batch Filter:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier.weight(2f)
                        ) {
                            OutlinedTextField(
                                value = selectedBatchFilter,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier.clickable { batchFilterExpanded = true },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        modifier = Modifier.clickable { batchFilterExpanded = true }
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                            DropdownMenu(
                                expanded = batchFilterExpanded,
                                onDismissRequest = { batchFilterExpanded = false }
                            ) {
                                batchOptions.forEach { batch ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = batch,
                                                color = if (batch == currentUserBatch)
                                                    MaterialTheme.colorScheme.primary
                                                else
                                                    MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            selectedBatchFilter = batch
                                            batchFilterExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (currentUserBatch.isNotBlank()) {
                        Text(
                            text = "Your Batch: $currentUserBatch",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Today: $todayEnglish ($todayClassCount classes)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tomorrow: $tomorrowEnglish ($tomorrowClassCount classes)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total classes this week: $totalWeeklyClasses",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            // Day selector
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(daysOfWeek) { day ->
                    DayChip(
                        day = day,
                        isSelected = selectedDay == day,
                        onClick = { selectedDay = day }
                    )
                }
            }
        }
        item {
            // Weekly summary
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Weekly Class Count",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "See the number of classes for each day below",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                    if (totalWeeklyClasses > 0) {
                        val maxDay = daysOfWeek.maxByOrNull { day ->
                            filteredRoutines.count { it.day == day }
                        } ?: ""
                        Text(
                            text = "Most classes: $maxDay",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(daysOfWeek) { day ->
                            val dayClassCount = filteredRoutines.filter { it.day == day }.size
                            WeeklyDayChip(
                                day = day,
                                classCount = dayClassCount,
                                isToday = day == todayEnglish
                            )
                        }
                    }
                }
            }
        }
        item {
            // Class count for selected day
            val dayRoutines = filteredRoutines.filter { it.day == selectedDay }
            val classCount = dayRoutines.size
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$selectedDay Classes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Total: $classCount classes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                        if (classCount > 0) {
                            Text(
                                text = "First class: ${dayRoutines.firstOrNull()?.time ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Last class: ${dayRoutines.lastOrNull()?.time ?: ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
        // Routine for selected day
        val dayRoutines = filteredRoutines.filter { it.day == selectedDay }
        if (dayRoutines.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "$selectedDay has no classes",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray
                        )
                        if (currentUserBatch.isEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No batch information found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No classes scheduled for your batch",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        } else {
            items(dayRoutines, key = { it.hashCode() }) { routineItem ->
                RoutineCard(routineItem = routineItem)
            }
        }
    }
}

@Composable
fun DayChip(
    day: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        )
    ) {
        Text(
            text = day,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun RoutineCard(
    routineItem: RoutineItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Time: ${routineItem.time}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Subject: ${routineItem.subject}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Room: ${routineItem.room}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Teacher: ${routineItem.teacher}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.School,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Batch: ${routineItem.batch}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun WeeklyDayChip(
    day: String,
    classCount: Int,
    isToday: Boolean
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isToday) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isToday) 4.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = day,
                style = MaterialTheme.typography.bodySmall,
                color = if (isToday) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$classCount classes",
                style = MaterialTheme.typography.bodySmall,
                color = if (isToday) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                fontWeight = FontWeight.Medium
            )
        }
    }
} 