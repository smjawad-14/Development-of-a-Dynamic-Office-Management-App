package com.example.icedepartment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.icedepartment.model.ResearchProject
import com.example.icedepartment.repository.ResearchProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ResearchProjectViewModel : ViewModel() {
    private val _projects = MutableStateFlow<List<ResearchProject>>(emptyList())
    val projects: StateFlow<List<ResearchProject>> = _projects

    private val _allProjects = MutableStateFlow<List<ResearchProject>>(emptyList())
    val allProjects: StateFlow<List<ResearchProject>> = _allProjects

    var type = MutableStateFlow("")
    var category = MutableStateFlow("")
    var title = MutableStateFlow("")
    var description = MutableStateFlow("")
    var link = MutableStateFlow("")
    var linkType = MutableStateFlow("")
    var uploading = MutableStateFlow(false)
    var uploadError = MutableStateFlow<String?>(null)
    var fetchError = MutableStateFlow<String?>(null)

    fun uploadProject(userId: String) {
        if (title.value.isBlank() || description.value.isBlank()) {
            uploadError.value = "Title and description required"
            return
        }
        uploading.value = true
        uploadError.value = null
        val project = ResearchProject(
            userId = userId,
            type = type.value,
            category = category.value,
            title = title.value,
            description = description.value,
            link = link.value,
            linkType = linkType.value
        )
        ResearchProjectRepository.addResearchProject(
            project,
            onSuccess = {
                uploading.value = false
                clearForm()
                // Refresh list
                fetchProjects(userId)
            },
            onFailure = {
                uploading.value = false
                uploadError.value = it.message
            }
        )
    }

    fun fetchProjects(userId: String) {
        ResearchProjectRepository.getResearchProjectsByUser(
            userId,
            onResult = {
                _projects.value = it
                fetchError.value = null
            },
            onFailure = {
                _projects.value = emptyList()
                fetchError.value = it.message
            }
        )
    }

    fun fetchAllProjects() {
        ResearchProjectRepository.getAllResearchProjects(
            onResult = {
                _allProjects.value = it
                fetchError.value = null
            },
            onFailure = {
                _allProjects.value = emptyList()
                fetchError.value = it.message
            }
        )
    }

    fun clearForm() {
        type.value = ""
        category.value = ""
        title.value = ""
        description.value = ""
        link.value = ""
        linkType.value = ""
    }
} 