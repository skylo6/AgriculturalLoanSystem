package com.example.agriculturalloansystem.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agriculturalloansystem.FieldOfficerViewModel
import com.example.agriculturalloansystem.LoanApplication
import com.example.agriculturalloansystem.LoanViewModel
import com.example.agriculturalloansystem.data.FieldAssessmentEntity

@Composable
fun OfficerScreen() {
    val fieldViewModel: FieldOfficerViewModel = viewModel()
    val loanViewModel: LoanViewModel = viewModel()
    val savedAssessments by fieldViewModel.savedAssessments.collectAsState()
    val pendingLoans by loanViewModel.loans
    val isSyncing by fieldViewModel.isSyncing
    
    var currentScreen by remember { mutableStateOf("dashboard") }
    var selectedLoanForAssessment by remember { mutableStateOf<LoanApplication?>(null) }

    LaunchedEffect(currentScreen) {
        if (currentScreen == "new_assessment") {
            loanViewModel.fetchPendingAssessments()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background Image
        Image(
            painter = painterResource(id = com.example.agriculturalloansystem.R.drawable.tea_leaves_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark Gradient Overlay for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.2f),
                            Color.Black.copy(alpha = 0.5f)
                        )
                    )
                )
        )

        when (currentScreen) {
            "dashboard" -> OfficerDashboard(
                assessments = savedAssessments,
                isSyncing = isSyncing,
                onNewAssessment = { currentScreen = "new_assessment" },
                onViewSaved = { currentScreen = "saved_assessments" },
                onSync = { fieldViewModel.syncAll() }
            )
            "new_assessment" -> PendingLoansList(
                loans = pendingLoans,
                onLoanSelected = { loan ->
                    selectedLoanForAssessment = loan
                    currentScreen = "assessment_form"
                },
                onBack = { currentScreen = "dashboard" }
            )
            "assessment_form" -> NewAssessmentScreen(
                viewModel = fieldViewModel,
                loan = selectedLoanForAssessment,
                onBack = { currentScreen = "new_assessment" }
            )
            "saved_assessments" -> SavedAssessmentsScreen(
                assessments = savedAssessments,
                onBack = { currentScreen = "dashboard" }
            )
        }
    }
}

@Composable
fun PendingLoansList(
    loans: List<LoanApplication>,
    onLoanSelected: (LoanApplication) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White) }
            Text("Pending Assessments", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        if (loans.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No pending loan assessments.", color = Color.White.copy(alpha = 0.6f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(loans) { loan ->
                    Surface(
                        onClick = { onLoanSelected(loan) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(loan.farmerName, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Amount: KSh ${loan.amount}", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                                Text("Purpose: ${loan.purpose}", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OfficerDashboard(
    assessments: List<FieldAssessmentEntity>,
    isSyncing: Boolean,
    onNewAssessment: () -> Unit,
    onViewSaved: () -> Unit,
    onSync: () -> Unit
) {
    val todayAssessments = assessments.size // Simplified
    val pendingSync = assessments.count { it.status == "Pending Sync" }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            "Field Officer Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Total Today", todayAssessments.toString(), Icons.Default.Today, Modifier.weight(1f))
            StatCard("Offline Pending", pendingSync.toString(), Icons.Default.CloudQueue, Modifier.weight(1f))
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardButton("New Assessment", Icons.Default.Add, Color(0xFF2E7D32), onNewAssessment)
            DashboardButton("View Saved Assessments", Icons.Default.History, Color.DarkGray.copy(alpha = 0.8f), onViewSaved)
            
            Button(
                onClick = onSync,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2).copy(alpha = 0.8f)),
                enabled = !isSyncing
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Sync, contentDescription = null)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(if (isSyncing) "Syncing..." else "Sync Data", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun DashboardButton(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Icon(icon, contentDescription = null)
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
