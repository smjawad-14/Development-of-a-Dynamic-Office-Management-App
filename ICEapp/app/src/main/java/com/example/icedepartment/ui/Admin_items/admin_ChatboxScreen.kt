package com.example.icedepartment.ui.Admin_items

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.icedepartment.viewmodel.StudentAdminChatViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminChatboxScreen(onBack: () -> Unit) {
    val chatViewModel: StudentAdminChatViewModel = viewModel()
    val chatThreads by chatViewModel.chatThreads.collectAsState()
    var selectedStudentUid by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        Log.d("ADMIN_CHAT_DEBUG", "Admin Chatbox Screen initialized")
        // ViewModel automatically starts listening in init block
    }

    // Debug: Log when chatThreads changes
    LaunchedEffect(chatThreads) {
        Log.d("ADMIN_CHAT_DEBUG", "UI: chatThreads changed to ${chatThreads.size} items")
        chatThreads.forEach { thread ->
            Log.d("ADMIN_CHAT_DEBUG", "UI: Thread - ${thread.studentUid}, lastMessage: '${thread.lastMessage}', timestamp: ${thread.lastTimestamp}")
        }
    }

    // Show chat list or individual chat
    if (selectedStudentUid != null) {
        // Individual chat screen
        IndividualChatScreen(
            studentUid = selectedStudentUid!!,
            onBack = { selectedStudentUid = null },
            chatViewModel = chatViewModel
        )
    } else {
        // Chat list screen
        ChatListScreen(
            chatThreads = chatThreads,
            onChatSelected = { studentUid -> selectedStudentUid = studentUid },
            onBack = onBack,
            onRefresh = { chatViewModel.loadAllChatThreadsForAdmin() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    chatThreads: List<com.example.icedepartment.repository.ChatThreadPreview>,
    onChatSelected: (String) -> Unit,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Chatbox", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        containerColor = Color(0xFFF0F2F5)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF0F2F5))
        ) {
            // Header
            Text(
                text = "Chats",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(16.dp),
                color = Color(0xFF1C1C1E)
            )
            
            // Chat list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(chatThreads) { thread ->
                    ChatThreadItem(
                        thread = thread,
                        sdf = sdf,
                        onClick = { onChatSelected(thread.studentUid) }
                    )
                }
            }
        }
    }
}

@Composable
fun ChatThreadItem(
    thread: com.example.icedepartment.repository.ChatThreadPreview,
    sdf: SimpleDateFormat,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // WhatsApp style avatar
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0xFF25D366), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    thread.studentUid.take(2).uppercase(), 
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    thread.studentUid, 
                    fontWeight = FontWeight.SemiBold, 
                    fontSize = 18.sp,
                    color = Color(0xFF1C1C1E)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    thread.lastMessage, 
                    maxLines = 2, 
                    fontSize = 15.sp, 
                    color = Color(0xFF8E8E93)
                )
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (thread.lastTimestamp > 0) sdf.format(Date(thread.lastTimestamp)) else "",
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E93)
                )
                Spacer(Modifier.height(8.dp))
                if (thread.unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF25D366), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            thread.unreadCount.toString(), 
                            color = Color.White, 
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndividualChatScreen(
    studentUid: String,
    onBack: () -> Unit,
    chatViewModel: StudentAdminChatViewModel
) {
    val messages by chatViewModel.messages.collectAsState()
    var input by remember { mutableStateOf("") }
    val sdf = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    LaunchedEffect(studentUid) {
        chatViewModel.startListening(studentUid)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // WhatsApp style header avatar
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF25D366), RoundedCornerShape(20.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                studentUid.take(2).uppercase(), 
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            studentUid, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 18.sp,
                            color = Color(0xFF1C1C1E)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Color(0xFFF0F2F5)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF0F2F5))
        ) {
            // Messages
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                reverseLayout = true
            ) {
                items(messages.size) { idx ->
                    val msg = messages[messages.size - 1 - idx]
                    val isAdmin = msg.senderType == "admin"
                    val bubbleColor = if (isAdmin) Color(0xFFDCF8C6) else Color.White
                    val textColor = Color(0xFF1C1C1E)
                    val alignment = if (isAdmin) Arrangement.End else Arrangement.Start
                    val shape = if (isAdmin) RoundedCornerShape(18.dp, 4.dp, 18.dp, 18.dp)
                                 else RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = alignment
                    ) {
                        Column(
                            horizontalAlignment = if (isAdmin) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Surface(
                                color = bubbleColor,
                                shape = shape,
                                tonalElevation = 1.dp,
                                shadowElevation = 1.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    color = textColor,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    maxLines = 10
                                )
                            }
                            Text(
                                text = sdf.format(Date(msg.timestamp)),
                                fontSize = 12.sp,
                                color = Color(0xFF8E8E93),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            
            // Input
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    TextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp),
                        placeholder = { Text("Type your message...", color = Color(0xFF8E8E93)) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedTextColor = Color(0xFF1C1C1E),
                            focusedTextColor = Color(0xFF1C1C1E)
                        )
                    )
                    IconButton(
                        onClick = {
                            if (!input.isNullOrBlank()) {
                                chatViewModel.sendMessage(
                                    studentUid = studentUid,
                                    text = input,
                                    senderId = "admin",
                                    senderType = "admin"
                                )
                                input = ""
                            }
                        },
                        enabled = input.isNotBlank()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (input.isNotBlank()) Color(0xFF25D366) else Color(0xFFE5E5EA),
                                    RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Send, 
                                contentDescription = "Send", 
                                tint = if (input.isNotBlank()) Color.White else Color(0xFF8E8E93)
                            )
                        }
                    }
                }
            }
        }
    }
} 