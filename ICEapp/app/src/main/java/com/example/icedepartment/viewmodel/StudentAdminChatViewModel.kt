package com.example.icedepartment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.icedepartment.repository.StudentAdminChatMessage
import com.example.icedepartment.repository.StudentAdminChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.google.firebase.firestore.ListenerRegistration
import com.example.icedepartment.repository.ChatThreadPreview
import kotlinx.coroutines.Dispatchers
import android.util.Log

class StudentAdminChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<StudentAdminChatMessage>>(emptyList())
    val messages: StateFlow<List<StudentAdminChatMessage>> = _messages

    private val _chatThreads = MutableStateFlow<List<ChatThreadPreview>>(emptyList())
    val chatThreads: StateFlow<List<ChatThreadPreview>> = _chatThreads

    private var listenerRegistration: ListenerRegistration? = null
    private var threadsListenerRegistration: ListenerRegistration? = null

    init {
        Log.d("ADMIN_CHAT_DEBUG", "StudentAdminChatViewModel initialized")
        // Update existing messages with readStatus field for backward compatibility
        updateExistingMessagesWithReadStatus()
        startListeningForChatThreads()
    }

    private fun updateExistingMessagesWithReadStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                StudentAdminChatRepository.updateExistingMessagesWithReadStatus()
                Log.d("ADMIN_CHAT_DEBUG", "Updated existing messages with readStatus")
            } catch (e: Exception) {
                Log.e("ADMIN_CHAT_DEBUG", "Error updating existing messages: ${e.message}")
            }
        }
    }

    fun startListening(studentUid: String) {
        listenerRegistration?.remove()
        listenerRegistration = StudentAdminChatRepository.listenForMessages(studentUid) { msgs ->
            _messages.value = msgs
        }
        // Mark messages as read when admin opens the chat
        markMessagesAsRead(studentUid)
    }

    fun markMessagesAsRead(studentUid: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                StudentAdminChatRepository.markMessagesAsRead(studentUid)
                Log.d("ADMIN_CHAT_DEBUG", "Messages marked as read for $studentUid")
                // Reload chat threads to update unread counts
                loadAllChatThreadsForAdmin()
            } catch (e: Exception) {
                Log.e("ADMIN_CHAT_DEBUG", "Error marking messages as read: ${e.message}")
            }
        }
    }

    fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
        threadsListenerRegistration?.remove()
        threadsListenerRegistration = null
    }

    fun sendMessage(studentUid: String, text: String, senderId: String, senderType: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            StudentAdminChatRepository.sendMessage(
                studentUid,
                StudentAdminChatMessage(
                    text = text,
                    senderId = senderId,
                    senderType = senderType
                )
            )
        }
    }

    // New: Real-time listener for all chat threads for admin
    private fun startListeningForChatThreads() {
        Log.d("ADMIN_CHAT_DEBUG", "Setting up real-time listener for chat threads")
        threadsListenerRegistration?.remove()
        threadsListenerRegistration = StudentAdminChatRepository.listenForAllChatThreadsForAdmin { threads ->
            Log.d("ADMIN_CHAT_DEBUG", "Real-time listener received ${threads.size} chat threads")
            _chatThreads.value = threads
        }
        // Also load manually to ensure we get data
        loadAllChatThreadsForAdmin()
    }

    fun loadAllChatThreadsForAdmin() {
        Log.d("ADMIN_CHAT_DEBUG", "Loading chat threads manually")
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val threads = StudentAdminChatRepository.getAllChatThreadsForAdmin()
                Log.d("ADMIN_CHAT_DEBUG", "Manual load received ${threads.size} chat threads")
                _chatThreads.value = threads
            } catch (e: Exception) {
                Log.e("ADMIN_CHAT_DEBUG", "Error loading chat threads: ${e.message}")
            }
        }
    }

    fun createTestMessage() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                StudentAdminChatRepository.createTestMessage()
                Log.d("ADMIN_CHAT_DEBUG", "Test message created successfully")
                // Reload chat threads after creating test message
                loadAllChatThreadsForAdmin()
            } catch (e: Exception) {
                Log.e("ADMIN_CHAT_DEBUG", "Error creating test message: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopListening()
    }
} 