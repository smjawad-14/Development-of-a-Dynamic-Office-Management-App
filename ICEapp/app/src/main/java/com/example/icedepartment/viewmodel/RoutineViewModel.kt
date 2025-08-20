package com.example.icedepartment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.icedepartment.repository.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Data class for routine (must match Firestore fields)
data class RoutineItem(
    val day: String = "",
    val time: String = "",
    val subject: String = "",
    val room: String = "",
    val teacher: String = "",
    val batch: String = ""
)

class RoutineViewModel : ViewModel() {
    private val repository = RoutineRepository()
    private val _routines = MutableStateFlow<List<RoutineItem>>(emptyList())
    val routines: StateFlow<List<RoutineItem>> = _routines

    // Fetch all routines (for admin)
    fun fetchRoutines(batch: String = "") {
        viewModelScope.launch {
            if (batch.isBlank()) {
                // For admin, fetch all routines
                _routines.value = repository.getAllRoutines()
            } else {
                _routines.value = repository.getRoutinesForBatch(batch)
            }
        }
    }

    // Fetch routines for a specific batch (for student)
    fun fetchRoutinesForBatch(batch: String) {
        viewModelScope.launch {
            _routines.value = repository.getRoutinesForBatch(batch)
        }
    }

    // Add and delete logic remains for admin
    fun addRoutine(routine: RoutineItem, onResult: (Boolean) -> Unit = {}) {
        repository.addRoutine(routine) { success ->
            onResult(success)
        }
    }

    fun deleteRoutine(routine: RoutineItem, onResult: (Boolean) -> Unit = {}) {
        repository.deleteRoutine(routine) { success ->
            onResult(success)
        }
    }
} 