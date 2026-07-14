package com.example.agriculturalloansystem

import android.app.Application
import android.location.Location
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agriculturalloansystem.data.AppDatabase
import com.example.agriculturalloansystem.data.FieldAssessmentEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class FieldOfficerViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.fieldAssessmentDao()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    val savedAssessments: StateFlow<List<FieldAssessmentEntity>> = dao.getAllAssessments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentLocation = mutableStateOf<Location?>(null)
    val currentLocation: State<Location?> = _currentLocation

    private val _isSyncing = mutableStateOf(false)
    val isSyncing: State<Boolean> = _isSyncing

    fun updateLocation(location: Location) {
        _currentLocation.value = location
    }

    fun saveAssessment(
        farmerName: String,
        contact: String,
        idNumber: String,
        location: String,
        guarantorName: String,
        guarantorPhone: String,
        guarantorId: String,
        relationship: String,
        farmSize: String,
        cropType: String,
        photos: List<String>,
        loanId: String = ""
    ) {
        viewModelScope.launch {
            val assessment = FieldAssessmentEntity(
                id = UUID.randomUUID().toString(),
                farmerId = "", // Linking if farmer already exists
                farmerName = farmerName,
                contact = contact,
                farmInfo = "Size: $farmSize, Crops: $cropType",
                latitude = _currentLocation.value?.latitude ?: 0.0,
                longitude = _currentLocation.value?.longitude ?: 0.0,
                imageUrls = photos.joinToString(","),
                officerId = auth.currentUser?.uid ?: "",
                status = "Pending Sync",
                timestamp = System.currentTimeMillis(),
                guarantorName = guarantorName,
                guarantorPhone = guarantorPhone,
                guarantorIdNumber = guarantorId,
                guarantorRelationship = relationship,
                farmSize = farmSize,
                cropType = cropType,
                loanId = loanId
            )
            dao.insert(assessment)
        }
    }

    fun syncAll() {
        viewModelScope.launch {
            _isSyncing.value = true
            val pending = dao.getPendingSync()
            if (pending.isEmpty()) {
                _isSyncing.value = false
                return@launch
            }
            
            var syncedCount = 0
            pending.forEach { assessment ->
                firestore.runBatch { batch ->
                    // Save Assessment
                    batch.set(firestore.collection("assessments").document(assessment.id), assessment)
                    // If it belongs to a loan, mark loan as Assessed
                    if (assessment.loanId.isNotEmpty()) {
                        batch.update(firestore.collection("loans").document(assessment.loanId), "status", "Assessed", "assessmentId", assessment.id)
                    }
                }.addOnSuccessListener {
                    viewModelScope.launch {
                        dao.updateStatus(assessment.id, "Synced")
                        syncedCount++
                        if (syncedCount == pending.size) {
                            _isSyncing.value = false
                        }
                    }
                }.addOnFailureListener {
                    syncedCount++
                    if (syncedCount == pending.size) {
                        _isSyncing.value = false
                    }
                }
            }
        }
    }
}
