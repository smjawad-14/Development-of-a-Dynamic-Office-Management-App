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
import java.text.SimpleDateFormat
import java.util.*
import com.example.icedepartment.model.Notice
import com.example.icedepartment.viewmodel.NoticeViewModel
import com.example.icedepartment.ui.NoticeDetailDialog
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.icedepartment.utils.DynamicLinkHelper
import kotlinx.coroutines.launch
import com.example.icedepartment.ui.components.ShareLinkDialog

@Composable
fun NotificationScreen(
    noticeViewModel: NoticeViewModel,
    currentUserId: String = "",
    currentUserName: String = "Student",
    currentUserType: String = "student",
    modifier: Modifier = Modifier
) {
    val notices by noticeViewModel.notices.collectAsState()
    val isLoading by noticeViewModel.isLoading.collectAsState()
    var selectedNotice by remember { mutableStateOf<Notice?>(null) }
    var selectedFilter by remember { mutableStateOf(NotificationFilter.ALL) }
    val dateFormat = remember { java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()) }

    LaunchedEffect(Unit) { noticeViewModel.loadNotices() }

    val filteredNotices = when (selectedFilter) {
        NotificationFilter.ALL -> notices
        NotificationFilter.UNREAD -> notices.filter { !it.seenBy.contains(currentUserId) }
        NotificationFilter.READ -> notices.filter { it.seenBy.contains(currentUserId) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Filter chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(NotificationFilter.values()) { filter ->
                NotificationFilterChip(
                    filter = filter,
                    isSelected = selectedFilter == filter,
                    onClick = { selectedFilter = filter }
                )
            }
        }
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (filteredNotices.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.NotificationsOff,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No notifications available",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Gray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredNotices) { notice ->
                    NoticeCardInNotification(
                        notice = notice,
                        currentUserId = currentUserId,
                        onClick = { selectedNotice = notice }
                    )
                }
            }
        }
    }

    // Notice details dialog
    selectedNotice?.let { notice ->
        NoticeDetailDialog(
            notice = notice,
            onDismiss = { selectedNotice = null },
            onMarkAsSeen = { noticeViewModel.markNoticeAsSeen(notice.id, currentUserId) },
            onAddComment = { comment -> noticeViewModel.addComment(notice.id, comment) },
            currentUserId = currentUserId,
            currentUserName = currentUserName,
            currentUserType = currentUserType
        )
    }
}

@Composable
fun NotificationFilterChip(
    filter: NotificationFilter,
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
            text = filter.displayName,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary 
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun NotificationCard(
    notificationItem: NotificationItem
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val date = Date(notificationItem.timestamp)
    
    val typeIcon = when (notificationItem.type) {
        NotificationType.EXAM -> Icons.Default.Assignment
        NotificationType.ASSIGNMENT -> Icons.Default.Description
        NotificationType.CLASS -> Icons.Default.School
        NotificationType.RESULT -> Icons.Default.Grade
        NotificationType.LIBRARY -> Icons.Default.LibraryBooks
        NotificationType.EVENT -> Icons.Default.Event
    }
    
    val typeColor = when (notificationItem.type) {
        NotificationType.EXAM -> Color(0xFFFF5722) // Deep Orange
        NotificationType.ASSIGNMENT -> Color(0xFF2196F3) // Blue
        NotificationType.CLASS -> Color(0xFF4CAF50) // Green
        NotificationType.RESULT -> Color(0xFF9C27B0) // Purple
        NotificationType.LIBRARY -> Color(0xFFFF9800) // Orange
        NotificationType.EVENT -> Color(0xFF607D8B) // Blue Grey
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notificationItem.isRead) Color(0xFFF8F9FA) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Icon
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = typeColor),
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        typeIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notificationItem.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (notificationItem.isRead) Color.Gray else Color.Black
                    )
                    if (!notificationItem.isRead) {
                        Icon(
                            Icons.Default.FiberManualRecord,
                            contentDescription = "New",
                            tint = Color.Red,
                            modifier = Modifier.size(8.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = notificationItem.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray,
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = dateFormat.format(date),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

data class NotificationItem(
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: Long,
    val isRead: Boolean
)

enum class NotificationType {
    EXAM,
    ASSIGNMENT,
    CLASS,
    RESULT,
    LIBRARY,
    EVENT
}

enum class NotificationFilter(val displayName: String) {
    ALL("All"),
    UNREAD("Unread"),
    READ("Read")
}

@Composable
fun NoticeCardInNotification(
    notice: Notice,
    currentUserId: String,
    onClick: () -> Unit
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
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notice.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (!notice.seenBy.contains(currentUserId)) {
                    Icon(
                        Icons.Default.FiberManualRecord,
                        contentDescription = "New",
                        tint = Color.Red,
                        modifier = Modifier.size(8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = dateFormat.format(date),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            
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
    if (showShareDialog) {
        ShareLinkDialog(link = shareLink, onDismiss = { showShareDialog = false })
    }
} 