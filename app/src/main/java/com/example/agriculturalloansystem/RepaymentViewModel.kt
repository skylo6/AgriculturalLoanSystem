package com.example.agriculturalloansystem

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RepaymentViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _repayments = mutableStateOf<List<Repayment>>(emptyList())
    val repayments: State<List<Repayment>> = _repayments

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _paymentStatus = mutableStateOf<String?>(null)
    val paymentStatus: State<String?> = _paymentStatus

    fun fetchRepayments() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("repayments")
            .whereEqualTo("farmerId", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { value, _ ->
                _repayments.value = value?.toObjects(Repayment::class.java) ?: emptyList()
            }
    }

    fun simulateMpesaPayment(loanId: String, amount: Double, phoneNumber: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _paymentStatus.value = "Initiating STK Push..."
            delay(2000)
            _paymentStatus.value = "STK Push Sent. Please enter your PIN on your phone."
            delay(3000)
            _paymentStatus.value = "Processing Payment..."
            delay(2000)
            
            val uid = auth.currentUser?.uid ?: return@launch
            val id = db.collection("repayments").document().id
            val repayment = Repayment(id, loanId, uid, amount, "M-Pesa", phoneNumber)
            
            db.collection("repayments").document(id).set(repayment)
                .addOnSuccessListener {
                    _isLoading.value = false
                    _paymentStatus.value = "Payment Successful!"
                    viewModelScope.launch {
                        delay(2000)
                        _paymentStatus.value = null
                        onSuccess()
                    }
                }
                .addOnFailureListener {
                    _isLoading.value = false
                    _paymentStatus.value = "Payment Failed: ${it.message}"
                }
        }
    }

    fun makeRepayment(loanId: String, amount: Double, method: String, phoneNumber: String = "", onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        val id = db.collection("repayments").document().id
        val repayment = Repayment(id, loanId, uid, amount, method, phoneNumber)

        _isLoading.value = true
        db.collection("repayments").document(id).set(repayment)
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess()
            }
    }
}
