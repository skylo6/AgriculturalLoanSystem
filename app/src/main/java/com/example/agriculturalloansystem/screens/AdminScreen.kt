package com.example.agriculturalloansystem.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agriculturalloansystem.AuthViewModel
import com.example.agriculturalloansystem.LoanApplication
import com.example.agriculturalloansystem.LoanViewModel
import com.example.agriculturalloansystem.User
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AdminScreen() {
    val loanViewModel: LoanViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()
    val loans by loanViewModel.loans
    val farmers by authViewModel.farmers
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        loanViewModel.fetchAllLoans()
        authViewModel.fetchFarmers()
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
                            Color.Black.copy(alpha = 0.5f),
                            Color.Black.copy(alpha = 0.3f),
                            Color.Black.copy(alpha = 0.6f)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                AdminTopBar()
            },
            bottomBar = {
                AdminBottomNav(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> AdminHomeTab(loans)
                    1 -> AdminApplicationsTab(loans, loanViewModel)
                    2 -> AdminRiskTab(loans)
                    3 -> AdminFarmersTab(farmers)
                    4 -> AdminReportsTab(loans)
                }
            }
        }
    }
}

@Composable
fun AdminHomeTab(loans: List<LoanApplication>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                "System Overview",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        item {
            AdminSummaryGrid(loans)
        }

        item {
            AnalyticsPlaceholder()
        }

        item {
            Text("Quick Actions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassActionCard("Review All", Icons.Default.RateReview, Modifier.weight(1f))
                GlassActionCard("High Risk", Icons.Default.Warning, Modifier.weight(1f))
                GlassActionCard("Reports", Icons.Default.Assessment, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun AdminSummaryGrid(loans: List<LoanApplication>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassStatCard("Total Apps", loans.size.toString(), Icons.Default.List, Modifier.weight(1f))
            GlassStatCard("Pending", loans.count { it.status == "Pending" }.toString(), Icons.Default.HourglassEmpty, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassStatCard("Approved", loans.count { it.status == "Approved" }.toString(), Icons.Default.CheckCircle, Modifier.weight(1f))
            GlassStatCard("Rejected", loans.count { it.status == "Rejected" }.toString(), Icons.Default.Cancel, Modifier.weight(1f))
        }
    }
}

@Composable
fun GlassStatCard(title: String, value: String, icon: ImageVector, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun AnalyticsPlaceholder() {
    Surface(
        modifier = Modifier.fillMaxWidth().height(180.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(Icons.Default.PieChart, contentDescription = null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
            Text("Loan Distribution Analytics", color = Color.White.copy(alpha = 0.5f), fontSize = 14.sp)
            Text("(Visual Chart Integration Area)", color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp)
        }
    }
}

@Composable
fun GlassActionCard(label: String, icon: ImageVector, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF2E7D32).copy(alpha = 0.6f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Color.White)
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun AdminApplicationsTab(loans: List<LoanApplication>, viewModel: LoanViewModel) {
    var selectedLoan by remember { mutableStateOf<LoanApplication?>(null) }
    var filterByStatus by remember { mutableStateOf("Assessed") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Loan Review Queue", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = filterByStatus == "Assessed",
                onClick = { filterByStatus = "Assessed" },
                label = { Text("Ready Review") }
            )
            FilterChip(
                selected = filterByStatus == "Pending",
                onClick = { filterByStatus = "Pending" },
                label = { Text("Awaiting Assess") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        
        val filteredLoans = loans.filter { it.status == filterByStatus }
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filteredLoans) { loan ->
                GlassApplicationItem(loan, onClick = { selectedLoan = loan })
            }
        }
    }

    selectedLoan?.let { loan ->
        ApplicationDetailsDialog(
            loan = loan,
            onDismiss = { selectedLoan = null },
            onUpdate = { status, comment ->
                viewModel.updateLoanStatus(loan.id, status, comment)
                selectedLoan = null
            }
        )
    }
}

@Composable
fun GlassApplicationItem(loan: LoanApplication, onClick: () -> Unit) {
    // Simulated risk score calculation
    val riskScore = when {
        loan.amount > 50000 -> "High"
        loan.amount > 20000 -> "Medium"
        else -> "Low"
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(loan.farmerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("KSh ${String.format("%,.0f", loan.amount)} • ${loan.purpose}", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Text("Risk: ", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                    Text(
                        riskScore, 
                        color = when(riskScore) {
                            "High" -> Color(0xFFE57373)
                            "Medium" -> Color(0xFFFFB74D)
                            else -> Color(0xFF81C784)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            StatusChipGlassV2(loan.status)
        }
    }
}

@Composable
fun StatusChipGlassV2(status: String) {
    val color = when (status) {
        "Approved" -> Color(0xFF81C784)
        "Rejected" -> Color(0xFFE57373)
        else -> Color(0xFFFFB74D)
    }
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            status,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ApplicationDetailsDialog(loan: LoanApplication, onDismiss: () -> Unit, onUpdate: (String, String) -> Unit) {
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Application", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRowV2("Farmer", loan.farmerName)
                DetailRowV2("Amount", "KSh ${String.format("%,.0f", loan.amount)}")
                DetailRowV2("Purpose", loan.purpose)
                DetailRowV2("Duration", loan.duration)
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Decision Comment") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onUpdate("Approved", comment) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Approve")
                }
                Button(
                    onClick = { onUpdate("Rejected", comment) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reject")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", textAlign = TextAlign.Center)
            }
        }
    )
}

@Composable
fun DetailRowV2(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun AdminRiskTab(loans: List<LoanApplication>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Risk Assessment", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Environmental Risk Factors", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(16.dp))
                    RiskMetric("Soil Health Index", 0.75f, Color(0xFF81C784))
                    RiskMetric("Weather Stability", 0.45f, Color(0xFFFFB74D))
                    RiskMetric("Market Volatility", 0.20f, Color(0xFFE57373))
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1B5E20).copy(alpha = 0.6f)
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFD54F))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("AI Recommendation", color = Color(0xFFA5D6A7), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Recommend approval for 85% of pending applications based on recent soil and weather reports.", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun RiskMetric(label: String, progress: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = color,
            trackColor = Color.White.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun AdminFarmersTab(farmers: List<User>) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredFarmers = farmers.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Farmers Database", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by name...", color = Color.White.copy(alpha = 0.5f)) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) }
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(filteredFarmers) { farmer ->
                GlassFarmerItem(farmer)
            }
        }
    }
}

@Composable
fun GlassFarmerItem(farmer: User) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(farmer.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(farmer.location.ifEmpty { "Location not set" }, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }
            IconButton(onClick = { }) {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun AdminReportsTab(loans: List<LoanApplication>) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Reports & Export", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.15f),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Monthly Disbursement", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Current Month: KSh 1,240,000", color = Color(0xFF81C784), fontSize = 24.sp, fontWeight = FontWeight.Black)
                    Text("Target: KSh 2,000,000", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ReportExportButton("Download PDF Summary", Icons.Default.PictureAsPdf)
                ReportExportButton("Export CSV Data", Icons.Default.TableChart)
                ReportExportButton("Annual Performance Report", Icons.Default.AutoGraph)
            }
        }
    }
}

@Composable
fun ReportExportButton(label: String, icon: ImageVector) {
    Surface(
        onClick = { },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, color = Color.White, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.Download, contentDescription = null, tint = Color.White.copy(alpha = 0.5f))
        }
    }
}

@Composable
fun AdminTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Credit Officer", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
        }
        
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.15f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
        ) {
            IconButton(onClick = { }) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun AdminBottomNav(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(72.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.8f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            AdminBottomNavItem(Icons.Default.Dashboard, "Home", selectedTab == 0) { onTabSelected(0) }
            AdminBottomNavItem(Icons.Default.Assignment, "Apps", selectedTab == 1) { onTabSelected(1) }
            AdminBottomNavItem(Icons.Default.Shield, "Risk", selectedTab == 2) { onTabSelected(2) }
            AdminBottomNavItem(Icons.Default.Groups, "Farmers", selectedTab == 3) { onTabSelected(3) }
            AdminBottomNavItem(Icons.Default.PieChart, "Reports", selectedTab == 4) { onTabSelected(4) }
        }
    }
}

@Composable
fun AdminBottomNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (isSelected) Color(0xFF81C784) else Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(if (isSelected) 28.dp else 24.dp)
            )
            if (isSelected) {
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color(0xFF81C784)))
            }
        }
    }
}
