package com.example.icedepartment.viewmodel

import androidx.lifecycle.ViewModel
import com.example.icedepartment.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState

    // Add this for all students
    private val _allStudents = MutableStateFlow<List<User>>(emptyList())
    val allStudents: StateFlow<List<User>> = _allStudents

    // Add this for all teachers
    private val _allTeachers = MutableStateFlow<List<User>>(emptyList())
    val allTeachers: StateFlow<List<User>> = _allTeachers

    // Add this for all student requests
    private val _allStudentRequests = MutableStateFlow<List<User>>(emptyList())
    val allStudentRequests: StateFlow<List<User>> = _allStudentRequests

    fun register(roll: String, password: String, regNo: String, email: String, name: String, batch: String, phone: String) {
        _errorState.value = null
        // Roll must be exactly 6 digits
        if (!roll.matches(Regex("^\\d{6}$"))) {
            _errorState.value = "Roll must be exactly 6 digits"
            return
        }
        // Registration No must be exactly 7 digits
        if (!regNo.matches(Regex("^\\d{7}$"))) {
            _errorState.value = "Registration No must be exactly 7 digits"
            return
        }
        // Check for duplicate roll number in requests and users
        db.collection("student_requests").document(roll).get().addOnSuccessListener { reqDoc ->
            if (reqDoc.exists()) {
                _errorState.value = "Roll number already requested"
                return@addOnSuccessListener
            }
            db.collection("users").document(roll).get().addOnSuccessListener { userDoc ->
                if (userDoc.exists()) {
                    _errorState.value = "Roll number already exists"
                    return@addOnSuccessListener
                }
                // Create user in Firebase Auth (using email)
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener { result ->
                            val uid = result.user?.uid ?: ""
                            val user = User(
                                uid = roll,
                                name = name,
                                email = email,
                                userType = "student",
                                phone = phone,
                                batch = batch,
                                regNo = regNo
                            )
                        db.collection("student_requests").document(roll).set(user)
                            .addOnSuccessListener { }
                            .addOnFailureListener { _errorState.value = it.message }
                        }
                    .addOnFailureListener { _errorState.value = it.message }
                }
            }
    }

    fun login(id: String, password: String) {
        _errorState.value = null
        // Admin shortcut
        if (id == "admin" && password == "admin") {
            _userState.value = User(uid = "admin", name = "Admin", email = "admin", userType = "admin")
            return
        }
        // Student login: check requests first
        db.collection("student_requests").document(id).get()
            .addOnSuccessListener { reqDoc ->
                if (reqDoc.exists()) {
                    _errorState.value = "Please wait for admin approval"
                    return@addOnSuccessListener
                }
                // If not in requests, check users
        db.collection("users").document(id).get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)
                if (user != null) {
                    val email = user.email
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener {
                            _userState.value = user
                        }
                        .addOnFailureListener { 
                            _errorState.value = it.message 
                        }
                } else {
                            _errorState.value = "Please register first"
                        }
                    }
                    .addOnFailureListener { 
                        _errorState.value = it.message 
                }
            }
            .addOnFailureListener { 
                _errorState.value = it.message 
            }
    }

    fun logout() {
        auth.signOut()
        _userState.value = null
    }

    fun setAdminLoggedIn() {
        _userState.value = User(uid = "admin", name = "Admin", email = "admin", userType = "admin")
    }

    fun setStudentLoggedIn(email: String) {
        Log.d("USER_DEBUG", "setStudentLoggedIn: fetching user with email: '$email'")
        db.collection("users").whereEqualTo("email", email).get()
            .addOnSuccessListener { result ->
                val user = result.documents.firstOrNull()?.toObject(User::class.java)
                Log.d("USER_DEBUG", "setStudentLoggedIn: user fetched from Firestore: $user")
                Log.d("USER_DEBUG", "setStudentLoggedIn: user batch: '${user?.batch}'")
                if (user != null) {
                    Log.d("USER_DEBUG", "setStudentLoggedIn: setting user state to: $user")
                    _userState.value = user
                } else {
                    Log.e("USER_DEBUG", "setStudentLoggedIn: user not found in Firestore")
                    _userState.value = null
                }
            }
            .addOnFailureListener {
                Log.e("USER_DEBUG", "setStudentLoggedIn: failed to fetch user", it)
                _userState.value = null
            }
    }

    // Add a function to manually refresh user data
    fun refreshUserData() {
        val currentUser = _userState.value
        if (currentUser != null && currentUser.userType == "student") {
            Log.d("USER_DEBUG", "refreshUserData: refreshing user data for ${currentUser.uid}")
            db.collection("users").document(currentUser.uid).get()
                .addOnSuccessListener { doc ->
                    val updatedUser = doc.toObject(User::class.java)
                    Log.d("USER_DEBUG", "refreshUserData: updated user: $updatedUser")
                    Log.d("USER_DEBUG", "refreshUserData: updated user batch: '${updatedUser?.batch}'")
                    if (updatedUser != null) {
                        _userState.value = updatedUser
                    }
                }
                .addOnFailureListener {
                    Log.e("USER_DEBUG", "refreshUserData: failed to refresh user data", it)
                }
        }
    }

    fun fetchAllStudents() {
        db.collection("users").whereEqualTo("userType", "student").get()
            .addOnSuccessListener { result ->
                val students = result.documents.mapNotNull { it.toObject(User::class.java) }
                _allStudents.value = students
            }
            .addOnFailureListener {
                _allStudents.value = emptyList()
            }
    }

    fun editStudent(updatedUser: User, onResult: (Boolean) -> Unit) {
        Log.d("USER_DEBUG", "editStudent: updating user with batch: '${updatedUser.batch}'")
        db.collection("users").document(updatedUser.uid).set(updatedUser)
            .addOnSuccessListener {
                Log.d("USER_DEBUG", "editStudent: user updated successfully")
                // Update current user state if this is the logged-in user
                if (_userState.value?.uid == updatedUser.uid) {
                    _userState.value = updatedUser
                }
                fetchAllStudents()
                onResult(true)
            }
            .addOnFailureListener {
                Log.e("USER_DEBUG", "editStudent: failed to update user", it)
                onResult(false)
            }
    }

    fun deleteStudent(roll: String, onResult: (Boolean) -> Unit) {
        db.collection("users").document(roll).delete()
            .addOnSuccessListener {
                fetchAllStudents()
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    // Teacher management functions
    fun fetchAllTeachers() {
        db.collection("users").whereEqualTo("userType", "teacher").get()
            .addOnSuccessListener { result ->
                val teachers = result.documents.mapNotNull { it.toObject(User::class.java) }
                _allTeachers.value = teachers
            }
            .addOnFailureListener {
                _allTeachers.value = emptyList()
            }
    }

    fun addTeacher(
        name: String,
        email: String,
        password: String,
        designation: String,
        phone: String,
        profileDetails: String,
        degree: String = "",
        department: String = "",
        university: String = "",
        address: String = "",
        officePhone: String = "",
        officeEmail: String = "",
        personalEmail: String = "",
        cvLink: String = ""
    ) {
        _errorState.value = null
        db.collection("users").whereEqualTo("email", email).get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    _errorState.value = "Email already exists"
                } else {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener { result ->
                            val uid = result.user?.uid ?: ""
                            val teacher = User(
                                uid = uid,
                                name = name,
                                email = email,
                                userType = "teacher",
                                phone = phone,
                                designation = designation,
                                profileDetails = profileDetails,
                                degree = degree,
                                department = department,
                                university = university,
                                address = address,
                                officePhone = officePhone,
                                officeEmail = officeEmail,
                                personalEmail = personalEmail,
                                cvLink = cvLink
                            )
                            db.collection("users").document(uid).set(teacher)
                                .addOnSuccessListener { fetchAllTeachers() }
                                .addOnFailureListener { _errorState.value = it.message }
                        }
                        .addOnFailureListener { _errorState.value = it.message }
                }
            }
            .addOnFailureListener { _errorState.value = it.message }
    }

    fun editTeacher(updatedTeacher: User, onResult: (Boolean) -> Unit) {
        db.collection("users").document(updatedTeacher.uid).set(updatedTeacher)
            .addOnSuccessListener {
                fetchAllTeachers()
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    fun deleteTeacher(uid: String, onResult: (Boolean) -> Unit) {
        db.collection("users").document(uid).delete()
            .addOnSuccessListener {
                fetchAllTeachers()
                onResult(true)
            }
            .addOnFailureListener {
                onResult(false)
            }
    }

    fun fetchAllStudentRequests() {
        db.collection("student_requests").get()
            .addOnSuccessListener { result ->
                val requests = result.documents.mapNotNull { it.toObject(User::class.java) }
                _allStudentRequests.value = requests
            }
            .addOnFailureListener {
                _allStudentRequests.value = emptyList()
            }
    }

    fun acceptStudentRequest(user: User, password: String, onResult: (Boolean) -> Unit) {
        // Move user from student_requests to users
        db.collection("users").document(user.uid).set(user)
            .addOnSuccessListener {
                db.collection("student_requests").document(user.uid).delete()
                    .addOnSuccessListener {
                        fetchAllStudentRequests()
                        fetchAllStudents()
                        onResult(true)
                    }
                    .addOnFailureListener { onResult(false) }
            }
            .addOnFailureListener { onResult(false) }
    }

    fun declineStudentRequest(user: User, onResult: (Boolean) -> Unit) {
        // Delete from student_requests and Firebase Auth
        db.collection("student_requests").document(user.uid).delete()
            .addOnSuccessListener {
                // Try to delete from Firebase Auth by email
                auth.fetchSignInMethodsForEmail(user.email)
                    .addOnSuccessListener { result ->
                        val methods = result.signInMethods
                        if (!methods.isNullOrEmpty()) {
                            auth.currentUser?.delete()?.addOnCompleteListener {
                                fetchAllStudentRequests()
                                onResult(true)
                            }
                        } else {
                            fetchAllStudentRequests()
                            onResult(true)
                        }
                    }
                    .addOnFailureListener {
                        fetchAllStudentRequests()
                        onResult(true)
                    }
            }
            .addOnFailureListener { onResult(false) }
    }

    fun setError(msg: String) {
        _errorState.value = msg
    }
} 