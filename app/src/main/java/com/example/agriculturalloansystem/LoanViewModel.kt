package com.example.agriculturalloansystem

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import androidx.compose.runtime.State

class LoanViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _loans = mutableStateOf<List<LoanApplication>>(emptyList())
    val loans: State<List<LoanApplication>> = _loans

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    fun applyForLoan(amount: Double, purpose: String, duration: String, onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        val name = auth.currentUser?.displayName ?: "Farmer"
        val id = db.collection("loans").document().id
        val loan = LoanApplication(
            id = id,
            farmerId = uid,
            farmerName = name,
            amount = amount,
            purpose = purpose,
            duration = duration,
            status = "Pending"
        )
        
        _isLoading.value = true
        db.collection("loans").document(id).set(loan)
            .addOnSuccessListener { 
                _isLoading.value = false
                onSuccess() 
            }
            .addOnFailureListener {
                _isLoading.value = false
                Log.e("LoanViewModel", "Apply loan error: ${it.message}")
            }
    }

    fun fetchFarmerLoans() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("loans")
            .whereEqualTo("farmerId", uid)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("LoanViewModel", "Fetch farmer loans error: ${error.message}")
                    return@addSnapshotListener
                }
                val fetchedLoans = value?.toObjects(LoanApplication::class.java) ?: emptyList()
                _loans.value = fetchedLoans.sortedByDescending { it.timestamp }
            }
    }

    fun fetchPendingAssessments() {
        db.collection("loans")
            .whereEqualTo("status", "Pending")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("LoanViewModel", "Fetch pending assessments error: ${error.message}")
                    return@addSnapshotListener
                }
                _loans.value = value?.toObjects(LoanApplication::class.java) ?: emptyList()
            }
    }

    fun fetchAssessedLoans() {
        db.collection("loans")
            .whereEqualTo("status", "Assessed")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("LoanViewModel", "Fetch assessed loans error: ${error.message}")
                    return@addSnapshotListener
                }
                _loans.value = value?.toObjects(LoanApplication::class.java) ?: emptyList()
            }
    }

    fun fetchAllLoans() {
        db.collection("loans")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("LoanViewModel", "Fetch all loans error: ${error.message}")
                    return@addSnapshotListener
                }
                val fetchedLoans = value?.toObjects(LoanApplication::class.java) ?: emptyList()
                _loans.value = fetchedLoans.sortedByDescending { it.timestamp }
            }
    }

    fun updateLoanStatus(loanId: String, status: String, comment: String) {
        db.collection("loans").document(loanId)
            .update("status", status, "officerComment", comment)
    }

    fun submitAssessment(loanId: String, assessment: FieldAssessment, onSuccess: () -> Unit) {
        val id = db.collection("assessments").document().id
        val finalAssessment = assessment.copy(id = id, officerId = auth.currentUser?.uid ?: "")
        
        _isLoading.value = true
        db.runBatch { batch ->
            batch.set(db.collection("assessments").document(id), finalAssessment)
            batch.update(db.collection("loans").document(loanId), "status", "Assessed", "assessmentId", id)
        }.addOnSuccessListener {
            _isLoading.value = false
            onSuccess()
        }.addOnFailureListener {
            _isLoading.value = false
            Log.e("LoanViewModel", "Submit assessment error: ${it.message}")
        }
    }
}
