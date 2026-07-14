package com.example.agriculturalloansystem.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agriculturalloansystem.data.FieldAssessmentEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedAssessmentsScreen(assessments: List<FieldAssessmentEntity>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
            Text("Saved Assessments", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        if (assessments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No saved assessments found.", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(assessments) { assessment ->
                    AssessmentListItem(assessment)
                }
            }
        }
    }
}

@Composable
fun AssessmentListItem(assessment: FieldAssessmentEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(assessment.farmerName, fontWeight = FontWeight.Bold)
                Text(
                    SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault()).format(Date(assessment.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Text(assessment.farmInfo, style = MaterialTheme.typography.bodySmall)
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = if (assessment.status == "Synced") Icons.Default.CloudDone else Icons.Default.CloudQueue,
                    contentDescription = null,
                    tint = if (assessment.status == "Synced") Color(0xFF2E7D32) else Color(0xFF1976D2)
                )
                Text(
                    assessment.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (assessment.status == "Synced") Color(0xFF2E7D32) else Color(0xFF1976D2)
                )
            }
        }
    }
}
