package com.example.icedepartment.model

// User data class for Firebase user info

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val userType: String = "", // "admin", "student", or "teacher"
    val phone: String = "", // student's phone number or teacher's personal phone
    val batch: String = "", // student's batch/semester
    val regNo: String = "", // student's registration number
    val designation: String = "", // teacher's designation
    val profileDetails: String = "", // teacher's full profile details
    val degree: String = "", // teacher's degree
    val department: String = "", // teacher's department
    val university: String = "", // teacher's university
    val address: String = "", // teacher's address
    val officePhone: String = "", // teacher's office phone
    val officeEmail: String = "", // teacher's office email
    val personalEmail: String = "", // teacher's personal email
    val cvLink: String = "", // teacher's CV download link
    val profilePictureUrl: String? = null, // user's profile picture URL
    val isActive: Boolean = true // user's online/offline status
) 