package com.example.agriculturalloansystem

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "farmer", // farmer, field_officer, credit_officer
    val contact: String = "",
    val idNumber: String = "",
    val location: String = "",
    val profileImageUrl: String = "",
    val idFrontUrl: String = "",
    val idBackUrl: String = "",
    val bankName: String = "",
    val accountNumber: String = "",
    val accountHolderName: String = ""
)

data class LoanApplication(
    val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val amount: Double = 0.0,
    val purpose: String = "",
    val duration: String = "",
    val status: String = "Pending", // Pending, Approved, Rejected
    val officerComment: String = "",
    @ServerTimestamp val timestamp: Date? = null,
    val assessmentId: String? = null
)

data class Repayment(
    val id: String = "",
    val loanId: String = "",
    val farmerId: String = "",
    val amount: Double = 0.0,
    val method: String = "M-Pesa", // M-Pesa, Bank
    val phoneNumber: String = "",
    @ServerTimestamp val timestamp: Date? = null
)

data class FieldAssessment(
    val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val contact: String = "",
    val farmInfo: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageUrls: List<String> = emptyList(),
    val officerId: String = "",
    val status: String = "Submitted", // Pending Sync, Submitted
    @ServerTimestamp val timestamp: Date? = null
)
