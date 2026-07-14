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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.agriculturalloansystem.AuthViewModel
import com.example.agriculturalloansystem.LoanApplication
import com.example.agriculturalloansystem.LoanViewModel
import com.example.agriculturalloansystem.User
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun FarmerScreen(navController: NavController, authViewModel: AuthViewModel) {
    val loanViewModel: LoanViewModel = viewModel()
    val loans by loanViewModel.loans
    val user = authViewModel.currentUser.value
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(user?.uid) {
        if (user != null) {
            loanViewModel.fetchFarmerLoans()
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
        
        // Semi-transparent overlay to improve readability (Glassmorphism effect start)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.1f)
                        )
                    )
                )
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                FarmerTopBar(userName = user?.name ?: "Farmer")
            },
            bottomBar = {
                FarmerBottomNav(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> HomeDashboard(loans, user)
                    1 -> LoansScreen(loanViewModel)
                    2 -> RepaymentScreen()
                    3 -> ProfileScreen()
                }
            }
        }
    }
}

@Composable
fun HomeDashboard(loans: List<LoanApplication>, user: User?) {
    val activeLoan = loans.firstOrNull { it.status == "Approved" }
    
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Summary Cards Grid
        item {
            ModernSummaryGrid(loans)
        }

        // Quick Actions
        item {
            GlassQuickActions()
        }

        // Agriculture Insights
        item {
            AgricultureInsightsSection()
        }

        // Recent Activity
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Recent Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        items(loans.take(3)) { loan ->
            GlassLoanItem(loan)
        }
    }
}

@Composable
fun ModernSummaryGrid(loans: List<LoanApplication>) {
    val activeLoanBalance = loans.filter { it.status == "Approved" }.sumOf { it.amount }
    
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassSummaryCard(
                title = "Active Loan Balance",
                value = "KSh ${String.format("%,.0f", activeLoanBalance)}",
                subtitle = "Next Pay: 12 Oct",
                icon = Icons.Default.Payments,
                modifier = Modifier.weight(1.1f)
            )
            GlassSummaryCard(
                title = "Soil Acidity",
                value = "6.5 pH",
                subtitle = "Optimal Range",
                icon = Icons.Default.Eco,
                modifier = Modifier.weight(0.9f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassSummaryCard(
                title = "Soil Moisture",
                value = "42%",
                subtitle = "Well Watered",
                icon = Icons.Default.WaterDrop,
                modifier = Modifier.weight(1f)
            )
            GlassSummaryCard(
                title = "Last Rainfall",
                value = "12mm",
                subtitle = "2 days ago",
                icon = Icons.Default.Cloud,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun GlassSummaryCard(title: String, value: String, subtitle: String, icon: ImageVector, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(subtitle, color = Color(0xFF81C784), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GlassQuickActions() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Quick Actions", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                QuickActionItemV2(Icons.Default.Add, "Apply Loan")
                QuickActionItemV2(Icons.Default.History, "Payments")
                QuickActionItemV2(Icons.Default.Person, "Profile")
            }
        }
    }
}

@Composable
fun QuickActionItemV2(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(50.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2E7D32).copy(alpha = 0.8f)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.padding(12.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AgricultureInsightsSection() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF1B5E20).copy(alpha = 0.6f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Smart Farming Tip", color = Color(0xFFA5D6A7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    "High moisture levels detected. Consider delaying irrigation for 24 hours.",
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun GlassLoanItem(loan: LoanApplication) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Agriculture, contentDescription = null, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(loan.purpose, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("KSh ${String.format("%,.0f", loan.amount)}", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }
            StatusChipGlass(loan.status)
        }
    }
}

@Composable
fun StatusChipGlass(status: String) {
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
fun FarmerTopBar(userName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Welcome,", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Text(
                userName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.15f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
        ) {
            IconButton(onClick = { }) {
                Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
            }
        }
    }
}

@Composable
fun FarmerBottomNav(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(72.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Black.copy(alpha = 0.8f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Default.Home, "Home", selectedTab == 0) { onTabSelected(0) }
            BottomNavItem(Icons.Default.Description, "Loans", selectedTab == 1) { onTabSelected(1) }
            BottomNavItem(Icons.Default.Payment, "Repayment", selectedTab == 2) { onTabSelected(2) }
            BottomNavItem(Icons.Default.Person, "Profile", selectedTab == 3) { onTabSelected(3) }
        }
    }
}

@Composable
fun BottomNavItem(icon: ImageVector, label: String, isSelected: Boolean, onClick: () -> Unit) {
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
