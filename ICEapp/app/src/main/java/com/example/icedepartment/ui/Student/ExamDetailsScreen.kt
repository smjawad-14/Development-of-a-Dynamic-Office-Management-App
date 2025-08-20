package com.example.icedepartment.ui.Student

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExamDetailsScreen(
    modifier: Modifier = Modifier
) {
    val examData = remember {
        listOf(
            ExamItem(
                subject = "Data Structures",
                examType = "Mid Term",
                date = "15 Dec 2024",
                time = "10:00 AM - 12:00 PM",
                room = "Room 301",
                duration = "2 hours",
                totalMarks = 50,
                status = ExamStatus.UPCOMING
            ),
            ExamItem(
                subject = "Computer Networks",
                examType = "Final Term",
                date = "20 Dec 2024",
                time = "2:00 PM - 4:00 PM",
                room = "Room 302",
                duration = "2 hours",
                totalMarks = 100,
                status = ExamStatus.UPCOMING
            ),
            ExamItem(
                subject = "Database Systems",
                examType = "Mid Term",
                date = "10 Dec 2024",
                time = "10:00 AM - 12:00 PM",
                room = "Room 303",
                duration = "2 hours",
                totalMarks = 50,
                status = ExamStatus.COMPLETED
            ),
            ExamItem(
                subject = "Software Engineering",
                examType = "Final Term",
                date = "25 Dec 2024",
                time = "2:00 PM - 4:00 PM",
                room = "Room 301",
                duration = "2 hours",
                totalMarks = 100,
                status = ExamStatus.UPCOMING
            ),
            ExamItem(
                subject = "Operating Systems",
                examType = "Mid Term",
                date = "5 Dec 2024",
                time = "10:00 AM - 12:00 PM",
                room = "Room 302",
                duration = "2 hours",
                totalMarks = 50,
                status = ExamStatus.COMPLETED
            )
        )
    }
    
    var selectedFilter by remember { mutableStateOf(ExamFilter.ALL) }
    
    val filteredExams = when (selectedFilter) {
        ExamFilter.ALL -> examData
        ExamFilter.UPCOMING -> examData.filter { it.status == ExamStatus.UPCOMING }
        ExamFilter.COMPLETED -> examData.filter { it.status == ExamStatus.COMPLETED }
    }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Filter chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ExamFilter.values()) { filter ->
                FilterChip(
                    filter = filter,
                    isSelected = selectedFilter == filter,
                    onClick = { selectedFilter = filter }
                )
            }
        }
        
        // Exam list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredExams) { exam ->
                ExamCard(examItem = exam)
            }
        }
    }
}

@Composable
fun FilterChip(
    filter: ExamFilter,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary 
                           else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        )
    ) {
        Text(
            text = filter.displayName,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary 
                   else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ExamCard(
    examItem: ExamItem
) {
    val statusColor = when (examItem.status) {
        ExamStatus.UPCOMING -> Color(0xFFFF9800) // Orange
        ExamStatus.COMPLETED -> Color(0xFF4CAF50) // Green
    }
    
    val statusText = when (examItem.status) {
        ExamStatus.UPCOMING -> "Upcoming"
        ExamStatus.COMPLETED -> "Completed"
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = examItem.examType,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = statusColor)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = examItem.subject,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Date and Time
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = examItem.date,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = examItem.time,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Room and Duration
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = examItem.room,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = examItem.duration,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Total Marks
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Assignment,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Total Marks: ${examItem.totalMarks}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

data class ExamItem(
    val subject: String,
    val examType: String,
    val date: String,
    val time: String,
    val room: String,
    val duration: String,
    val totalMarks: Int,
    val status: ExamStatus
)

enum class ExamStatus {
    UPCOMING,
    COMPLETED
}

enum class ExamFilter(val displayName: String) {
    ALL("All"),
    UPCOMING("Upcoming"),
    COMPLETED("Completed")
} 