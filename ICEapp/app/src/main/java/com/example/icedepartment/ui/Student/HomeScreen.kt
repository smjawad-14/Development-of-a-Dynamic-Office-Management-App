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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import coil.compose.AsyncImage
import com.example.icedepartment.model.Notice
import com.example.icedepartment.viewmodel.NoticeViewModel
import com.example.icedepartment.ui.NoticeDetailDialog
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.icedepartment.utils.DynamicLinkHelper
import kotlinx.coroutines.launch
import com.example.icedepartment.ui.components.ShareLinkDialog

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    noticeViewModel: NoticeViewModel,
    currentUserId: String = "",
    currentUserName: String = "Student",
    currentUserType: String = "student"
) {
    val notices by noticeViewModel.notices.collectAsState()
    val isLoading by noticeViewModel.isLoading.collectAsState()
    var selectedNotice by remember { mutableStateOf<Notice?>(null) }
    
    LaunchedEffect(Unit) { noticeViewModel.loadNotices() }

    // Vibrant green gradient background
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFC9F1FF), // Deep green
                        Color(0xFFB3D8FF), // Medium green
                        Color(0xFFADEFFF)  // Light green
                    )
                )
            )
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (notices.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.NotificationsOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No notices available",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notices) { notice ->
                    NoticeCard(
                        notice = notice,
                        currentUserId = currentUserId,
                        onClick = { selectedNotice = notice }
                    )
                }
            }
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
}

@Composable
fun NoticeCard(
    notice: Notice,
    currentUserId: String,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val date = Date(notice.timestamp)
    val isSeen = notice.seenBy.contains(currentUserId)
    val cardColor = if (isSeen) Color(0xFFF1F8E9) else Color(0xFFFFF8E1)
    val titleColor = if (isSeen) Color(0xFF1976D2) else Color(0xFFD32F2F)
    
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
    if (showShareDialog) {
        ShareLinkDialog(link = shareLink, onDismiss = { showShareDialog = false })
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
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
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor
                        ),
                        maxLines = 2
                    )
                    if (!isSeen) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Default.FiberManualRecord,
                            contentDescription = "New",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
                Text(
                    dateFormat.format(date),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF616161),
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                notice.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF263238),
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 3
            )
            // Show image if available
            if (notice.imageUrl.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                var imageLoading by remember { mutableStateOf(true) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = notice.imageUrl,
                        contentDescription = "Notice Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onLoading = { imageLoading = true },
                        onSuccess = { imageLoading = false },
                        onError = { imageLoading = false }
                    )
                    if (imageLoading) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF1976D2))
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
                        tint = Color(0xFF1976D2)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Attached File",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF1976D2),
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            
            // New row for seen count, comment, and share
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
} 