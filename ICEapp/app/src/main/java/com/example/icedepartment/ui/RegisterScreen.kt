package com.example.icedepartment.ui

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.icedepartment.isValidEmail
import com.example.icedepartment.isValidId
import com.example.icedepartment.isValidPhone
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegister: (roll: String, password: String, regNo: String, email: String, name: String, batch: String, phone: String) -> Unit,
    onLoginClick: () -> Unit,
    error: String?
) {
    var roll by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var regNo by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var rollError by remember { mutableStateOf<String?>(null) }
    var regNoError by remember { mutableStateOf<String?>(null) }
    val batchOptions = listOf(
        "1st Year 1st Semester",
        "1st Year 2nd Semester",
        "2nd Year 1st Semester",
        "2nd Year 2nd Semester",
        "3rd Year 1st Semester",
        "3rd Year 2nd Semester",
        "4th Year 1st Semester",
        "4th Year 2nd Semester"
    )
    var expanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    // Add a state to track registration success
    var registrationSuccess by remember { mutableStateOf(false) }
    // Track previous error to avoid navigating on error
    var prevError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        localError = null
        rollError = null
        regNoError = null
        // No direct way to clear prop error, but it will be replaced on new registration attempt
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FB)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color(0xFF388E3C), modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text("Student Register", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF388E3C)))
                Spacer(Modifier.height(24.dp))
                // Roll awareness
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("*", color = Color.Red)
                    Spacer(Modifier.width(4.dp))
                    Text("Roll number must be unique (duplicate not allowed)", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = roll,
                    onValueChange = {
                        roll = it
                        rollError = when {
                            roll.isBlank() -> "Roll is required"
                            !isValidId(roll) -> "Roll must be exactly 6 digits"
                            else -> null
                        }
                    },
                    label = { Text("Roll") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = rollError != null
                )
                if (rollError != null) {
                    Text(rollError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                // Registration No awareness
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("*", color = Color.Red)
                    Spacer(Modifier.width(4.dp))
                    Text("Registration No must be unique (duplicate not allowed)", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = regNo,
                    onValueChange = {
                        regNo = it
                        regNoError = when {
                            regNo.isBlank() -> "Registration No is required"
                            !regNo.matches(Regex("^\\d{7}$")) -> "Registration No must be exactly 7 digits"
                            else -> null
                        }
                    },
                    label = { Text("Registration No") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = regNoError != null
                )
                if (regNoError != null) {
                    Text(regNoError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(12.dp))
                // Email awareness
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("*", color = Color.Red)
                    Spacer(Modifier.width(4.dp))
                    Text("Email must be unique (duplicate not allowed)", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = batch,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Batch (Semester)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        batchOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    batch = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        isLoading = true
                        localError = null
                        rollError = when {
                            roll.isBlank() -> "Roll is required"
                            !isValidId(roll) -> "Roll must be exactly 6 digits"
                            else -> null
                        }
                        regNoError = when {
                            regNo.isBlank() -> "Registration No is required"
                            !regNo.matches(Regex("^\\d{7}$")) -> "Registration No must be exactly 7 digits"
                            else -> null
                        }
                        when {
                            rollError != null -> { isLoading = false } // Stop loading on local error
                            regNoError != null -> { isLoading = false } // Stop loading on local error
                            password.isBlank() -> { localError = "Password is required"; isLoading = false }
                            password.length < 6 -> { localError = "Password must be at least 6 characters"; isLoading = false }
                            email.isBlank() -> { localError = "Email is required"; isLoading = false }
                            !isValidEmail(email) -> { localError = "Invalid email format"; isLoading = false }
                            name.isBlank() -> { localError = "Name is required"; isLoading = false }
                            phone.isBlank() -> { localError = "Phone number is required"; isLoading = false }
                            !isValidPhone(phone) -> { localError = "Invalid phone number"; isLoading = false }
                            batch.isBlank() -> { localError = "Please select your batch"; isLoading = false }
                            else -> {
                                prevError = error
                                onRegister(roll, password, regNo, email, name, batch, phone)
                                // registrationSuccess will be set by effect below
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = batch.isNotBlank() && !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Register", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                if (isLoading) {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator(
                        color = Color(0xFF388E3C),
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Already have an account? ",
                        color = Color(0xFF388E3C)
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed = interactionSource.collectIsPressedAsState().value
                    Text(
                        text = "Login",
                        color = Color(0xFF388E3C),
                        textDecoration = if (isPressed) TextDecoration.Underline else TextDecoration.None,
                        modifier = Modifier
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                onLoginClick()
                            }
                    )
                }
                // Show backend error (like duplicate roll or email) below the Register button
                if ((localError ?: error) != null) {
                    Spacer(Modifier.height(8.dp))
                    Text((localError ?: error)!!, color = Color.Red)
                }
            }
        }
    }
    // Only navigate to login if registrationSuccess is true and error is null or blank
    LaunchedEffect(error) {
        if (registrationSuccess && (error == null || error.isBlank())) {
            registrationSuccess = false
            prevError = null
            localError = null
            onLoginClick()
        } else if (registrationSuccess && error != null && error.isNotBlank() && error != prevError) {
            // If error comes after registration attempt, reset registrationSuccess so it doesn't navigate
            registrationSuccess = false
            prevError = error
        } else if (!registrationSuccess && (error == null || error.isBlank()) && prevError != null) {
            // If error cleared after a failed attempt, allow next registration
            prevError = null
        }
    }
    // Set registrationSuccess only when backend error is clear
    LaunchedEffect(error) {
        if (error == null || error.isBlank()) {
            registrationSuccess = true
        }
    }
    // Set loading false when error or registrationSuccess changes
    LaunchedEffect(error, registrationSuccess) {
        if (error != null || registrationSuccess) {
            isLoading = false
        }
    }
} 