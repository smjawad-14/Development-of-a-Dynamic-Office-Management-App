package com.example.icedepartment.repository

import com.example.icedepartment.model.ResearchProject
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object ResearchProjectRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("research_projects")

    fun addResearchProject(
        project: ResearchProject,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val docRef = if (project.id.isNotBlank()) collection.document(project.id) else collection.document()
        val projectWithId = project.copy(id = docRef.id, timestamp = System.currentTimeMillis())
        docRef.set(projectWithId)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun getResearchProjectsByUser(
        userId: String,
        onResult: (List<ResearchProject>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        collection.whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                val projects = result.documents.mapNotNull { it.toObject(ResearchProject::class.java) }
                android.util.Log.d("RESEARCH_FIRESTORE", "Fetched ${projects.size} projects for userId=$userId")
                projects.forEach {
                    if (it.userId.isBlank() || it.id.isBlank()) {
                        android.util.Log.e("RESEARCH_FIRESTORE", "Project with missing userId or id: $it")
                    }
                }
                onResult(projects)
            }
            .addOnFailureListener { e ->
                android.util.Log.e("RESEARCH_FIRESTORE", "Error fetching projects for userId=$userId", e)
                onFailure(e)
            }
    }

    fun getAllResearchProjects(
        onResult: (List<ResearchProject>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        collection.orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                val projects = result.documents.mapNotNull { it.toObject(ResearchProject::class.java) }
                android.util.Log.d("RESEARCH_FIRESTORE", "Fetched ${projects.size} total projects")
                projects.forEach {
                    if (it.userId.isBlank() || it.id.isBlank()) {
                        android.util.Log.e("RESEARCH_FIRESTORE", "Project with missing userId or id: $it")
                    }
                }
                onResult(projects)
            }
            .addOnFailureListener { e ->
                android.util.Log.e("RESEARCH_FIRESTORE", "Error fetching all projects", e)
                onFailure(e)
            }
    }
} 