package com.example.icedepartment.ui.Student

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.icedepartment.viewmodel.StudentAdminChatViewModel
import com.example.icedepartment.repository.StudentAdminChatMessage
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackComplaintsScreen(
    currentUserId: String,
    currentUserName: String,
    currentUserType: String,
    adminUid: String = "admin" // default admin UID
) {
    val chatViewModel: StudentAdminChatViewModel = viewModel()
    val messages by chatViewModel.messages.collectAsState()
    var input by remember { mutableStateOf("") }
    val sdf = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Start listening for messages for this student
    LaunchedEffect(currentUserId) {
        chatViewModel.startListening(currentUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feedback & Complaints", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = Color(0xFFF6F8FB),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF6F8FB))
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                reverseLayout = true
            ) {
                items(messages.size) { idx ->
                    val msg = messages[messages.size - 1 - idx]
                    val isUser = msg.senderId == currentUserId && msg.senderType == "student"
                    val bubbleColor = if (isUser) Color(0xFFDCF8C6) else Color.White
                    val textColor = if (isUser) Color.Black else Color.Black
                    val alignment = if (isUser) Arrangement.End else Arrangement.Start
                    val shape = if (isUser) RoundedCornerShape(16.dp, 0.dp, 16.dp, 16.dp)
                                 else RoundedCornerShape(0.dp, 16.dp, 16.dp, 16.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = alignment
                    ) {
                        Column(
                            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Surface(
                                color = bubbleColor,
                                shape = shape,
                                tonalElevation = 2.dp,
                                shadowElevation = 2.dp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    color = textColor,
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(12.dp),
                                    maxLines = 10
                                )
                            }
                            Text(
                                text = sdf.format(Date(msg.timestamp)),
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    TextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp),
                        placeholder = { Text("Type your message...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.White,
                            focusedContainerColor = Color.White,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent
                        )
                    )
                    IconButton(
                        onClick = {
                            Log.d("CHAT_DEBUG", "Sending message: $input, studentUid: $currentUserId")
                            coroutineScope.launch {
                                try {
                                    chatViewModel.sendMessage(
                                        studentUid = currentUserId,
                                        text = input,
                                        senderId = currentUserId,
                                        senderType = "student"
                                    )
                                    input = ""
                                } catch (e: Exception) {
                                    snackbarHostState.showSnackbar("Failed to send message: ${e.message}")
                                }
                            }
                        },
                        enabled = input.isNotBlank()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF388E3C))
                    }
                }
            }
        }
    }
} 