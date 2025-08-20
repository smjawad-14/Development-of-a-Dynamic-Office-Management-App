package com.example.icedepartment.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.icedepartment.model.Notice
import com.example.icedepartment.model.Comment
import com.example.icedepartment.repository.NoticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UploadState {
    object Idle : UploadState()
    object Loading : UploadState()
    object Success : UploadState()
    data class Error(val message: String) : UploadState()
}

class NoticeViewModel(private val context: Context) : ViewModel() {
    private val repo = NoticeRepository(context)

    private val _notices = MutableStateFlow<List<Notice>>(emptyList())
    val notices: StateFlow<List<Notice>> = _notices

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _uploadState = MutableStateFlow<UploadState>(UploadState.Idle)
    val uploadState: StateFlow<UploadState> = _uploadState

    private val _selectedNotice = MutableStateFlow<Notice?>(null)
    val selectedNotice: StateFlow<Notice?> = _selectedNotice

    fun uploadNotice(title: String, description: String, imageUri: Uri?, fileUri: Uri?) {
        viewModelScope.launch {
            _uploadState.value = UploadState.Loading
            try {
                val result = repo.uploadNotice(title, description, imageUri, fileUri)
                if (result.isSuccess) {
                    _uploadState.value = UploadState.Success
                    loadNotices()
                } else {
                    _uploadState.value = UploadState.Error(result.exceptionOrNull()?.message ?: "Upload failed")
                }
            } catch (e: Exception) {
                _uploadState.value = UploadState.Error(e.message ?: "Upload failed")
            }
        }
    }

    fun loadNotices() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _notices.value = repo.getAllNotices()
            } catch (e: Exception) {
                // Handle error silently for now
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun resetUploadState() {
        _uploadState.value = UploadState.Idle
    }

    fun markNoticeAsSeen(noticeId: String, userId: String) {
        viewModelScope.launch {
            try {
                repo.markNoticeAsSeen(noticeId, userId)
                // Reload notices to get updated seen status
                loadNotices()
            } catch (e: Exception) {
                // Handle error silently for now
            }
        }
    }

    fun addComment(noticeId: String, comment: Comment) {
        viewModelScope.launch {
            try {
                repo.addComment(noticeId, comment)
                // Reload notices to get updated comments
                loadNotices()
            } catch (e: Exception) {
                // Handle error silently for now
            }
        }
    }

    fun selectNotice(notice: Notice?) {
        _selectedNotice.value = notice
    }

    fun refreshNotice(noticeId: String) {
        viewModelScope.launch {
            try {
                val updatedNotice = repo.getNoticeById(noticeId)
                if (updatedNotice != null) {
                    _selectedNotice.value = updatedNotice
                }
            } catch (e: Exception) {
                // Handle error silently for now
            }
        }
    }

    fun deleteNotice(noticeId: String) {
        viewModelScope.launch {
            try {
                val result = repo.deleteNotice(noticeId)
                if (result.isSuccess) {
                    loadNotices()
                }
            } catch (e: Exception) {
                // Handle error if needed
            }
        }
    }

    fun editNotice(noticeId: String, title: String, description: String, imageUrl: String, fileUrl: String) {
        viewModelScope.launch {
            try {
                val result = repo.editNotice(noticeId, title, description, imageUrl, fileUrl)
                if (result.isSuccess) {
                    loadNotices()
                }
            } catch (e: Exception) {
                // Handle error if needed
            }
        }
    }
} 