package com.example.icedepartment.ui.Student

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.icedepartment.viewmodel.AuthViewModel
import com.example.icedepartment.model.User
import androidx.compose.runtime.*
import android.util.Log
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.icedepartment.R
import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.icedepartment.utils.CloudinaryConfig
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import com.google.firebase.firestore.SetOptions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import android.widget.Toast


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAccountScreen(
    authViewModel: AuthViewModel = viewModel(),
    navController: NavController? = null,
    darkMode: Boolean = false,
    onChangePassword: () -> Unit = {},
    onDarkMode: () -> Unit = {},
    onLogout: (() -> Unit)? = null,
) {
    val user by authViewModel.userState.collectAsState()
    val isLoading = user == null
    var uploading by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            uploading = true
            uploadError = null
            scope.launch {
                try {
                    CloudinaryConfig.init(context)
                    val url = CloudinaryConfig.uploadCompressedImage(context, uri, "profile_pictures")
                    val db = FirebaseFirestore.getInstance()
                    user?.let { u ->
                        db.collection("users").document(u.uid).update("profilePictureUrl", url)
                            .addOnSuccessListener {
                                uploading = false
                                authViewModel.refreshUserData()
                            }
                            .addOnFailureListener { e ->
                                uploading = false
                                uploadError = e.message
                            }
                    }
                } catch (e: Exception) {
                    uploading = false
                    uploadError = e.message
                }
            }
        }
    }
    var profileImageScale by remember { mutableStateOf(1f) }
    val animatedScale by animateFloatAsState(targetValue = profileImageScale)
    val clipboard = LocalContext.current.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    fun copyToClipboard(label: String, value: String) {
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText(label, value))
        Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Loading user information...", style = MaterialTheme.typography.bodyMedium)
            }
        } else if (user != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Welcome message
                Text("Welcome, ${user!!.name.split(" ").firstOrNull() ?: user!!.name}!", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 8.dp))
                // Profile Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .shadow(12.dp, RoundedCornerShape(32.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFF6F8FB)))),
                    shape = RoundedCornerShape(32.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Animated profile image
                        Box(contentAlignment = Alignment.BottomEnd) {
                            AsyncImage(
                                model = user!!.profilePictureUrl ?: "https://ui-avatars.com/api/?name=${user!!.name}",
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(100.dp)
                                    .clip(CircleShape)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onPress = {
                                                profileImageScale = 0.92f
                                                tryAwaitRelease()
                                                profileImageScale = 1f
                                            },
                                            onTap = { imagePickerLauncher.launch("image/*") }
                                        )
                                    }
                                    .scale(animatedScale),
                                placeholder = painterResource(R.drawable.ic_launcher_foreground)
                            )
                            IconButton(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                modifier = Modifier
                                    .size(32.dp)
                                    .align(Alignment.BottomEnd)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = "Edit Photo", tint = Color.White)
                            }
                        }
                        if (uploading) {
                            Spacer(Modifier.height(8.dp))
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        }
                        if (uploadError != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(uploadError!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(user!!.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Roll: ${user!!.uid}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Batch", fontSize = 12.sp, color = Color.Gray)
                                Text(user!!.batch, fontWeight = FontWeight.SemiBold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Reg No", fontSize = 12.sp, color = Color.Gray)
                                Text(user!!.regNo, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Email", fontSize = 12.sp, color = Color.Gray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user!!.email, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { copyToClipboard("Email", user!!.email) }, modifier = Modifier.size(18.dp)) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Email", tint = Color.Gray)
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Phone", fontSize = 12.sp, color = Color.Gray)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(user!!.phone, fontWeight = FontWeight.SemiBold)
                                    IconButton(onClick = { copyToClipboard("Phone", user!!.phone) }, modifier = Modifier.size(18.dp)) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Phone", tint = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
                // Management Options
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        // Change Password
                        ListItem(
                            headlineContent = { Text("Change Password", fontWeight = FontWeight.Medium) },
                            leadingContent = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingContent = {
                                Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.clickable { navController?.navigate("change_password") ?: onChangePassword() }
                        )
                        Divider()
                        // Dark Mode
                        ListItem(
                            headlineContent = { Text(if (darkMode) "Dark Mode: On" else "Dark Mode: Off", fontWeight = FontWeight.Medium) },
                            leadingContent = {
                                Icon(if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode, contentDescription = null, tint = if (darkMode) Color(0xFF388E3C) else Color.Gray)
                            },
                            trailingContent = {
                                Switch(
                                    checked = darkMode,
                                    onCheckedChange = { onDarkMode() },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF388E3C),
                                        uncheckedThumbColor = Color.Gray
                                    )
                                )
                            }
                        )
                        Divider()
                        // Help & Support
                        ListItem(
                            headlineContent = { Text("Help & Support", fontWeight = FontWeight.Medium) },
                            leadingContent = {
                                Icon(Icons.Default.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            trailingContent = {
                                Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                            },
                            modifier = Modifier.clickable {
                                Toast.makeText(context, "Support: icedepartment@gmail.com", Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                }
                // Logout Button
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = { onLogout?.invoke() },
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Log out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AccountOptionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    ListItem(
        modifier = Modifier
            .clickable { onClick() }
            .fillMaxWidth(),
        leadingContent = {
            Icon(icon, contentDescription = null, tint = iconTint)
        },
        headlineContent = {
            Text(label, style = MaterialTheme.typography.bodyLarge)
        },
        trailingContent = {
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
        }
    )
} 