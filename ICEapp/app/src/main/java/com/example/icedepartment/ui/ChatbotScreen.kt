package com.example.icedepartment.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.icedepartment.viewmodel.ChatbotViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    navController: NavController,
    currentUserId: String,
    currentUserType: String,
    currentUserBatch: String,
    chatbotViewModel: ChatbotViewModel = viewModel()
) {
    val messages by chatbotViewModel.messages.collectAsState()
    var input by remember { mutableStateOf("") }
    val sdf = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ICE Chatbot", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Color(0xFFF6F8FB)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF6F8FB))
        ) {
            // Batch info UI
            Text(
                text = "Current Batch: $currentUserBatch",
                color = Color.DarkGray,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
            )
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                reverseLayout = true
            ) {
                items(messages.size) { idx ->
                    val msg = messages[messages.size - 1 - idx]
                    val isUser = msg.isUser
                    val bubbleColor = if (isUser) Color(0xFF1976D2) else Color.White
                    val textColor = if (isUser) Color.White else Color.Black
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
                                    maxLines = 10,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = sdf.format(Date()),
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                textAlign = if (isUser) TextAlign.End else TextAlign.Start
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
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(fontSize = 16.sp)
                    )
                    IconButton(
                        onClick = {
                            Log.d("ChatbotBatchDebug", "Sending message with batch: $currentUserBatch")
                            chatbotViewModel.sendMessage(input, currentUserId, currentUserType, currentUserBatch)
                            input = ""
                        },
                        enabled = input.isNotBlank()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF1976D2))
                    }
                }
            }
        }
    }
} 