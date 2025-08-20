package com.example.icedepartment.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.icedepartment.utils.ConnectivityManager

@Composable
fun ConnectivityStatus(
    connectivityManager: ConnectivityManager,
    modifier: Modifier = Modifier
) {
    val isConnected by connectivityManager.isConnected.collectAsState()
    if (isConnected == false) {
        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(
                animationSpec = tween(300),
                initialOffsetY = { -it }
            ) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(
                animationSpec = tween(300),
                targetOffsetY = { -it }
            ) + fadeOut(animationSpec = tween(300))
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(Color.Red.copy(alpha = 0.5f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = "Offline",
                        tint = Color.White,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "আপনি অফলাইন আছেন",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ConnectivityStatusBar(
    connectivityManager: ConnectivityManager,
    modifier: Modifier = Modifier
) {
    val isConnected by connectivityManager.isConnected.collectAsState()
    if (isConnected == true) {
        AnimatedVisibility(
            visible = true,
            enter = slideInVertically(
                animationSpec = tween(300),
                initialOffsetY = { -it }
            ) + fadeIn(animationSpec = tween(300)),
            exit = slideOutVertically(
                animationSpec = tween(300),
                targetOffsetY = { -it }
            ) + fadeOut(animationSpec = tween(300))
        ) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .background(Color.Green.copy(alpha = 0.5f))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "Online",
                        tint = Color.White,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = "ইন্টারনেট সংযোগ সক্রিয়",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
} 