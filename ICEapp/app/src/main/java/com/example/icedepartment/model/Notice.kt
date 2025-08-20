package com.example.icedepartment.model

data class Notice(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val fileUrl: String = "",
    val imagePublicId: String = "", // Cloudinary public_id for image
    val filePublicId: String = "",  // Cloudinary public_id for file
    val timestamp: Long = System.currentTimeMillis(),
    val seenBy: List<String> = emptyList(), // List of user IDs who have seen this notice
    val comments: List<Comment> = emptyList() // List of comments on this notice
)

data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userType: String = "", // "admin" or "student"
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
) 