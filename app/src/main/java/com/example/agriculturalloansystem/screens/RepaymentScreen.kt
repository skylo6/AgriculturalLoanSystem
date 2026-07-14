package com.example.agriculturalloansystem.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agriculturalloansystem.LoanViewModel
import com.example.agriculturalloansystem.RepaymentViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun RepaymentScreen(
    repaymentViewModel: RepaymentViewModel = viewModel(),
    loanViewModel: LoanViewModel = viewModel()
) {
    val repayments by repaymentViewModel.repayments
    val loans by loanViewModel.loans
    val paymentStatus by repaymentViewModel.paymentStatus
    var showMpesaDialog by remember { mutableStateOf(false) }
    var showBankDialog by remember { mutableStateOf(false) }

    val activeLoans = loans.filter { it.status == "Approved" }
    val totalLoanAmount = activeLoans.sumOf { it.amount }
    val amountPaid = repayments.sumOf { it.amount }
    val remainingBalance = totalLoanAmount - amountPaid

    LaunchedEffect(Unit) {
        repaymentViewModel.fetchRepayments()
        loanViewModel.fetchFarmerLoans()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    "Repayments",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Balance Summary
            item {
                GlassBalanceSummary(totalLoanAmount, amountPaid, remainingBalance)
            }

            // Payment Methods
            item {
                Text("Select Payment Method", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassPaymentMethodCard(
                        title = "M-Pesa",
                        icon = Icons.Default.PhoneAndroid,
                        onClick = { showMpesaDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    GlassPaymentMethodCard(
                        title = "Bank Transfer",
                        icon = Icons.Default.AccountBalance,
                        onClick = { showBankDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Payment History
            item {
                Text("Repayment History", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (repayments.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.1f)
                    ) {
                        Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No history recorded yet.", color = Color.White.copy(alpha = 0.5f))
                        }
                    }
                }
            } else {
                items(repayments) { repayment ->
                    GlassRepaymentItem(repayment)
                }
            }
        }

        if (paymentStatus != null) {
            AlertDialog(
                onDismissRequest = {},
                title = { Text("Processing Payment") },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (paymentStatus != "Payment Successful!" && !paymentStatus!!.startsWith("Payment Failed")) {
                            CircularProgressIndicator(color = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        Text(paymentStatus!!, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                },
                confirmButton = {}
            )
        }
    }

    if (showMpesaDialog) {
        ModernMpesaDialog(
            onDismiss = { showMpesaDialog = false },
            onSubmit = { phone, amount ->
                // Use the approved loan ID if available
                val loanId = loans.firstOrNull { it.status == "Approved" }?.id ?: "unknown"
                repaymentViewModel.simulateMpesaPayment(loanId, amount, phone) {
                    showMpesaDialog = false
                }
            }
        )
    }

    if (showBankDialog) {
        ModernBankDialog(onDismiss = { showBankDialog = false })
    }
}

@Composable
fun GlassBalanceSummary(total: Double, paid: Double, remaining: Double) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF1B5E20).copy(alpha = 0.7f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Outstanding Balance", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Text(
                "KSh ${String.format("%,.0f", remaining)}",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(20.dp))
            Divider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Total Borrowed", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                    Text("KSh ${String.format("%,.0f", total)}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Repaid", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                    Text("KSh ${String.format("%,.0f", paid)}", color = Color(0xFF81C784), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GlassPaymentMethodCard(title: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.15f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun GlassRepaymentItem(repayment: com.example.agriculturalloansystem.Repayment) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "KSh ${String.format("%,.0f", repayment.amount)}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Text(
                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(repayment.timestamp ?: java.util.Date()),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            }
            StatusChipGlass(repayment.method)
        }
    }
}

@Composable
fun ModernMpesaDialog(onDismiss: () -> Unit, onSubmit: (String, Double) -> Unit) {
    var phone by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("M-Pesa Payment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("M-Pesa Phone Number") },
                    placeholder = { Text("0712345678") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount to Repay (KSh)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(phone, amount.toDoubleOrNull() ?: 0.0) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Confirm & Pay")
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
fun ModernBankDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manual Bank Deposit", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.LightGray.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DetailItem("Bank Name", "Agricultural Bank of Kenya")
                        DetailItem("Account Number", "10029384756")
                        DetailItem("Account Name", "Loan Repayments Pool")
                    }
                }
                Text(
                    "Please include your Farmer ID as the payment reference. Balance will reflect within 24 hours.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Dismiss")
            }
        }
    )
}
