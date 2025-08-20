package com.example.icedepartment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.util.Log

// Simple message data class
data class ChatMessage(val text: String, val isUser: Boolean)

class ChatbotViewModel : ViewModel() {


    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    fun sendMessage(input: String, userId: String, userType: String, userBatch: String = "") {
        val userMsg = ChatMessage(input, true)
        _messages.value = _messages.value + userMsg

        when {
            input.contains("routine", ignoreCase = true) || input.contains("ক্লাস", ignoreCase = true) -> {
                viewModelScope.launch {
                    val routine = fetchRoutineFromFirestore(userBatch)
                    _messages.value = _messages.value + ChatMessage(routine, false)
                }
            }
            input.contains("notice", ignoreCase = true) || input.contains("নোটিশ", ignoreCase = true) -> {
                viewModelScope.launch {
                    val notice = fetchNoticeFromFirestore(userBatch)
                    _messages.value = _messages.value + ChatMessage(notice, false)
                }
            }
            input.contains("exam", ignoreCase = true) || input.contains("পরীক্ষা", ignoreCase = true) -> {
                viewModelScope.launch {
                    val exam = fetchExamFromFirestore(userBatch)
                    _messages.value = _messages.value + ChatMessage(exam, false)
                }
            }
            else -> {
                _messages.value = _messages.value + ChatMessage("দুঃখিত, আমি বুঝতে পারিনি। দয়া করে routine, notice, exam ইত্যাদি লিখে চেষ্টা করুন।", false)
            }
        }
    }

    private suspend fun fetchRoutineFromFirestore(batch: String): String {
        val userBatch = batch.trim().lowercase().replace(" ", "")
        Log.d("RoutineDebug", "User batch (normalized): '$userBatch'")
        return try {
            val allRoutines = Firebase.firestore.collection("routine")
                .get()
                .await()
            allRoutines.documents.forEach {
                val docBatch = (it.getString("batch") ?: "").trim().lowercase().replace(" ", "")
                Log.d("RoutineDebug", "Routine doc batch (normalized): '$docBatch', details: '${it.getString("details")}'")
            }
            val filtered = if (userBatch.isBlank()) {
                allRoutines.documents
            } else {
                allRoutines.documents.filter {
                    val docBatch = (it.getString("batch") ?: "").trim().lowercase().replace(" ", "")
                    docBatch == userBatch
                }
            }
            if (filtered.isEmpty()) {
                if (allRoutines.documents.isEmpty()) {
                    "কোনো রুটিন ডাটাবেসে নেই।"
                } else {
                    "আপনার ব্যাচের জন্য কোনো রুটিন পাওয়া যায়নি।\nদয়া করে ব্যাচের নাম সঠিক আছে কিনা চেক করুন।"
                }
            } else filtered.joinToString("\n") { it.getString("details") ?: "" }
        } catch (e: Exception) {
            "রুটিন আনতে সমস্যা হয়েছে: ${e.localizedMessage}"
        }
    }

    private suspend fun fetchNoticeFromFirestore(batch: String): String {
        return try {
            val snapshot = Firebase.firestore.collection("notice")
                .whereEqualTo("batch", batch)
                .get()
                .await()
            if (snapshot.isEmpty) "নোটিশ পাওয়া যায় নি।" else snapshot.documents.joinToString("\n") { it.getString("title") + ": " + (it.getString("description") ?: "") }
        } catch (e: Exception) {
            "নোটিশ আনতে সমস্যা হয়েছে: ${e.localizedMessage}"
        }
    }

    private suspend fun fetchExamFromFirestore(batch: String): String {
        return try {
            val snapshot = Firebase.firestore.collection("exam")
                .whereEqualTo("batch", batch)
                .get()
                .await()
            if (snapshot.isEmpty) "পরীক্ষার তথ্য পাওয়া যায়নি।" else snapshot.documents.joinToString("\n") { it.getString("title") + ": " + (it.getString("date") ?: "") }
        } catch (e: Exception) {
            "পরীক্ষার তথ্য আনতে সমস্যা হয়েছে: ${e.localizedMessage}"
        }
    }
} 