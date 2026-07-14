package com.example.agriculturalloansystem

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.agriculturalloansystem.navigation.AppNavGraph
import com.example.agriculturalloansystem.ui.theme.AgriculturalLoanSystemTheme
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Automatically re-create collections if they were deleted
        initializeCollections()

        setContent {
            AgriculturalLoanSystemTheme {
                AppNavGraph()
            }
        }
    }

    private fun initializeCollections() {
        val db = FirebaseFirestore.getInstance()
        val collections = listOf("users", "loans", "repayments", "assessments")
        
        for (collection in collections) {
            db.collection(collection).document("_setup_").set(mapOf("initialized" to true))
                .addOnSuccessListener {
                    Log.d("Setup", "Collection '$collection' successfully initialized.")
                }
                .addOnFailureListener {
                    Log.e("Setup", "Error initializing '$collection': ${it.message}")
                }
        }
    }
}
