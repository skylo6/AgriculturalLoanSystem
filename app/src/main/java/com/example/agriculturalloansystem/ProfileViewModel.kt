package com.example.agriculturalloansystem

import android.net.Uri
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _currentUser = mutableStateOf<User?>(null)
    val currentUser: State<User?> = _currentUser

    init {
        fetchProfile()
    }

    fun fetchProfile() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                _currentUser.value = document.toObject(User::class.java)
            }
    }

    fun updateProfile(user: User, onSuccess: () -> Unit) {
        _isLoading.value = true
        db.collection("users").document(user.uid).set(user)
            .addOnSuccessListener {
                _isLoading.value = false
                _currentUser.value = user
                onSuccess()
            }
            .addOnFailureListener {
                _isLoading.value = false
            }
    }

    fun uploadImage(uri: Uri, path: String, onSuccess: (String) -> Unit) {
        _isLoading.value = true
        val ref = storage.reference.child("profiles/${auth.currentUser?.uid}/$path/${UUID.randomUUID()}")
        ref.putFile(uri)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { downloadUri ->
                    _isLoading.value = false
                    onSuccess(downloadUri.toString())
                }
            }
            .addOnFailureListener {
                _isLoading.value = false
            }
    }
}
