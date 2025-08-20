package com.example.icedepartment.repository

import com.example.icedepartment.viewmodel.RoutineItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import android.util.Log

class RoutineRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getRoutinesForBatch(batch: String): List<RoutineItem> {
        if (batch.isBlank()) {
            Log.d("ROUTINE_REPO_DEBUG", "getRoutinesForBatch: batch is blank, returning empty list")
            return emptyList()
        }
        
        val batchNormalized = batch.trim().lowercase().replace(" ", "")
        Log.d("ROUTINE_REPO_DEBUG", "getRoutinesForBatch: searching for batch '$batchNormalized'")
        
        return try {
            // First try exact match
            val snapshot = db.collection("routines")
                .whereEqualTo("batch", batch)
                .get()
                .await()
            
            val routines = snapshot.toObjects(RoutineItem::class.java)
            Log.d("ROUTINE_REPO_DEBUG", "getRoutinesForBatch: found ${routines.size} routines with exact batch match")
            
            // If no exact matches, try normalized matching
            if (routines.isEmpty()) {
                Log.d("ROUTINE_REPO_DEBUG", "getRoutinesForBatch: no exact matches, trying normalized matching")
                val allRoutines = db.collection("routines").get().await().toObjects(RoutineItem::class.java)
                val filteredRoutines = allRoutines.filter { routine ->
                    val routineBatchNormalized = routine.batch.trim().lowercase().replace(" ", "")
                    Log.d("ROUTINE_REPO_DEBUG", "Comparing '$batchNormalized' with '$routineBatchNormalized'")
                    routineBatchNormalized == batchNormalized
                }
                Log.d("ROUTINE_REPO_DEBUG", "getRoutinesForBatch: found ${filteredRoutines.size} routines with normalized matching")
                filteredRoutines
            } else {
                routines
            }
        } catch (e: Exception) {
            Log.e("ROUTINE_REPO_DEBUG", "getRoutinesForBatch: error fetching routines", e)
            emptyList()
        }
    }

    suspend fun getAllRoutines(): List<RoutineItem> {
        return try {
            val snapshot = db.collection("routines").get().await()
            val routines = snapshot.toObjects(RoutineItem::class.java)
            Log.d("ROUTINE_REPO_DEBUG", "getAllRoutines: found ${routines.size} routines (admin)")
            routines
        } catch (e: Exception) {
            Log.e("ROUTINE_REPO_DEBUG", "getAllRoutines: error fetching all routines", e)
            emptyList()
        }
    }

    fun addRoutine(routine: RoutineItem, onResult: (Boolean) -> Unit) {
        Log.d("ROUTINE_REPO_DEBUG", "addRoutine: adding routine with batch '${routine.batch}'")
        db.collection("routines")
            .add(routine)
            .addOnSuccessListener { 
                Log.d("ROUTINE_REPO_DEBUG", "addRoutine: routine added successfully")
                onResult(true) 
            }
            .addOnFailureListener { 
                Log.e("ROUTINE_REPO_DEBUG", "addRoutine: failed to add routine", it)
                onResult(false) 
            }
    }

    fun deleteRoutine(routine: RoutineItem, onResult: (Boolean) -> Unit) {
        Log.d("ROUTINE_REPO_DEBUG", "deleteRoutine: deleting routine with batch '${routine.batch}'")
        // Find the document by matching all fields since RoutineItem doesn't have document ID
        db.collection("routines")
            .whereEqualTo("day", routine.day)
            .whereEqualTo("time", routine.time)
            .whereEqualTo("subject", routine.subject)
            .whereEqualTo("room", routine.room)
            .whereEqualTo("teacher", routine.teacher)
            .whereEqualTo("batch", routine.batch)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    val documentId = querySnapshot.documents.first().id
                    db.collection("routines").document(documentId).delete()
                        .addOnSuccessListener {
                            Log.d("ROUTINE_REPO_DEBUG", "deleteRoutine: routine deleted successfully")
                            onResult(true)
                        }
                        .addOnFailureListener {
                            Log.e("ROUTINE_REPO_DEBUG", "deleteRoutine: failed to delete routine", it)
                            onResult(false)
                        }
                } else {
                    Log.e("ROUTINE_REPO_DEBUG", "deleteRoutine: routine not found")
                    onResult(false)
                }
            }
            .addOnFailureListener {
                Log.e("ROUTINE_REPO_DEBUG", "deleteRoutine: failed to find routine", it)
                onResult(false)
            }
    }
} 