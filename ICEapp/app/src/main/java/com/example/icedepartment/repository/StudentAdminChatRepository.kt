package com.example.icedepartment.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.tasks.await
import com.example.icedepartment.model.User
import android.util.Log

// Message data class for chat
data class StudentAdminChatMessage(
    val text: String = "",
    val senderId: String = "",
    val senderType: String = "", // "student" or "admin"
    val timestamp: Long = 0L,
    val readStatus: Boolean = false // true = read by admin, false = unread
)

data class ChatThreadPreview(
    val studentUid: String = "",
    val lastMessage: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0
)

object StudentAdminChatRepository {
    private val db = FirebaseFirestore.getInstance()
    private fun chatCollection(studentUid: String) =
        db.collection("student_admin_chats").document(studentUid).collection("messages")

    suspend fun sendMessage(
        studentUid: String,
        message: StudentAdminChatMessage
    ) {
        try {
            // Ensure the student document exists
            ensureStudentDocumentExists(studentUid)
            
            // Create a unique message ID
            val messageId = System.currentTimeMillis().toString()
            
            // Use set() with merge to ensure document exists
            // Admin messages are automatically marked as read
            val messageToSend = message.copy(
                timestamp = System.currentTimeMillis(),
                readStatus = message.senderType == "admin" // Admin messages are automatically read
            )
            chatCollection(studentUid)
                .document(messageId)
                .set(messageToSend)
                .await()
            
            android.util.Log.d("CHAT_DEBUG", "Message sent to Firestore for $studentUid with ID: $messageId")
        } catch (e: Exception) {
            android.util.Log.e("CHAT_DEBUG", "Failed to send message: ${e.message}")
            throw e
        }
    }

    private suspend fun ensureStudentDocumentExists(studentUid: String) {
        try {
            // Create the student document if it doesn't exist
            db.collection("student_admin_chats")
                .document(studentUid)
                .set(mapOf("createdAt" to System.currentTimeMillis()), com.google.firebase.firestore.SetOptions.merge())
                .await()
            android.util.Log.d("CHAT_DEBUG", "Ensured student document exists for: $studentUid")
        } catch (e: Exception) {
            android.util.Log.e("CHAT_DEBUG", "Failed to ensure student document exists: ${e.message}")
        }
    }

    fun listenForMessages(
        studentUid: String,
        onMessages: (List<StudentAdminChatMessage>) -> Unit
    ): ListenerRegistration {
        return chatCollection(studentUid)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { it.toObject(StudentAdminChatMessage::class.java) }
                    onMessages(messages)
                }
            }
    }

    // New: Real-time listener for all chat threads for admin
    fun listenForAllChatThreadsForAdmin(onThreads: (List<ChatThreadPreview>) -> Unit): ListenerRegistration {
        Log.d("ADMIN_CHAT_DEBUG", "Setting up Firestore listener for chat threads")
        return db.collection("student_admin_chats")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("ADMIN_CHAT_DEBUG", "Firestore listener error: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    Log.d("ADMIN_CHAT_DEBUG", "Firestore listener received ${snapshot.documents.size} documents")
                    val threads = mutableListOf<ChatThreadPreview>()
                    val docs = snapshot.documents
                    if (docs.isEmpty()) {
                        Log.d("ADMIN_CHAT_DEBUG", "No chat documents found")
                        onThreads(emptyList())
                        return@addSnapshotListener
                    }
                    var processed = 0
                    for (threadDoc in docs) {
                        val studentUid = threadDoc.id
                        Log.d("ADMIN_CHAT_DEBUG", "Processing chat thread for student: $studentUid")
                        db.collection("student_admin_chats")
                            .document(studentUid)
                            .collection("messages")
                            .orderBy("timestamp", Query.Direction.DESCENDING)
                            .limit(1)
                            .get()
                            .addOnSuccessListener { messagesSnapshot ->
                                val lastMsg = messagesSnapshot.documents.firstOrNull()?.toObject(StudentAdminChatMessage::class.java)
                                val lastMessage = lastMsg?.text ?: ""
                                val lastTimestamp = lastMsg?.timestamp ?: 0L
                                Log.d("ADMIN_CHAT_DEBUG", "Last message for $studentUid: '$lastMessage' at $lastTimestamp")
                                db.collection("student_admin_chats")
                                    .document(studentUid)
                                    .collection("messages")
                                    .whereNotEqualTo("senderType", "admin")
                                    .get()
                                    .addOnSuccessListener { unreadSnapshot ->
                                        // Filter unread messages in memory instead of using composite query
                                        val unreadCount = unreadSnapshot.documents.count { doc ->
                                            val message = doc.toObject(StudentAdminChatMessage::class.java)
                                            message?.readStatus == false
                                        }
                                        Log.d("ADMIN_CHAT_DEBUG", "Unread count for $studentUid: $unreadCount")
                                        threads.add(
                                            ChatThreadPreview(
                                                studentUid = studentUid,
                                                lastMessage = lastMessage,
                                                lastTimestamp = lastTimestamp,
                                                unreadCount = unreadCount
                                            )
                                        )
                                        processed++
                                        if (processed == docs.size) {
                                            Log.d("ADMIN_CHAT_DEBUG", "All threads processed, sending ${threads.size} threads")
                                            onThreads(threads.sortedByDescending { it.lastTimestamp })
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        Log.e("ADMIN_CHAT_DEBUG", "Error getting unread count for $studentUid: ${e.message}")
                                        processed++
                                        if (processed == docs.size) {
                                            onThreads(threads.sortedByDescending { it.lastTimestamp })
                                        }
                                    }
                            }
                            .addOnFailureListener { e ->
                                Log.e("ADMIN_CHAT_DEBUG", "Error getting last message for $studentUid: ${e.message}")
                                processed++
                                if (processed == docs.size) {
                                    onThreads(threads.sortedByDescending { it.lastTimestamp })
                                }
                            }
                    }
                }
            }
    }

    suspend fun getAllChatThreadsForAdmin(): List<ChatThreadPreview> {
        Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Getting all chat threads")
        val db = FirebaseFirestore.getInstance()
        val threads = mutableListOf<ChatThreadPreview>()
        try {
            // First, check if the collection exists
            val collectionRef = db.collection("student_admin_chats")
            Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Checking collection: student_admin_chats")
            
            val chatThreadsSnapshot = collectionRef.get().await()
            Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Found ${chatThreadsSnapshot.documents.size} chat documents")
            
            if (chatThreadsSnapshot.documents.isEmpty()) {
                Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: No documents found in student_admin_chats collection")
                return emptyList()
            }
            
            for (threadDoc in chatThreadsSnapshot.documents) {
                val studentUid = threadDoc.id
                Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Processing $studentUid")
                
                // Check if messages subcollection exists
                val messagesRef = db.collection("student_admin_chats")
                    .document(studentUid)
                    .collection("messages")
                
                val messagesSnapshot = messagesRef
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .limit(1)
                    .get().await()
                
                Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Found ${messagesSnapshot.documents.size} messages for $studentUid")
                
                val lastMsg = messagesSnapshot.documents.firstOrNull()?.toObject(StudentAdminChatMessage::class.java)
                val lastMessage = lastMsg?.text ?: ""
                val lastTimestamp = lastMsg?.timestamp ?: 0L
                
                Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Last message for $studentUid: '$lastMessage' at $lastTimestamp")
                
                // Count unread messages for admin (senderType != "admin" and not marked as read)
                val unreadSnapshot = messagesRef
                    .whereNotEqualTo("senderType", "admin")
                    .get().await()
                // Filter unread messages in memory instead of using composite query
                val unreadCount = unreadSnapshot.documents.count { doc ->
                    val message = doc.toObject(StudentAdminChatMessage::class.java)
                    message?.readStatus == false
                }
                
                Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Unread count for $studentUid: $unreadCount")
                
                threads.add(ChatThreadPreview(
                    studentUid = studentUid,
                    lastMessage = lastMessage,
                    lastTimestamp = lastTimestamp,
                    unreadCount = unreadCount
                ))
            }
            // Sort by lastTimestamp descending
            val sortedThreads = threads.sortedByDescending { it.lastTimestamp }
            Log.d("ADMIN_CHAT_DEBUG", "Manual fetch: Returning ${sortedThreads.size} threads")
            return sortedThreads
        } catch (e: Exception) {
            Log.e("ADMIN_CHAT_DEBUG", "Manual fetch error: ${e.message}")
            e.printStackTrace()
            return emptyList()
        }
    }

    // Mark all messages from a student as read when admin opens chat
    suspend fun markMessagesAsRead(studentUid: String) {
        try {
            Log.d("CHAT_DEBUG", "Marking messages as read for student: $studentUid")
            
            // Get all student messages and filter unread ones in memory
            val allStudentMessages = chatCollection(studentUid)
                .whereNotEqualTo("senderType", "admin")
                .get()
                .await()
            
            val unreadMessages = allStudentMessages.documents.filter { doc ->
                val message = doc.toObject(StudentAdminChatMessage::class.java)
                message?.readStatus == false
            }
            
            Log.d("CHAT_DEBUG", "Found ${unreadMessages.size} unread messages for $studentUid")
            
            // Mark each message as read
            for (messageDoc in unreadMessages) {
                val message = messageDoc.toObject(StudentAdminChatMessage::class.java)
                if (message != null) {
                    chatCollection(studentUid)
                        .document(messageDoc.id)
                        .update("readStatus", true)
                        .await()
                }
            }
            
            Log.d("CHAT_DEBUG", "Successfully marked ${unreadMessages.size} messages as read for $studentUid")
        } catch (e: Exception) {
            Log.e("CHAT_DEBUG", "Failed to mark messages as read: ${e.message}")
        }
    }

    // Update existing messages to add readStatus field for backward compatibility
    suspend fun updateExistingMessagesWithReadStatus() {
        try {
            Log.d("CHAT_DEBUG", "Updating existing messages with readStatus field")
            
            val allChats = db.collection("student_admin_chats").get().await()
            
            for (chatDoc in allChats.documents) {
                val studentUid = chatDoc.id
                val messages = chatCollection(studentUid).get().await()
                
                for (messageDoc in messages.documents) {
                    val message = messageDoc.toObject(StudentAdminChatMessage::class.java)
                    if (message != null && !messageDoc.contains("readStatus")) {
                        // Add readStatus field to existing messages
                        val updatedMessage = message.copy(
                            readStatus = message.senderType == "admin" // Admin messages are read by default
                        )
                        chatCollection(studentUid)
                            .document(messageDoc.id)
                            .set(updatedMessage)
                            .await()
                        Log.d("CHAT_DEBUG", "Updated message ${messageDoc.id} with readStatus")
                    }
                }
            }
            
            Log.d("CHAT_DEBUG", "Successfully updated all existing messages with readStatus")
        } catch (e: Exception) {
            Log.e("CHAT_DEBUG", "Failed to update existing messages: ${e.message}")
        }
    }

    // Test function to manually create a test message
    suspend fun createTestMessage() {
        try {
            val testStudentUid = "200614"
            val testMessage = StudentAdminChatMessage(
                text = "Test message from student",
                senderId = testStudentUid,
                senderType = "student",
                timestamp = System.currentTimeMillis(),
                readStatus = false // This will be unread
            )
            
            // Ensure document exists
            ensureStudentDocumentExists(testStudentUid)
            
            // Create message
            val messageId = System.currentTimeMillis().toString()
            chatCollection(testStudentUid)
                .document(messageId)
                .set(testMessage)
                .await()
            
            android.util.Log.d("CHAT_DEBUG", "Test message created successfully for $testStudentUid")
        } catch (e: Exception) {
            android.util.Log.e("CHAT_DEBUG", "Failed to create test message: ${e.message}")
            e.printStackTrace()
        }
    }
} 