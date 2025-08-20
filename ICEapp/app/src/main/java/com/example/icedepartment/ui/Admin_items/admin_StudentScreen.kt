package com.example.icedepartment.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset

import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow

import androidx.compose.ui.draw.shadow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentScreen(
    onBack: () -> Unit,
    authViewModel: com.example.icedepartment.viewmodel.AuthViewModel,
    onRequestsClick: () -> Unit = {}
) {
    val students by authViewModel.allStudents.collectAsState()
    val error by authViewModel.errorState.collectAsState()
    val isLoading = students.isEmpty() && error.isNullOrBlank()
    var showEditDialog by remember { mutableStateOf<com.example.icedepartment.model.User?>(null) }
    var showDeleteDialog by remember { mutableStateOf<com.example.icedepartment.model.User?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        authViewModel.fetchAllStudents()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Management", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Requests") },
                            onClick = {
                                showMenu = false
                                onRequestsClick()
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                !error.isNullOrBlank() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(error ?: "Unknown error", color = MaterialTheme.colorScheme.error)
                    }
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Modern Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            placeholder = { Text("Search by name, roll, reg no, email, batch...") },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        val filteredStudents = if (searchQuery.isBlank()) students else students.filter {
                            it.name.contains(searchQuery, ignoreCase = true) ||
                            it.uid.contains(searchQuery, ignoreCase = true) ||
                            it.regNo.contains(searchQuery, ignoreCase = true) ||
                            it.email.contains(searchQuery, ignoreCase = true) ||
                            it.batch.contains(searchQuery, ignoreCase = true)
                        }
                        if (filteredStudents.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No students found.", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground))
                            }
                        } else {
                            val grouped = filteredStudents.sortedByDescending { it.uid }.groupBy { it.uid.take(2) }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 12.dp),
                                contentPadding = PaddingValues(bottom = 40.dp)
                            ) {
                                grouped.forEach { (prefix, group) ->
                                    item {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 16.dp),
                                            shape = RoundedCornerShape(24.dp),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                                            )
                                        ) {
                                            Column(modifier = Modifier.padding(20.dp)) {
            Text(
                                                    text = "Roll starts with: $prefix Series...",
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        letterSpacing = 1.2.sp
                                                    )
                                                )
                                                Spacer(modifier = Modifier.height(16.dp))
                                                group.sortedByDescending { it.uid }.forEachIndexed { idx, student ->
                                                    Card(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 8.dp),
                                                        shape = RoundedCornerShape(16.dp),
                                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = if (idx % 2 == 0)
                                                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                                            else
                                                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                                        )
                                                    ) {
                                                        Column(
                                                            modifier = Modifier
                                                                .padding(horizontal = 18.dp, vertical = 14.dp)
                                                        ) {
                                                            Text("Name: ${student.name}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 19.sp))
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text("Roll: ${student.uid}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary))
                                                            Text("Reg No: ${student.regNo}", style = MaterialTheme.typography.bodyMedium)
                                                            Text("Email: ${student.email}", style = MaterialTheme.typography.bodyMedium)
                                                            Text("Phone: ${student.phone}", style = MaterialTheme.typography.bodyMedium)
                                                            Text("Batch: ${student.batch}", style = MaterialTheme.typography.bodyMedium)
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End
                                                            ) {
                                                                IconButton(onClick = { showEditDialog = student }) {
                                                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                                                }
                                                                IconButton(onClick = { showDeleteDialog = student }) {
                                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                                                }
                                                            }
                                                        }
                                                    }
                                                    if (idx != group.lastIndex) {
                                                        Canvas(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(1.dp)
                                                                .padding(vertical = 8.dp)
                                                        ) {
                                                            val dashWidth = 10f
                                                            val dashGap = 8f
                                                            var x = 0f
                                                            val y = size.height / 2
                                                            while (x < size.width) {
                                                                drawLine(
                                                                    color = Color.Blue,
                                                                    start = Offset(x, y),
                                                                    end = Offset(x + dashWidth, y),
                                                                    strokeWidth = 1.5f
                                                                )
                                                                x += dashWidth + dashGap
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showEditDialog != null) {
            EditStudentDialog(
                student = showEditDialog!!,
                onDismiss = { showEditDialog = null },
                onSave = { updatedUser ->
                    authViewModel.editStudent(updatedUser) { success ->
                        showEditDialog = null
                    }
                }
            )
        }
        if (showDeleteDialog != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text("Delete Student") },
                text = { Text("Are you sure you want to delete this student?") },
                confirmButton = {
                    Button(onClick = {
                        authViewModel.deleteStudent(showDeleteDialog!!.uid) { success ->
                            showDeleteDialog = null
                        }
                    }) { Text("Delete") }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showDeleteDialog = null }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun EditStudentDialog(student: com.example.icedepartment.model.User, onDismiss: () -> Unit, onSave: (com.example.icedepartment.model.User) -> Unit) {
    var name by remember { mutableStateOf(student.name) }
    var email by remember { mutableStateOf(student.email) }
    var phone by remember { mutableStateOf(student.phone) }
    var batch by remember { mutableStateOf(student.batch) }
    var regNo by remember { mutableStateOf(student.regNo) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Student") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
                OutlinedTextField(value = batch, onValueChange = { batch = it }, label = { Text("Batch") })
                OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Reg No") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(student.copy(name = name, email = email, phone = phone, batch = batch, regNo = regNo))
            }) { Text("Save") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
} 