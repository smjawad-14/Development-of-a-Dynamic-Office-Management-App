package com.example.icedepartment.ui.Student

import android.content.Context
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.icedepartment.viewmodel.NoticeViewModel
import androidx.navigation.compose.composable
import androidx.navigation.NavController
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.Chat
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.icedepartment.ui.Student.ManageAccountScreen

import com.example.icedepartment.ui.Student.ResearchProjectScreen
import com.example.icedepartment.ui.Student.FeedbackComplaintsScreen
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.Icons
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.icedepartment.ui.components.ConnectivityStatus
import com.example.icedepartment.ui.components.ConnectivityStatusBar
import com.example.icedepartment.utils.ConnectivityManager
import com.example.icedepartment.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboard(
    onLogout: () -> Unit,
    noticeViewModel: NoticeViewModel,
    currentUserId: String = "",
    currentUserName: String = "Student",
    currentUserType: String = "student",
    onDrawerItemSelected: (Int) -> Unit, // index of drawer item
    showOnlineBar: Boolean, // MainActivity theke asbe
    setShowOnlineBar: (Boolean) -> Unit, // MainActivity theke asbe
    connectivityManager: com.example.icedepartment.utils.ConnectivityManager, // MainActivity theke asbe
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    // val context = LocalContext.current
    // val connectivityManager = remember { com.example.icedepartment.utils.ConnectivityManager(context) } // ei line ta bad
    LaunchedEffect(Unit) { connectivityManager.startMonitoring() }
    val isConnected by connectivityManager.isConnected.collectAsState()
    // Green bar sudhu ekbar dekhabe, navigation e bar bar na
    LaunchedEffect(isConnected) {
        if (isConnected == true && showOnlineBar) {
            delay(1500)
            setShowOnlineBar(false)
        }
    }
    val authViewModel: AuthViewModel = viewModel()
    val user by authViewModel.userState.collectAsState()
    val currentUserBatch = user?.batch ?: ""
    var showOurTeachersScreen by remember { mutableStateOf(false) }
    // Add back handler for Our Teachers page
    if (showOurTeachersScreen) {
        BackHandler(onBack = { showOurTeachersScreen = false })
    }
    ModalNavigationDrawer(
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // User info
                    Text(currentUserName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Roll: $currentUserId", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    // Drawer items
                    val closeDrawerAndSelect: (Int) -> Unit = { index ->
                        scope.launch {
                            drawerState.close()
                            if (index == 3) { // Our Teachers (now index 3 instead of 4)
                                showOurTeachersScreen = true
                            } else {
                            onDrawerItemSelected(index)
                                showOurTeachersScreen = false
                            }
                        }
                    }
                    listOf(
                        "Manage your account",
                        "My research or project",
                        "Feedback & Complaints",
                        "Our Teachers"
                    ).forEachIndexed { index, item ->
                        NavigationDrawerItem(
                            label = { Text(item) },
                            selected = false,
                            onClick = { closeDrawerAndSelect(index) },
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        },
        drawerState = drawerState,
        gesturesEnabled = true
    ) {
        if (showOurTeachersScreen) {
            OurTeachersScreen(onBack = { showOurTeachersScreen = false })
        } else {
        Scaffold(
            topBar = {
                Column {
                    if (isConnected == false) {
                        AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Red.copy(alpha = 0.5f))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.layout.Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WifiOff,
                                        contentDescription = "Offline",
                                        tint = Color.White,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = "আপনি অফলাইন আছেন",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                    if (isConnected == true && showOnlineBar) {
                        AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Green.copy(alpha = 0.5f))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.layout.Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Wifi,
                                        contentDescription = "Online",
                                        tint = Color.White,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                    Text(
                                        text = "ইন্টারনেট সংযোগ সক্রিয়",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                                    )
                                }
                            }
                        }
                    }
                    TopAppBar(
                        title = {
                            Text(
                                "ICE Department Notices",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Open navigation drawer")
                            }
                        }
                    )
                    TabRow(selectedTabIndex = selectedTab) {
                        val tabIcons = listOf(
                            Icons.Default.Home,
                            Icons.Default.Schedule,
                            Icons.Default.Assignment,
                            Icons.Default.Notifications
                        )
                        val tabTitles = listOf("Home", "Routine", "Exam Details", "Notification")
                        tabIcons.forEachIndexed { index, icon ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(icon, contentDescription = tabTitles[index]) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { 
                    // Navigate to chatbot screen
                    navController.navigate("chatbot")
                }) {
                    Icon(Icons.Default.Chat, contentDescription = "Chatbot")
                }
            },
            // Remove old bottomBar with NetworkStatusBarOnce
        ) { innerPadding ->
            when (selectedTab) {
                0 -> HomeScreen(
                    modifier = Modifier.padding(innerPadding),
                    noticeViewModel = noticeViewModel,
                    currentUserId = currentUserId,
                    currentUserName = currentUserName,
                    currentUserType = currentUserType
                )
                    1 -> RoutineScreen(modifier = Modifier.padding(innerPadding), currentUserBatch = currentUserBatch)
                2 -> ExamDetailsScreen(Modifier.padding(innerPadding))
                3 -> NotificationScreen(
                    noticeViewModel = noticeViewModel,
                    currentUserId = currentUserId,
                    currentUserName = currentUserName,
                    currentUserType = currentUserType,
                    modifier = Modifier.padding(innerPadding)
                )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrawerScreenWithBack(title: String, onBack: () -> Unit, showAppBar: Boolean = true, content: @Composable () -> Unit) {
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            if (showAppBar) {
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

@Preview
@Composable
fun NetworkStatusBarPreview() {
    // This preview function is no longer needed as NetworkStatusBarOnce is removed.
    // Keeping it for now as it might be used elsewhere or for context.
    // If it's truly unused, it can be removed.
}

 