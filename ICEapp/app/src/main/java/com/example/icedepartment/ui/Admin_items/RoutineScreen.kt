package com.example.icedepartment.ui.Admin_items

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.icedepartment.viewmodel.RoutineViewModel
import com.example.icedepartment.viewmodel.RoutineItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush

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
    routine: RoutineItem,
    onDelete: () -> Unit,
    onEdit: () -> Unit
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
                    text = routine.time,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = routine.subject,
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
                    text = routine.room,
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
                    text = routine.teacher,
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
                    text = routine.batch,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineScreen(onBack: () -> Unit) {
    val viewModel: RoutineViewModel = viewModel()
    val routines by viewModel.routines.collectAsState()
    var showAddRoutineDialog by remember { mutableStateOf(false) }
    var selectedDay by remember { mutableStateOf("Saturday") }
    var selectedTime by remember { mutableStateOf("8:00 AM - 9:30 AM") }
    var subject by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf("1st Year 1st Semester") }
    var isAdding by remember { mutableStateOf(false) }
    var deleteInProgress by remember { mutableStateOf<String?>(null) }
    var editRoutine by remember { mutableStateOf<RoutineItem?>(null) }
    var routineToDelete by remember { mutableStateOf<RoutineItem?>(null) }
    var selectedBatchFilter by remember { mutableStateOf("") }

    // Fetch all routines on screen load
    LaunchedEffect(Unit) {
        viewModel.fetchRoutines()
    }

    val daysOfWeek = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday")
    val timeSlots = listOf(
        "8:00 AM - 9:30 AM",
        "10:00 AM - 11:30 AM", 
        "2:00 PM - 3:30 PM",
        "4:00 PM - 5:30 PM"
    )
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

    fun openEditDialog(routine: RoutineItem) {
        editRoutine = routine
        selectedDay = routine.day
        selectedTime = routine.time
        subject = routine.subject
        room = routine.room
        teacher = routine.teacher
        batch = routine.batch
        showAddRoutineDialog = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("রুটিন", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                scrollBehavior = null
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Reset fields for new add
                    subject = ""
                    room = ""
                    teacher = ""
                    selectedDay = daysOfWeek.first()
                    selectedTime = timeSlots.first()
                    batch = batchOptions.first()
                    editRoutine = null
                    showAddRoutineDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Routine",
                    tint = Color.White
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE3F2FD),
                            Color.White
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Spacer(Modifier.height(8.dp))
            // Batch Filter Dropdown
            var batchFilterExpanded by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filter by Batch:", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(8.dp))
                ExposedDropdownMenuBox(
                    expanded = batchFilterExpanded,
                    onExpandedChange = { batchFilterExpanded = !batchFilterExpanded }
                ) {
                    OutlinedTextField(
                        value = if (selectedBatchFilter.isBlank()) "All" else selectedBatchFilter,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Batch") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = batchFilterExpanded) },
                        modifier = Modifier.menuAnchor().width(200.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = batchFilterExpanded,
                        onDismissRequest = { batchFilterExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All") },
                            onClick = {
                                selectedBatchFilter = ""
                                batchFilterExpanded = false
                            }
                        )
                        batchOptions.forEach { batchOption ->
                            DropdownMenuItem(
                                text = { Text(batchOption) },
                                onClick = {
                                    selectedBatchFilter = batchOption
                                    batchFilterExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            // Day Selector
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
            // Routine List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val batchOrder = batchOptions
                val filteredRoutines = if (selectedBatchFilter.isBlank()) routines else routines.filter { it.batch == selectedBatchFilter }
                val dayRoutines = filteredRoutines
                    .filter { it.day == selectedDay }
                    .sortedBy { batchOrder.indexOf(it.batch) }
                if (dayRoutines.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "No routines for $selectedDay",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Click 'Add Routine' to create one",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                } else {
                    items(dayRoutines, key = { it.hashCode() }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onDelete = {
                                routineToDelete = routine
                            },
                            onEdit = { openEditDialog(routine) }
                        )
                    }
                }
            }
            // Add Routine Dialog
            if (showAddRoutineDialog) {
                AlertDialog(
                    onDismissRequest = {
                        showAddRoutineDialog = false
                        editRoutine = null
                    },
                    title = { Text(if (editRoutine != null) "Edit Routine" else "Add New Routine") },
                    text = {
                        Column {
                            // Day Selection (Dropdown)
                            var dayExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = dayExpanded,
                                onExpandedChange = { dayExpanded = !dayExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedDay,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Day") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dayExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = dayExpanded,
                                    onDismissRequest = { dayExpanded = false }
                                ) {
                                    daysOfWeek.forEach { day ->
                                        DropdownMenuItem(
                                            text = { Text(day) },
                                            onClick = {
                                                selectedDay = day
                                                dayExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            // Time Selection (Dropdown)
                            var timeExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = timeExpanded,
                                onExpandedChange = { timeExpanded = !timeExpanded }
                            ) {
                                OutlinedTextField(
                                    value = selectedTime,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Time") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = timeExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = timeExpanded,
                                    onDismissRequest = { timeExpanded = false }
                                ) {
                                    timeSlots.forEach { time ->
                                        DropdownMenuItem(
                                            text = { Text(time) },
                                            onClick = {
                                                selectedTime = time
                                                timeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            // Batch Selection (Dropdown)
                            var batchExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = batchExpanded,
                                onExpandedChange = { batchExpanded = !batchExpanded }
                            ) {
                                OutlinedTextField(
                                    value = batch,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Batch") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = batchExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = batchExpanded,
                                    onDismissRequest = { batchExpanded = false }
                                ) {
                                    batchOptions.forEach { batchOption ->
                                        DropdownMenuItem(
                                            text = { Text(batchOption) },
                                            onClick = {
                                                batch = batchOption
                                                batchExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            // Subject Input
                            OutlinedTextField(
                                value = subject,
                                onValueChange = { subject = it },
                                label = { Text("Subject") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Room Input
                            OutlinedTextField(
                                value = room,
                                onValueChange = { room = it },
                                label = { Text("Room") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Teacher Input
                            OutlinedTextField(
                                value = teacher,
                                onValueChange = { teacher = it },
                                label = { Text("Teacher") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (subject.isNotBlank() && room.isNotBlank() && teacher.isNotBlank() && !isAdding) {
                                    isAdding = true
                                    val newRoutine = RoutineItem(
                                        day = selectedDay,
                                        time = selectedTime,
                                        subject = subject,
                                        room = room,
                                        teacher = teacher,
                                        batch = batch
                                    )
                                    if (editRoutine != null) {
                                        // Update: delete old, add new
                                        viewModel.deleteRoutine(editRoutine!!) {
                                            viewModel.addRoutine(newRoutine) {
                                                isAdding = false
                                                subject = ""
                                                room = ""
                                                teacher = ""
                                                showAddRoutineDialog = false
                                                editRoutine = null
                                                viewModel.fetchRoutines() // Refresh after add
                                            }
                                        }
                                    } else {
                                        // Add new
                                        viewModel.addRoutine(newRoutine) {
                                            isAdding = false
                                            subject = ""
                                            room = ""
                                            teacher = ""
                                            showAddRoutineDialog = false
                                            viewModel.fetchRoutines() // Refresh after add
                                        }
                                    }
                                }
                            }
                        ) {
                            Text(if (editRoutine != null) "Update" else "Add")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showAddRoutineDialog = false
                            editRoutine = null
                        }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
    // Delete confirmation dialog
    if (routineToDelete != null) {
        AlertDialog(
            onDismissRequest = { routineToDelete = null },
            title = { Text("Delete Routine") },
            text = { Text("Do you want to delete this routine?") },
            confirmButton = {
                Button(onClick = {
                    viewModel.deleteRoutine(routineToDelete!!) {
                        routineToDelete = null
                        viewModel.fetchRoutines() // Refresh after delete
                    }
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { routineToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}