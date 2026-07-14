package com.example.agriculturalloansystem.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agriculturalloansystem.LoanApplication
import com.example.agriculturalloansystem.LoanViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LoansScreen(viewModel: LoanViewModel = viewModel()) {
    val loans by viewModel.loans
    var showApplyDialog by remember { mutableStateOf(false) }
    var selectedLoan by remember { mutableStateOf<LoanApplication?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchFarmerLoans()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                "My Loan Applications",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (loans.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No loan applications found.", color = Color.White.copy(alpha = 0.6f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(loans) { loan ->
                        GlassLoanItemV2(loan = loan, onClick = { selectedLoan = loan })
                    }
                }
            }
            
            Button(
                onClick = { showApplyDialog = true },
                modifier = Modifier.fillMaxWidth().height(56.dp).padding(top = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Apply for New Loan", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showApplyDialog) {
        ModernLoanApplyDialog(
            onDismiss = { showApplyDialog = false },
            onSubmit = { amount, purpose, farmSize, cropType ->
                // Note: Simplified logic, usually you'd include these in the model
                viewModel.applyForLoan(amount, "$purpose - $farmSize Acres ($cropType)", "12 Months") {
                    showApplyDialog = false
                }
            }
        )
    }

    selectedLoan?.let { loan ->
        GlassLoanDetailsDialog(loan = loan, onDismiss = { selectedLoan = null })
    }
}

@Composable
fun GlassLoanItemV2(loan: LoanApplication, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "KSh ${String.format("%,.0f", loan.amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(text = loan.purpose, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                Text(
                    text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(loan.timestamp ?: java.util.Date()),
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }
            StatusChipGlass(loan.status)
        }
    }
}

@Composable
fun ModernLoanApplyDialog(onDismiss: () -> Unit, onSubmit: (Double, String, String, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var farmSize by remember { mutableStateOf("") }
    var cropType by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Loan Application", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Loan Amount (KSh)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                var expanded by remember { mutableStateOf(false) }
                val purposes = listOf("Seeds", "Fertilizer", "Equipment", "Labor", "Irrigation")
                
                Box {
                    OutlinedTextField(
                        value = purpose,
                        onValueChange = { },
                        label = { Text("Purpose") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                    )
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        purposes.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    purpose = p
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = farmSize,
                    onValueChange = { farmSize = it },
                    label = { Text("Farm Size (Acres)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = cropType,
                    onValueChange = { cropType = it },
                    label = { Text("Crop Type") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount.toDoubleOrNull() ?: 0.0, purpose, farmSize, cropType) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Application")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

@Composable
fun GlassLoanDetailsDialog(loan: LoanApplication, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Application Summary", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailItem("Reference ID", "#${loan.id.take(8).uppercase()}")
                DetailItem("Requested Amount", "KSh ${String.format("%,.0f", loan.amount)}")
                DetailItem("Application Status", loan.status)
                DetailItem("Purpose & Farm Details", loan.purpose)
                DetailItem("Duration", loan.duration)
                if (loan.status == "Rejected") {
                    DetailItem("Reason", loan.officerComment.ifEmpty { "N/A" })
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Close")
            }
        }
    )
}

@Composable
fun DetailItem(label: String, value: String) {
    Column {
        Text(label, color = Color.Gray, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Medium, fontSize = 15.sp)
    }
}
