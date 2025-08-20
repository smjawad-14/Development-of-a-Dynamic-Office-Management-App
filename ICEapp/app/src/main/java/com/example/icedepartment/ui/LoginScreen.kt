package com.example.icedepartment.ui

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.icedepartment.isValidId
import com.example.icedepartment.isValidPassword
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.text.style.TextDecoration

@Composable
fun NetworkStatusBarOnce(isOnline: Boolean) {
    var shown by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!shown) {
            visible = true
            shown = true
            kotlinx.coroutines.delay(2000)
            visible = false
        }
    }
    if (visible) {
        val color = if (isOnline) Color(0xFF388E3C) else Color(0xFFD32F2F)
        val text = if (isOnline) "Back online" else "You are offline"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = Color.White, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onRegisterClick: () -> Unit,
    error: String?
) {
    var roll by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Set loading false when error or localError changes
    LaunchedEffect(error, localError) {
        if (error != null || localError != null) {
            isLoading = false
        }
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
                modifier = Modifier.padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Login, contentDescription = null, tint = Color(0xFF1976D2), modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text("Login", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1976D2)))
                Spacer(Modifier.height(24.dp))
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("Roll") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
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
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        isLoading = true
                        localError = null
                        if (roll == "admin" && password == "admin") {
                            onLogin(roll, password)
                        } else if (!isValidId(roll)) {
                            localError = "Roll must be exactly 6 digits"
                            isLoading = false // Stop loading immediately on local error
                        } else if (!isValidPassword(password)) {
                            localError = "Password must be at least 6 characters"
                            isLoading = false // Stop loading immediately on local error
                        } else {
                            onLogin(roll, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Sign In", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                if (isLoading) {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator(
                        color = Color(0xFF1976D2),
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
                        "Student? Don't have an account? ",
                        color = Color(0xFF1976D2)
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed = interactionSource.collectIsPressedAsState().value
                    Text(
                        text = "Register",
                        color = Color(0xFF1976D2),
                        textDecoration = if (isPressed) TextDecoration.Underline else TextDecoration.None,
                        modifier = Modifier
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                onRegisterClick()
                            }
                    )
                }
                (localError ?: error)?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color.Red)
                }
            }
        }
    }
} 