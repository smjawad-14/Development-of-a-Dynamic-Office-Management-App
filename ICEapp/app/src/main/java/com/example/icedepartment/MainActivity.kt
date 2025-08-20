package com.example.icedepartment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.icedepartment.ui.theme.ICEDepartmentTheme
import com.example.icedepartment.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import android.content.Context
import androidx.activity.compose.BackHandler
import com.example.icedepartment.viewmodel.NoticeViewModel
import com.example.icedepartment.ui.AdminDashboard
import com.example.icedepartment.ui.Student.StudentDashboard
import com.example.icedepartment.ui.LoginScreen
import com.example.icedepartment.ui.RegisterScreen
import com.example.icedepartment.utils.CloudinaryConfig
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.icedepartment.ui.ChatbotScreen
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.example.icedepartment.ui.Student.DrawerScreenWithBack
import androidx.compose.runtime.saveable.rememberSaveable
import com.example.icedepartment.utils.ConnectivityManager
import com.example.icedepartment.ui.components.ConnectivityStatus
import com.example.icedepartment.ui.components.ConnectivityStatusBar
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import android.util.Log
import androidx.compose.foundation.layout.padding
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.ktx.dynamicLinks
import com.google.firebase.ktx.Firebase
import androidx.navigation.NavController
import com.example.icedepartment.ui.Student.ChangePasswordScreen
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.lazy.items

fun isValidId(id: String): Boolean {
    return id.matches(Regex("^\\d{6}$"))
}

fun isValidEmail(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

fun isValidPhone(phone: String): Boolean {
    return android.util.Patterns.PHONE.matcher(phone).matches() && phone.length >= 10
}

fun isValidPassword(password: String): Boolean {
    return password.length >= 6
}

class MainActivity : ComponentActivity() {
    private val viewModel: AuthViewModel by viewModels()
    private lateinit var noticeViewModel: NoticeViewModel
    private lateinit var connectivityManager: ConnectivityManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Cloudinary initialization
        CloudinaryConfig.init(this)
        noticeViewModel = NoticeViewModel(this)
        connectivityManager = ConnectivityManager(this)
        connectivityManager.startMonitoring()
        
        // Handle Firebase Dynamic Links
        // handleDynamicLinks() // This line is removed as per the edit hint
        setContent {
            var darkMode by rememberSaveable { mutableStateOf(false) }
            ICEDepartmentTheme(darkTheme = darkMode) {
                var showOnlineStatus by rememberSaveable { mutableStateOf(true) }
                val isConnected by connectivityManager.isConnected.collectAsState()
                // Green bar sudhu ekbar dekhabe
                LaunchedEffect(isConnected) {
                    if (isConnected == true && showOnlineStatus) {
                        kotlinx.coroutines.delay(1500)
                        showOnlineStatus = false
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val user by viewModel.userState.collectAsState()
                    val error by viewModel.errorState.collectAsState()
                    var registrationSuccess by remember { mutableStateOf(false) }
                    var checkedAuth by remember { mutableStateOf(false) }
                    val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                    var showExitDialog by remember { mutableStateOf(false) }

                    val currentUser = user
                    val firebaseAuthUser = FirebaseAuth.getInstance().currentUser

                    // BackHandler for exit confirmation
                    BackHandler {
                        showExitDialog = true
                    }

                    if (showExitDialog) {
                        AlertDialog(
                            onDismissRequest = { showExitDialog = false },
                            title = { Text("Exit App") },
                            text = { Text("Do you want to exit?") },
                            confirmButton = {
                                Button(onClick = { showExitDialog = false; finishAffinity() }) {
                                    Text("Yes")
                                }
                            },
                            dismissButton = {
                                Button(onClick = { showExitDialog = false }) {
                                    Text("No")
                                }
                            }
                        )
                    }

                    // On first launch, check if user is already signed in
                    LaunchedEffect(Unit) {
                        if (!checkedAuth) {
                            val isAdminLoggedIn = prefs.getBoolean("isAdminLoggedIn", false)
                            val firebaseUser = FirebaseAuth.getInstance().currentUser
                            if (isAdminLoggedIn) {
                                viewModel.setAdminLoggedIn()
                            } else if (firebaseUser != null) {
                                // Try to find student by email
                                viewModel.setStudentLoggedIn(firebaseUser.email ?: "")
                            }
                            checkedAuth = true
                        }
                    }

                    // If registration just succeeded, go to login page
                    if (registrationSuccess) {
                        viewModel.logout() // This sets userState to null
                        registrationSuccess = false
                        // Navigate to login screen after logout
                        navController.navigate("login") {
                            popUpTo(0)
                        }
                    }

                    // Set admin login flag if user is admin
                    LaunchedEffect(currentUser) {
                        if (currentUser?.userType == "admin") {
                            prefs.edit().putBoolean("isAdminLoggedIn", true).apply()
                        } else {
                            prefs.edit().putBoolean("isAdminLoggedIn", false).apply()
                        }
                    }

                    // Handle dynamic links with navigation
                    LaunchedEffect(navController) {
                        handleDynamicLinks(navController)
                    }

                    // Add this line to define researchProjectViewModel at the top-level of setContent
                    val researchProjectViewModel: com.example.icedepartment.viewmodel.ResearchProjectViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

                    if (!checkedAuth || (checkedAuth && currentUser == null && firebaseAuthUser != null)) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (currentUser?.userType == "admin" || currentUser?.userType == "student") {
                        val startDestination = if (currentUser?.userType == "admin") "admin_dashboard" else "student_dashboard"
                        NavHost(navController = navController, startDestination = startDestination) {
                            composable("admin_dashboard") {
                                AdminDashboard(
                                    onLogout = {
                                        viewModel.logout()
                                        prefs.edit().putBoolean("isAdminLoggedIn", false).apply()
                                        navController.navigate("login") { popUpTo(0) }
                                    },
                                    noticeViewModel = noticeViewModel,
                                    navController = navController,
                                    authViewModel = viewModel
                                )
                            }
                            composable("student_dashboard") { backStackEntry ->
                                val showDrawerScreen = rememberSaveable { mutableStateOf<Int?>(null) }
                                if (showDrawerScreen.value == null) {
                                    StudentDashboard(
                                        onLogout = {
                                            viewModel.logout()
                                            navController.navigate("login") { popUpTo(0) }
                                        },
                                        noticeViewModel = noticeViewModel,
                                        currentUserId = currentUser?.uid ?: "",
                                        currentUserName = currentUser?.name ?: "Student",
                                        currentUserType = currentUser?.userType ?: "student",
                                        onDrawerItemSelected = { index ->
                                            showDrawerScreen.value = index
                                        },
                                        showOnlineBar = showOnlineStatus,
                                        setShowOnlineBar = { showOnlineStatus = it },
                                        connectivityManager = connectivityManager,
                                        navController = navController
                                    )
                                } else {
                                    when (showDrawerScreen.value) {
                                        0 -> DrawerScreenWithBack(
                                            title = "Manage your account",
                                            onBack = { showDrawerScreen.value = null }
                                        ) { com.example.icedepartment.ui.Student.ManageAccountScreen(
                                            authViewModel = viewModel,
                                            navController = navController,
                                            darkMode = darkMode,
                                            onDarkMode = { darkMode = !darkMode },
                                            onLogout = {
                                                viewModel.logout()
                                                navController.navigate("login") { popUpTo(0) }
                                            }
                                        ) }
                                        1 -> {
                                            var showTabContentScreen by remember { mutableStateOf(false) }
                                            DrawerScreenWithBack(
                                                title = "My research or project",
                                                onBack = { showDrawerScreen.value = null },
                                                showAppBar = !showTabContentScreen
                                            ) {
                                                com.example.icedepartment.ui.Student.ResearchProjectScreen(
                                                    userId = currentUser?.uid ?: "",
                                                    viewModel = researchProjectViewModel,
                                                    navController = navController,
                                                    onTabContentScreenChange = { showTabContentScreen = it }
                                                )
                                            }
                                        }
                                        2 -> DrawerScreenWithBack(
                                            title = "Feedback & Complaints",
                                            onBack = { showDrawerScreen.value = null }
                                        ) {
                                            com.example.icedepartment.ui.Student.FeedbackComplaintsScreen(
                                                currentUserId = currentUser?.uid ?: "",
                                                currentUserName = currentUser?.name ?: "Student",
                                                currentUserType = currentUser?.userType ?: "student"
                                            )
                                        }
                                        3 -> {
                                            // Debug logging
                                            Log.d("MAIN_ACTIVITY_DEBUG", "Routine screen requested")
                                            Log.d("MAIN_ACTIVITY_DEBUG", "currentUser: $currentUser")
                                            Log.d("MAIN_ACTIVITY_DEBUG", "currentUser.batch: '${currentUser?.batch}'")
                                            
                                            if (currentUser != null && currentUser.batch.isNotBlank()) {
                                                DrawerScreenWithBack(
                                                    title = "My Routine",
                                                    onBack = { showDrawerScreen.value = null }
                                                ) { 
                                                    com.example.icedepartment.ui.Student.RoutineScreen(
                                                        currentUserBatch = currentUser.batch
                                                    ) 
                                                }
                                            } else {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(
                                                            Icons.Default.Schedule,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(64.dp),
                                                            tint = Color.Gray
                                                        )
                                                        Spacer(modifier = Modifier.height(16.dp))
                                                        Text(
                                                            "Batch information not available",
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = Color.Gray
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Text(
                                                            "Please update your batch information in Manage Account",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = Color.Gray,
                                                            textAlign = TextAlign.Center
                                                        )
                                                        Spacer(modifier = Modifier.height(16.dp))
                                                        Button(
                                                            onClick = { showDrawerScreen.value = 0 }
                                                        ) {
                                                            Text("Go to Manage Account")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            composable("chatbot") {
                                ChatbotScreen(
                                    navController = navController,
                                    currentUserId = currentUser?.uid ?: "",
                                    currentUserType = currentUser?.userType ?: "student",
                                    currentUserBatch = currentUser?.batch ?: ""
                                )
                            }
                            composable("login") {
                                // fallback route
                                LoginScreen(
                                    onLogin = { id, password ->
                                        viewModel.login(id, password)
                                    },
                                    onRegisterClick = { navController.navigate("register") },
                                    error = error
                                )
                            }
                            composable("register") {
                                RegisterScreen(
                                    onRegister = { roll, password, regNo, email, name, batch, phone ->
                                        viewModel.register(roll, password, regNo, email, name, batch, phone)
                                        registrationSuccess = true
                                    },
                                    onLoginClick = { navController.navigate("login") },
                                    error = error
                                )
                            }
                            composable("manage_account") {
                                com.example.icedepartment.ui.Student.ManageAccountScreen(authViewModel = viewModel)
                            }
                            composable("change_password") {
                                ChangePasswordScreen(navController = navController)
                            }
                            // Add notice detail route
                            composable("notice_detail/{noticeId}") { backStackEntry ->
                                val noticeId = backStackEntry.arguments?.getString("noticeId") ?: ""
                                // Show your NoticeDetailScreen here, pass noticeId
                                com.example.icedepartment.ui.NoticeDetailScreen(noticeId = noticeId, noticeViewModel = noticeViewModel, onBack = { navController.popBackStack() })
                            }
                            composable("my_research_list") {
                                MyResearchListScreen(
                                    userId = currentUser?.uid ?: "",
                                    viewModel = researchProjectViewModel,
                                    navController = navController
                                )
                            }
                            composable("other_research_list") {
                                OtherResearchListScreen(
                                    userId = currentUser?.uid ?: "",
                                    viewModel = researchProjectViewModel,
                                    navController = navController
                                )
                            }
                        }
                    } else {
                        // Not logged in
                        NavHost(navController = navController, startDestination = "login") {
                            composable("login") {
                                LoginScreen(
                                    onLogin = { id, password ->
                                        viewModel.login(id, password)
                                    },
                                    onRegisterClick = { navController.navigate("register") },
                                    error = error
                                )
                            }
                            composable("register") {
                                RegisterScreen(
                                    onRegister = { roll, password, regNo, email, name, batch, phone ->
                                        viewModel.register(roll, password, regNo, email, name, batch, phone)
                                        registrationSuccess = true
                                    },
                                    onLoginClick = { navController.navigate("login") },
                                    error = error
                                )
                            }
                        }
                    }
                    // Show green bar at top only once
                    if (isConnected == true && showOnlineStatus) {
                        ConnectivityStatusBar(connectivityManager = connectivityManager, modifier = Modifier.align(Alignment.TopCenter))
                    }
                    // Show red bar at bottom when offline
                    if (isConnected == false) {
                        ConnectivityStatus(connectivityManager = connectivityManager, modifier = Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
    }
    private fun handleDynamicLinks(navController: NavController) {
        FirebaseDynamicLinks.getInstance().getDynamicLink(intent)
            .addOnSuccessListener { pendingDynamicLinkData ->
                pendingDynamicLinkData?.link?.let { link ->
                    val noticeId = link.lastPathSegment
                    if (!noticeId.isNullOrBlank()) {
                        navController.navigate("notice_detail/$noticeId")
                    }
                }
            }
            .addOnFailureListener { exception ->
                Log.e("DynamicLink", "Failed to get dynamic link", exception)
            }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        connectivityManager.stopMonitoring()
    }
}

@Composable
fun AsyncImage(model: String, contentDescription: String, modifier: Modifier) {
    TODO("Not yet implemented")
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ICEDepartmentTheme {
        Greeting("Android")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResearchListScreen(userId: String, viewModel: com.example.icedepartment.viewmodel.ResearchProjectViewModel, navController: androidx.navigation.NavController) {
    val myProjects = viewModel.projects.collectAsState().value.filter { it.userId == userId }
    Scaffold(topBar = {
        TopAppBar(title = { Text("My Research/Project") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        })
    }) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(myProjects) { project ->
                Text(project.title, fontWeight = FontWeight.Bold)
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtherResearchListScreen(userId: String, viewModel: com.example.icedepartment.viewmodel.ResearchProjectViewModel, navController: androidx.navigation.NavController) {
    val otherProjects = viewModel.projects.collectAsState().value.filter { it.userId != userId }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Other Research/Project") }, navigationIcon = {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        })
    }) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(otherProjects) { project ->
                Text(project.title, fontWeight = FontWeight.Bold)
            }
        }
    }
}