package com.example.agriculturalloansystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.agriculturalloansystem.FieldAssessment
import java.util.Date

@Entity(tableName = "field_assessments")
data class FieldAssessmentEntity(
    @PrimaryKey val id: String,
    val farmerId: String,
    val farmerName: String,
    val contact: String,
    val farmInfo: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrls: String, // Comma separated for simplicity in Room
    val officerId: String,
    val status: String,
    val timestamp: Long,
    // Guarantor Details
    val guarantorName: String = "",
    val guarantorPhone: String = "",
    val guarantorIdNumber: String = "",
    val guarantorRelationship: String = "",
    // More Farm Details
    val farmSize: String = "",
    val cropType: String = "",
    val loanId: String = ""
)

fun FieldAssessmentEntity.toDomain() = FieldAssessment(
    id = id,
    farmerId = farmerId,
    farmerName = farmerName,
    contact = contact,
    farmInfo = farmInfo,
    latitude = latitude,
    longitude = longitude,
    imageUrls = imageUrls.split(",").filter { it.isNotEmpty() },
    officerId = officerId,
    status = status,
    timestamp = Date(timestamp)
)
