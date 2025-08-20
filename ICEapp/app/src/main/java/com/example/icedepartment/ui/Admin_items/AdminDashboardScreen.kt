package com.example.icedepartment.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.icedepartment.viewmodel.NoticeViewModel
import kotlinx.coroutines.launch
import com.example.icedepartment.ui.Admin_items.ApplicationScreen
import com.example.icedepartment.ui.Admin_items.FinanceFundsScreen
import com.example.icedepartment.ui.Admin_items.NoticeScreen
import com.example.icedepartment.ui.Admin_items.RoutineScreen
import androidx.navigation.NavController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.sp

import com.example.icedepartment.ui.Admin_items.AdminChatboxScreen

sealed class AdminScreen {
    object Dashboard : AdminScreen()
    object Noticeboard : AdminScreen()
    object Result : AdminScreen()
    object FormFillUp : AdminScreen()
    object AddStudent : AdminScreen()
    object AddTeacher : AdminScreen()
    object Teacher : AdminScreen()
    object Student : AdminScreen()
    object Chatbox : AdminScreen()
    object Notice : AdminScreen()
    object Application : AdminScreen()
    object FinanceFunds : AdminScreen()
    object Routine : AdminScreen()
    object Requests : AdminScreen() // NEW
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(
    onLogout: () -> Unit,
    noticeViewModel: NoticeViewModel,
    navController: NavController,
    authViewModel: com.example.icedepartment.viewmodel.AuthViewModel
) {
    var showMenu by remember { mutableStateOf(false) }
    var currentScreen by remember { mutableStateOf<AdminScreen>(AdminScreen.Dashboard) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // আধুনিক গ্রেডিয়েন্ট ব্যাকগ্রাউন্ড ও গ্রিটিং
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        ModalNavigationDrawer(
            drawerContent = {
                ModalDrawerSheet {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Drawer Header English
                        Text(
                            text = "Information & Communication Engineering (Admin Panel)",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                        Divider()
                        DrawerItem("Teacher") { 
                            currentScreen = AdminScreen.Teacher
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem("Student") { 
                            currentScreen = AdminScreen.Student
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem("Chatbox") { 
                            currentScreen = AdminScreen.Chatbox
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem("Notice") { 
                            currentScreen = AdminScreen.Notice
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem("Application") { 
                            currentScreen = AdminScreen.Application
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem("Finance") { 
                            currentScreen = AdminScreen.FinanceFunds
                            scope.launch { drawerState.close() }
                        }
                        DrawerItem("Routine") { 
                            currentScreen = AdminScreen.Routine
                            scope.launch { drawerState.close() }
                        }
                    }
                }
            },
            drawerState = drawerState,
            gesturesEnabled = true
        ) {
            when (currentScreen) {
                AdminScreen.Dashboard -> {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                        "Admin Dashboard",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(Icons.Default.Menu, contentDescription = "Menu")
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
                                            text = { Text("Settings") },
                                    onClick = { /* Handle settings */ showMenu = false }
                                )
                                DropdownMenuItem(
                                            text = { Text("Logout") },
                                    onClick = { onLogout(); showMenu = false }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                        )
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // Greeting English
                    Text(
                        text = "Welcome, Admin!",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(start = 12.dp, top = 18.dp, bottom = 8.dp)
                    )
                    Text(
                        text = "Quick access from dashboard",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 12.dp, bottom = 18.dp)
                    )
                    // Section Title
                    Text(
                        text = "Dashboard Options",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    // Modern Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        item {
                            AdminDashboardCard(
                                title = "Noticeboard",
                                icon = Icons.Default.Chat,
                                color = Color(0xFF90CAF9)
                            ) { currentScreen = AdminScreen.Noticeboard }
                        }
                        item {
                            AdminDashboardCard(
                                title = "Result",
                                icon = Icons.Default.MoreVert,
                                color = Color(0xFFA5D6A7)
                            ) { currentScreen = AdminScreen.Result }
                        }
                        item {
                            AdminDashboardCard(
                                title = "Form fill up",
                                icon = Icons.Default.Menu,
                                color = Color(0xFF008A96)
                            ) { currentScreen = AdminScreen.FormFillUp }
                        }
                        item {
                            AdminDashboardCard(
                                title = "Add Student",
                                icon = Icons.Default.Person,
                                color = Color(0xFFFFAB91)
                            ) { currentScreen = AdminScreen.AddStudent }
                        }
                        item {
                            AdminDashboardCard(
                                title = "Add Teacher",
                                icon = Icons.Default.Person,
                                color = Color(0xFFCE93D8)
                            ) { currentScreen = AdminScreen.AddTeacher }
                        }
                        item {
                            AdminDashboardCard(
                                title = "Routine",
                                icon = Icons.Default.Schedule,
                                color = Color(0xFF80CBC4)
                            ) { currentScreen = AdminScreen.Routine }
                        }
                    }
                }
                    }
                }
                    AdminScreen.Noticeboard -> NoticeScreen(
                        onBack = { currentScreen = AdminScreen.Dashboard },
                        noticeViewModel = noticeViewModel,
                        currentUserId = "admin",
                        currentUserName = "Admin",
                        currentUserType = "admin"
                    )
                    AdminScreen.Result -> ResultScreen(onBack = { currentScreen = AdminScreen.Dashboard })
                    AdminScreen.FormFillUp -> FormFillUpScreen(onBack = { currentScreen = AdminScreen.Dashboard })
                    AdminScreen.AddStudent -> AddStudentScreen(onBack = { currentScreen = AdminScreen.Dashboard }, authViewModel = authViewModel)
                AdminScreen.AddTeacher -> AddTeacherScreen(
                    onBack = { currentScreen = AdminScreen.Dashboard },
                    authViewModel = authViewModel
                )
                AdminScreen.Teacher -> TeacherScreen(
                    onBack = { currentScreen = AdminScreen.Dashboard },
                    authViewModel = authViewModel,
                    onNavigateToTeacherProfile = { teacher -> }
                )
                AdminScreen.Student -> StudentScreen(
                    onBack = { currentScreen = AdminScreen.Dashboard },
                    authViewModel = authViewModel,
                    onRequestsClick = { currentScreen = AdminScreen.Requests }
                )
                    AdminScreen.Chatbox -> ChatboxScreen(onBack = { currentScreen = AdminScreen.Dashboard })
                    AdminScreen.Notice -> NoticeScreen(
                        onBack = { currentScreen = AdminScreen.Dashboard },
                        noticeViewModel = noticeViewModel,
                        currentUserId = "admin",
                        currentUserName = "Admin",
                        currentUserType = "admin"
                    )
                    AdminScreen.Application -> ApplicationScreen(onBack = { currentScreen = AdminScreen.Dashboard })
                    AdminScreen.FinanceFunds -> FinanceFundsScreen(onBack = {
                        currentScreen = AdminScreen.Dashboard
                    })
                    AdminScreen.Routine -> RoutineScreen(onBack = { currentScreen = AdminScreen.Dashboard })
                AdminScreen.Requests -> RequestsScreen(onBack = { currentScreen = AdminScreen.Student }, authViewModel = authViewModel)
                    else -> {}
            }
        }
    }
}

@Composable
fun ChatboxScreen(onBack: () -> Unit) {
    AdminChatboxScreen(onBack = onBack)
}

// আধুনিক কার্ড ডিজাইন, Bangla title, icon, color
@Composable
fun AdminDashboardCard(title: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .padding(10.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Result", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE3F2FD), // Example: light blue
                            Color.White
                        )
                    )
                )
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Result screen (to be implemented)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormFillUpScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Form fill up", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF9C4), // Example: light yellow
                            Color.White
                        )
                    )
                )
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Form fill up screen (to be implemented)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(onBack: () -> Unit, authViewModel: com.example.icedepartment.viewmodel.AuthViewModel) {
    val students by authViewModel.allStudents.collectAsState()
    val error by authViewModel.errorState.collectAsState()
    val isLoading = students.isEmpty() && error.isNullOrBlank()
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<com.example.icedepartment.model.User?>(null) }
    var showEditDialog by remember { mutableStateOf<com.example.icedepartment.model.User?>(null) }
    LaunchedEffect(Unit) {
        authViewModel.fetchAllStudents()
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Student", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Student")
            }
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
                                                        }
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
                                                                    strokeWidth = 2f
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
            if (showAddDialog) {
                AddStudentDialog(
                    onDismiss = { showAddDialog = false },
                    onAdd = { roll, password, regNo, email, name, batch, phone ->
                        authViewModel.register(roll, password, regNo, email, name, batch, phone)
                        showAddDialog = false
                    },
                    error = error
                )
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
                    text = { Text("Do you want to delete this student?") },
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
}

private val batchOptions = listOf(
    "1st Year 1st Semester",
    "1st Year 2nd Semester",
    "2nd Year 1st Semester",
    "2nd Year 2nd Semester",
    "3rd Year 1st Semester",
    "3rd Year 2nd Semester",
    "4th Year 1st Semester",
    "4th Year 2nd Semester"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentDialog(
    onDismiss: () -> Unit,
    onAdd: (roll: String, password: String, regNo: String, email: String, name: String, batch: String, phone: String) -> Unit,
    error: String?
) {
    var roll by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf(batchOptions[0]) }
    var phone by remember { mutableStateOf("") }
    var batchExpanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Student", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll (6 digits)") }, singleLine = true)
                OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Registration No (7 digits)") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                // Batch Dropdown
                ExposedDropdownMenuBox(
                    expanded = batchExpanded,
                    onExpandedChange = { batchExpanded = !batchExpanded }
                ) {
                    OutlinedTextField(
                        value = batch,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Batch/Semester") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = batchExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = batchExpanded,
                        onDismissRequest = { batchExpanded = false }
                    ) {
                        batchOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    batch = option
                                    batchExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
                if (!error.isNullOrBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onAdd(roll, password, regNo, email, name, batch, phone)
            }) {
                Text("Add Student")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeacherScreen(
    onBack: () -> Unit,
    authViewModel: com.example.icedepartment.viewmodel.AuthViewModel
) {
    var showAddDialog by remember { mutableStateOf(true) }
    val error by authViewModel.errorState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Teacher", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.PersonAdd,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Add New Teacher",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Click the button below to add a new teacher",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Teacher")
                }
            }
        }
        
        if (showAddDialog) {
            AddTeacherDialog(
                onDismiss = { 
                    showAddDialog = false
                    onBack()
                },
                onAdd = { name, email, password, designation, phone, profileDetails ->
                    authViewModel.addTeacher(name, email, password, designation, phone, profileDetails)
                    showAddDialog = false
                    onBack()
                },
                error = error
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeacherDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, email: String, password: String, designation: String, phone: String, profileDetails: String) -> Unit,
    error: String?
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var designation by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var profileDetails by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Teacher", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = designation,
                    onValueChange = { designation = it },
                    label = { Text("Designation") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = profileDetails,
                    onValueChange = { profileDetails = it },
                    label = { Text("Profile Details") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
                if (!error.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && designation.isNotBlank()) {
                        onAdd(name, email, password, designation, phone, profileDetails)
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun DrawerItem(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

// Add a simple RequestsScreen composable for now
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsScreen(onBack: () -> Unit, authViewModel: com.example.icedepartment.viewmodel.AuthViewModel = remember { com.example.icedepartment.viewmodel.AuthViewModel() }) {
    val requests by authViewModel.allStudentRequests.collectAsState()
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        authViewModel.fetchAllStudentRequests()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Requests", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (requests.isEmpty()) {
                Text("No pending student requests.", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    items(requests) { student ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Name: ${student.name}", style = MaterialTheme.typography.titleMedium)
                                Text("Roll: ${student.uid}")
                                Text("Reg No: ${student.regNo}")
                                Text("Email: ${student.email}")
                                Text("Phone: ${student.phone}")
                                Text("Batch: ${student.batch}")
                                Spacer(modifier = Modifier.height(8.dp))
                                Row {
                                    Button(
                                        onClick = {
                                            loading = true
                                            error = null
                                            // You may want to prompt for password or store it in requests
                                            authViewModel.acceptStudentRequest(student, "password") { success ->
                                                loading = false
                                                if (!success) error = "Failed to accept request"
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Accept") }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            loading = true
                                            error = null
                                            authViewModel.declineStudentRequest(student) { success ->
                                                loading = false
                                                if (!success) error = "Failed to decline request"
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Decline") }
                                }
                                if (error != null) {
                                    Text(error!!, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


 