package com.example.icedepartment.ui.Admin_items

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import coil.compose.AsyncImage
import com.example.icedepartment.viewmodel.NoticeViewModel
import com.example.icedepartment.viewmodel.UploadState
import com.example.icedepartment.model.Notice
import com.example.icedepartment.model.Comment
import com.example.icedepartment.ui.NoticeDetailDialog
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.icedepartment.utils.DynamicLinkHelper
import kotlinx.coroutines.launch
import com.example.icedepartment.ui.components.ShareLinkDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeScreen(
    onBack: () -> Unit,
    noticeViewModel: NoticeViewModel,
    currentUserId: String = "admin",
    currentUserName: String = "Admin",
    currentUserType: String = "admin"
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var fileUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var showAddNotice by remember { mutableStateOf(false) }
    var selectedNotice by remember { mutableStateOf<Notice?>(null) }
    var editingNotice by remember { mutableStateOf<Notice?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Pair<Boolean, String?>>(false to null) }
    
    val uploadState by noticeViewModel.uploadState.collectAsState()
    val notices by noticeViewModel.notices.collectAsState()
    val isLoading by noticeViewModel.isLoading.collectAsState()
    
    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        imageUri = uri
    }
    
    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        fileUri = uri
    }
    
    LaunchedEffect(Unit) {
        noticeViewModel.loadNotices()
    }
    
    LaunchedEffect(uploadState) {
        if (uploadState is UploadState.Success) {
            title = ""
            description = ""
            imageUri = null
            fileUri = null
            showAddNotice = false
            editingNotice = null
            noticeViewModel.resetUploadState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("নোটিশবোর্ড", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddNotice = !showAddNotice }) {
                        Icon(
                            if (showAddNotice) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = if (showAddNotice) "Close" else "Add Notice"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                scrollBehavior = null // No collapse
            )
        },
        floatingActionButton = {
            if (!showAddNotice) {
                FloatingActionButton(
                    onClick = { showAddNotice = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Notice")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFCE4EC), // Example: light pink
                            Color.White
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Spacer(Modifier.height(8.dp)) // Ensure content is not hidden
            // Add/Edit Notice Form
            if (showAddNotice || editingNotice != null) {
                AddNoticeForm(
                    title = if (editingNotice != null) editingNotice!!.title else title,
                    onTitleChange = { if (editingNotice != null) editingNotice = editingNotice!!.copy(title = it) else title = it },
                    description = if (editingNotice != null) editingNotice!!.description else description,
                    onDescriptionChange = { if (editingNotice != null) editingNotice = editingNotice!!.copy(description = it) else description = it },
                    imageUri = imageUri,
                    onImageSelect = { imageLauncher.launch("image/*") },
                    fileUri = fileUri,
                    onFileSelect = { fileLauncher.launch("*/*") },
                    onSubmit = {
                        if (editingNotice != null) {
                            noticeViewModel.editNotice(
                                editingNotice!!.id,
                                editingNotice!!.title,
                                editingNotice!!.description,
                                editingNotice!!.imageUrl,
                                editingNotice!!.fileUrl
                            )
                        } else {
                            noticeViewModel.uploadNotice(title, description, imageUri, fileUri)
                        }
                    },
                    uploadState = uploadState,
                    onClose = {
                        showAddNotice = false
                        editingNotice = null
                    }
                )
            }
            
            // Notices List
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                NoticesList(
                    notices = notices,
                    currentUserId = currentUserId,
                    onNoticeClick = { selectedNotice = it },
                    onEdit = { notice ->
                        editingNotice = notice
                        imageUri = null
                        fileUri = null
                        showAddNotice = false
                    },
                    onDelete = { id ->
                        showDeleteDialog = true to id
                    }
                )
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog.first && showDeleteDialog.second != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false to null },
            title = { Text("Delete Notice") },
            text = { Text("Are you sure you want to delete this notice?") },
            confirmButton = {
                Button(onClick = {
                    noticeViewModel.deleteNotice(showDeleteDialog.second!!)
                    showDeleteDialog = false to null
                }) { Text("Delete") }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false to null }) { Text("Cancel") }
            }
        )
    }

    // Notice Detail Dialog
    selectedNotice?.let { notice ->
        NoticeDetailDialog(
            notice = notice,
            onDismiss = { selectedNotice = null },
            onMarkAsSeen = {
                noticeViewModel.markNoticeAsSeen(notice.id, currentUserId)
            },
            onAddComment = { comment ->
                noticeViewModel.addComment(notice.id, comment)
            },
            currentUserId = currentUserId,
            currentUserName = currentUserName,
            currentUserType = currentUserType
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoticeForm(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    imageUri: android.net.Uri?,
    onImageSelect: () -> Unit,
    fileUri: android.net.Uri?,
    onFileSelect: () -> Unit,
    onSubmit: () -> Unit,
    uploadState: UploadState,
    onClose: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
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
                    "Add New Notice",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Notice Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text("Notice Description") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                maxLines = 5
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Image Upload Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        "Attachments",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onImageSelect,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Image")
                        }
                        
                        OutlinedButton(
                            onClick = onFileSelect,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.AttachFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add File")
                        }
                    }
                    
                    // Show selected files
                    if (imageUri != null || fileUri != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Selected Files:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        imageUri?.let { uri ->
                            Text(
                                "📷 Image: ${uri.lastPathSegment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        
                        fileUri?.let { uri ->
                            Text(
                                "📎 File: ${uri.lastPathSegment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Upload Status
            when (uploadState) {
                is UploadState.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color.Green
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Notice uploaded successfully!",
                                color = Color.Green,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                is UploadState.Error -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Error,
                                contentDescription = null,
                                tint = Color.Red
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Upload failed: ${uploadState.message}",
                                color = Color.Red,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                else -> { /* Idle or Loading state - no UI needed */ }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onSubmit,
                enabled = title.isNotBlank() && description.isNotBlank() && uploadState !is UploadState.Loading,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uploadState is UploadState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Uploading...")
                } else {
                    Icon(Icons.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Notice")
                }
            }
        }
    }
}

@Composable
fun NoticesList(
    notices: List<com.example.icedepartment.model.Notice>,
    currentUserId: String,
    onNoticeClick: (com.example.icedepartment.model.Notice) -> Unit,
    onEdit: ((com.example.icedepartment.model.Notice) -> Unit)? = null,
    onDelete: ((String) -> Unit)? = null
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(notices) { notice ->
            NoticeCard(
                notice = notice,
                currentUserId = currentUserId,
                onClick = { onNoticeClick(notice) },
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}

@Composable
fun NoticeCard(
    notice: com.example.icedepartment.model.Notice,
    currentUserId: String,
    onClick: () -> Unit,
    onEdit: ((com.example.icedepartment.model.Notice) -> Unit)? = null,
    onDelete: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val date = Date(notice.timestamp)
    val isSeen = notice.seenBy.contains(currentUserId)
    val scope = rememberCoroutineScope()
    var showShareDialog by remember { mutableStateOf(false) }
    var shareLink by remember { mutableStateOf("") }
    
    // Share function
    fun shareNotice() {
        scope.launch {
            val link = DynamicLinkHelper.createNoticeLink(notice.id, notice.title)
            shareLink = link
            showShareDialog = true
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSeen) Color(0xFFF8F9FA) else Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        notice.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isSeen) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.FiberManualRecord,
                            contentDescription = "New",
                            tint = Color.Red,
                            modifier = Modifier.size(8.dp)
                        )
                    }
                }
                Text(
                    dateFormat.format(date),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                // Admin edit/delete icons
                if (onEdit != null && onDelete != null) {
                    Row {
                        IconButton(onClick = { onEdit(notice) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Notice", tint = Color.Blue)
                        }
                        IconButton(onClick = { onDelete(notice.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Notice", tint = Color.Red)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                notice.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray,
                maxLines = 3
            )
            
            // Show image if available
            if (notice.imageUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                var imageLoading by remember { mutableStateOf(true) }
                Box(modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = notice.imageUrl,
                        contentDescription = "Notice Image",
                        modifier = Modifier
                            .fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onLoading = { imageLoading = true },
                        onSuccess = { imageLoading = false },
                        onError = { imageLoading = false }
                    )
                    if (imageLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
            
            // Show file link if available
            if (notice.fileUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AttachFile,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Attached File",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Bottom section with seen status, comments, and share
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Seen count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { /* Already handled by card click */ }
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = "Seen",
                        tint = Color(0xFF666666),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${notice.seenBy.size}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF666666),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // Comment icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onClick() }
                ) {
                    Icon(
                        Icons.Default.Comment,
                        contentDescription = "Comments",
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${notice.comments.size}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF1976D2),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                
                // Share icon
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { shareNotice() }
                ) {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Share",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
    if (showShareDialog) {
        ShareLinkDialog(link = shareLink, onDismiss = { showShareDialog = false })
    }
} 