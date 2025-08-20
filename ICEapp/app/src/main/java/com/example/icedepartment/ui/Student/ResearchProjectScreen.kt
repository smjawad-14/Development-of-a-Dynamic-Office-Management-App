package com.example.icedepartment.ui.Student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.icedepartment.viewmodel.ResearchProjectViewModel
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.navigation.NavController
import com.example.icedepartment.model.User
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.example.icedepartment.model.ResearchProject
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.Date

fun formatTimestamp(timestamp: Long?): String {
    if (timestamp == null || timestamp == 0L) return ""
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchProjectScreen(
    userId: String,
    viewModel: ResearchProjectViewModel,
    navController: NavController,
    onTabContentScreenChange: (Boolean) -> Unit = {}
) {
    val typeOptions = listOf("Journal Article", "Conference Paper", "Project")
    val categoryOptions = when (viewModel.type.collectAsState().value) {
        "Journal Article" -> listOf("Q1", "Q2", "Q3", "Q4", "Others")
        "Conference Paper" -> listOf("Proceedings")
        "Project" -> listOf("Software", "Hardware")
        else -> emptyList()
    }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val type by viewModel.type.collectAsState()
    val category by viewModel.category.collectAsState()
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val link by viewModel.link.collectAsState()
    val linkType by viewModel.linkType.collectAsState()
    val uploading by viewModel.uploading.collectAsState()
    val uploadError by viewModel.uploadError.collectAsState()
    val projects by viewModel.projects.collectAsState()
    val allProjects = viewModel.allProjects.collectAsState().value
    val myProjects = viewModel.projects.collectAsState().value.filter { it.userId == userId }
    // Show all projects (including own) in 'Other research or project' tab
    val otherProjects = viewModel.allProjects.collectAsState().value.sortedBy { it.timestamp }
    val fetchError by viewModel.fetchError.collectAsState()

    // Debug logging
    LaunchedEffect(myProjects, otherProjects, userId) {
        Log.d("RESEARCH_DEBUG", "userId: $userId, myProjects.size: ${myProjects.size}, otherProjects.size: ${otherProjects.size}")
        Log.d("RESEARCH_DEBUG", "myProjects userIds: ${myProjects.map { it.userId }}")
        Log.d("RESEARCH_DEBUG", "otherProjects userIds: ${otherProjects.map { it.userId }}")
    }
    // EXTRA DEBUG: Log any project with missing userId after fetching allProjects
    LaunchedEffect(allProjects) {
        allProjects.forEach {
            if (it.userId.isBlank()) {
                Log.e("RESEARCH_DEBUG", "Project with missing userId: $it")
            }
        }
    }

    // Dialog state
    var showDialog by remember { mutableStateOf(false) }
    // Tab state
    var selectedTab by remember { mutableStateOf(0) } // 0: My, 1: Other
    // User dialog state
    var showUserDialog by remember { mutableStateOf(false) }
    var selectedUserId by remember { mutableStateOf("") }
    var selectedUserName by remember { mutableStateOf("") }
    var userMap by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    // Loading state for both tabs
    var loading by remember { mutableStateOf(false) }

    // New state: which screen to show (default tab selector or full tab content)
    var showTabContentScreen by remember { mutableStateOf(false) }
    var tabToShow by remember { mutableStateOf(0) } // 0: My, 1: Other

    // Notify parent when showTabContentScreen changes
    LaunchedEffect(showTabContentScreen) {
        onTabContentScreenChange(showTabContentScreen)
    }

    // Fetch all projects and user info when switching to Other tab
    LaunchedEffect(tabToShow, showTabContentScreen) {
        if (showTabContentScreen && tabToShow == 1) {
            loading = true
            viewModel.fetchAllProjects()
        } else if (showTabContentScreen && tabToShow == 0) {
            loading = true
            viewModel.fetchProjects(userId)
        }
    }
    // Fetch user info for all unique userIds in allProjects, but only after allProjects is loaded
    LaunchedEffect(allProjects, tabToShow, showTabContentScreen) {
        if (showTabContentScreen && tabToShow == 1 && allProjects.isNotEmpty()) {
            val db = FirebaseFirestore.getInstance()
            val userIds = allProjects.map { it.userId }.distinct()
            val userMapTemp = mutableMapOf<String, String>()
            userIds.forEach { uid ->
                db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                    val user = doc.toObject(User::class.java)
                    if (user != null) {
                        userMapTemp[uid] = user.name
                        userMap = userMapTemp.toMap()
                    }
                }
            }
        }
        loading = false
    }

    // Summary
    val total = projects.size
    val journalCount = projects.count { it.type == "Journal Article" }
    val confCount = projects.count { it.type == "Conference Paper" }
    val projectCount = projects.count { it.type == "Project" }

    LaunchedEffect(userId) { viewModel.fetchProjects(userId) }

    var showDetailDialog by remember { mutableStateOf(false) }
    var selectedProject by remember { mutableStateOf<ResearchProject?>(null) }

    if (!showTabContentScreen) {
        // Default screen: only two big tabs and FAB
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            tabToShow = 0
                            showTabContentScreen = true
                        },
                        modifier = Modifier.weight(1f).padding(8.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("My research or project", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            tabToShow = 1
                            showTabContentScreen = true
                        },
                        modifier = Modifier.weight(1f).padding(8.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Other research or project", fontWeight = FontWeight.Bold)
                    }
                }
            }
            FloatingActionButton(
                onClick = { showDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
            ) {
                Icon(Icons.Default.Upload, contentDescription = "Add Research/Project")
            }
            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    confirmButton = {}, // We'll use our own button inside
                    dismissButton = {},
                    title = { Text("Add Research/Project") },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            // Type Dropdown
                            var typeExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = typeExpanded,
                                onExpandedChange = { typeExpanded = !typeExpanded }
                            ) {
                                OutlinedTextField(
                                    value = type,
                                    onValueChange = {}, // readOnly, only dropdown
                                    readOnly = true,
                                    label = { Text("Type") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                        .clickable { typeExpanded = true }
                                )
                                ExposedDropdownMenu(
                                    expanded = typeExpanded,
                                    onDismissRequest = { typeExpanded = false }
                                ) {
                                    typeOptions.forEach {
                                        DropdownMenuItem(
                                            text = { Text(it) },
                                            onClick = {
                                                viewModel.type.value = it
                                                viewModel.category.value = ""
                                                typeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            // Category Dropdown
                            if (type == "Journal Article" || type == "Project") {
                                var catExpanded by remember { mutableStateOf(false) }
                                ExposedDropdownMenuBox(
                                    expanded = catExpanded,
                                    onExpandedChange = { catExpanded = !catExpanded }
                                ) {
                                    OutlinedTextField(
                                        value = category,
                                        onValueChange = {}, // readOnly, only dropdown
                                        readOnly = true,
                                        label = { Text("Category") },
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                            .clickable { catExpanded = true }
                                    )
                                    ExposedDropdownMenu(
                                        expanded = catExpanded,
                                        onDismissRequest = { catExpanded = false }
                                    ) {
                                        categoryOptions.forEach {
                                            DropdownMenuItem(
                                                text = { Text(it) },
                                                onClick = {
                                                    viewModel.category.value = it
                                                    catExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            OutlinedTextField(
                                value = title,
                                onValueChange = { viewModel.title.value = it },
                                label = { Text("Title") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = description,
                                onValueChange = { viewModel.description.value = it },
                                label = { Text("Description") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = link,
                                onValueChange = { viewModel.link.value = it },
                                label = { Text("Link (optional)") },
                                modifier = Modifier.fillMaxWidth(),
                                trailingIcon = {
                                    if (link.isNotBlank()) {
                                        IconButton(onClick = {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Link", link))
                                            Toast.makeText(context, "Link copied!", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link")
                                        }
                                    }
                                }
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = linkType,
                                onValueChange = { viewModel.linkType.value = it },
                                label = { Text("Link Type (e.g. DOI, arXiv, GitHub)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            if (uploading) {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                            if (uploadError != null) {
                                Text(uploadError ?: "", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(
                                onClick = {
                                    viewModel.uploadProject(userId)
                                    if (!uploading && title.isNotBlank() && description.isNotBlank() && type.isNotBlank() && (type == "Conference Paper" || category.isNotBlank())) {
                                        showDialog = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !uploading && title.isNotBlank() && description.isNotBlank() && type.isNotBlank() && (type == "Conference Paper" || category.isNotBlank()),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Upload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Upload")
                            }
                        }
                    }
                )
            }
        }
    } else {
        // Full tab content screen (NO top AppBar)
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Top bar with back and tabs (only this, no AppBar)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showTabContentScreen = false }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Spacer(Modifier.width(8.dp))
                    TabRow(
                        selectedTabIndex = tabToShow,
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Tab(
                            selected = tabToShow == 0,
                            onClick = { tabToShow = 0 },
                            text = { Text("My research or project", fontWeight = if (tabToShow == 0) FontWeight.Bold else FontWeight.Normal) }
                        )
                        Tab(
                            selected = tabToShow == 1,
                            onClick = { tabToShow = 1 },
                            text = { Text("Other research or project", fontWeight = if (tabToShow == 1) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }
                // List content for selected tab
                Box(modifier = Modifier.fillMaxSize()) {
                    val showList = if (tabToShow == 0) myProjects else otherProjects
                    if (loading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (fetchError != null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Error: ${fetchError}", color = Color.Red)
                        }
                    } else if (showList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No research/project found.")
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(showList) { project ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedProject = project
                                            showDetailDialog = true
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    elevation = CardDefaults.cardElevation(4.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                project.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.weight(1f))
                                            Text(
                                                project.type,
                                                color = Color(0xFF1976D2),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                project.category,
                                                color = Color(0xFF388E3C),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                            Spacer(Modifier.weight(1f))
                                            val userInfo = userMap[project.userId]
                                            if (userInfo != null) {
                                                Text(
                                                    "${userInfo} (${project.userId})",
                                                    color = Color(0xFF8E24AA),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            project.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "Uploaded: ${formatTimestamp(project.timestamp)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                    // Full screen dialog for details
                    if (showDetailDialog && selectedProject != null) {
                        Dialog(
                            onDismissRequest = { showDetailDialog = false },
                            properties = DialogProperties(usePlatformDefaultWidth = false)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White),
                                shape = RoundedCornerShape(0.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(24.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                selectedProject?.title ?: "",
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.weight(1f))
                                            IconButton(onClick = { showDetailDialog = false }) {
                                                Icon(Icons.Default.Close, contentDescription = "Close")
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            selectedProject?.type ?: "",
                                            color = Color(0xFF1976D2),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            selectedProject?.category ?: "",
                                            color = Color(0xFF388E3C),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        val userInfo = userMap[selectedProject?.userId ?: ""]
                                        if (userInfo != null) {
                                            Text(
                                                "Uploaded by: $userInfo (${selectedProject?.userId ?: ""})",
                                                color = Color(0xFF8E24AA),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            selectedProject?.description ?: "",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        if (!selectedProject?.link.isNullOrBlank()) {
                                            ClickableText(
                                                text = AnnotatedString(selectedProject?.link ?: ""),
                                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1976D2)),
                                                onClick = { /* TODO: open link */ }
                                            )
                                            Spacer(Modifier.height(8.dp))
                                        }
                                        Text(
                                            "Uploaded: ${formatTimestamp(selectedProject?.timestamp)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.Gray
                                        )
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