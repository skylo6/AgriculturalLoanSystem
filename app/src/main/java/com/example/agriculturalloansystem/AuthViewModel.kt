package com.example.agriculturalloansystem

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.State

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private val _currentUser = mutableStateOf<User?>(null)
    val currentUser: State<User?> = _currentUser

    private val _farmers = mutableStateOf<List<User>>(emptyList())
    val farmers: State<List<User>> = _farmers

    fun fetchFarmers() {
        db.collection("users")
            .whereEqualTo("role", "farmer")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("AuthViewModel", "Fetch farmers error: ${error.message}", error)
                    return@addSnapshotListener
                }
                _farmers.value = value?.toObjects(User::class.java) ?: emptyList()
            }
    }

    fun register(name: String, email: String, password: String, role: String, onSuccess: () -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: ""
                val user = User(uid, name, email, role)
                db.collection("users").document(uid).set(user)
                    .addOnSuccessListener {
                        _isLoading.value = false
                        onSuccess()
                    }
                    .addOnFailureListener {
                        Log.e("AuthViewModel", "Firestore register error: ${it.message}", it)
                        _isLoading.value = false
                        _errorMessage.value = it.message
                    }
            }
            .addOnFailureListener {
                Log.e("AuthViewModel", "Auth register error: ${it.message}", it)
                _isLoading.value = false
                _errorMessage.value = it.message
            }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isEmpty() || password.isEmpty()) {
            _errorMessage.value = "Email and Password cannot be empty"
            return
        }
        _isLoading.value = true
        _errorMessage.value = null
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: ""
                db.collection("users").document(uid).get()
                    .addOnSuccessListener { document ->
                        val user = document.toObject(User::class.java)
                        if (user != null) {
                            _currentUser.value = user
                            _isLoading.value = false
                            onSuccess()
                        } else {
                            Log.e("AuthViewModel", "Login error: User data not found in database for UID: $uid")
                            _isLoading.value = false
                            _errorMessage.value = "User data not found in database"
                        }
                    }
                    .addOnFailureListener {
                        Log.e("AuthViewModel", "Firestore fetch user error: ${it.message}", it)
                        _isLoading.value = false
                        _errorMessage.value = "Failed to fetch user data: ${it.message}"
                    }
            }
            .addOnFailureListener {
                Log.e("AuthViewModel", "Auth login error: ${it.message}", it)
                _isLoading.value = false
                _errorMessage.value = "Login failed: ${it.message}"
            }
    }

    fun resetPassword(email: String, onSuccess: () -> Unit) {
        _isLoading.value = true
        _errorMessage.value = null
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                _isLoading.value = false
                onSuccess()
            }
            .addOnFailureListener {
                _isLoading.value = false
                _errorMessage.value = it.message
            }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
