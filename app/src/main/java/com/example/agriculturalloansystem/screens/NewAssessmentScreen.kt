package com.example.agriculturalloansystem.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.example.agriculturalloansystem.FieldOfficerViewModel
import com.example.agriculturalloansystem.LoanApplication
import java.io.File
import java.util.Objects
import java.util.UUID

@Composable
fun NewAssessmentScreen(
    viewModel: FieldOfficerViewModel,
    loan: LoanApplication? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var farmerName by remember { mutableStateOf(loan?.farmerName ?: "") }
    var phone by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    
    var guarantorName by remember { mutableStateOf("") }
    var guarantorPhone by remember { mutableStateOf("") }
    var guarantorId by remember { mutableStateOf("") }
    var relationship by remember { mutableStateOf("") }
    
    var farmSize by remember { mutableStateOf("") }
    var cropType by remember { mutableStateOf("") }
    
    val currentLocation by viewModel.currentLocation
    val capturedPhotos = remember { mutableStateListOf<String>() }

    val photoFile = remember {
        File(context.cacheDir, "temp_photo_${UUID.randomUUID()}.jpg")
    }
    val photoUri = remember {
        FileProvider.getUriForFile(
            Objects.requireNonNull(context),
            "com.example.agriculturalloansystem.fileprovider",
            photoFile
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                capturedPhotos.add(photoUri.toString())
            }
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                cameraLauncher.launch(photoUri)
            }
        }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = null) }
                Text("New Assessment", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
        }

        item { SectionTitle("Farmer Information") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = farmerName, onValueChange = { farmerName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = idNumber, onValueChange = { idNumber = it }, label = { Text("ID Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Farm Location") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item { SectionTitle("Guarantor Details") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = guarantorName, onValueChange = { guarantorName = it }, label = { Text("Guarantor Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = guarantorPhone, onValueChange = { guarantorPhone = it }, label = { Text("Guarantor Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = guarantorId, onValueChange = { guarantorId = it }, label = { Text("Guarantor ID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = relationship, onValueChange = { relationship = it }, label = { Text("Relationship") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item { SectionTitle("Farm Details") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = farmSize, onValueChange = { farmSize = it }, label = { Text("Farm Size (Acres)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cropType, onValueChange = { cropType = it }, label = { Text("Crop Type") }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        item { SectionTitle("Photo & GPS") }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                when (PackageManager.PERMISSION_GRANTED) {
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) -> {
                                        cameraLauncher.launch(photoUri)
                                    }
                                    else -> {
                                        permissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Take Photo")
                        }
                        Button(onClick = { 
                            // Simulate GPS capture
                            val mockLoc = android.location.Location("mock").apply {
                                latitude = -1.286389
                                longitude = 36.817223
                            }
                            viewModel.updateLocation(mockLoc)
                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)) {
                            Icon(Icons.Default.MyLocation, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("GPS")
                        }
                    }

                    if (currentLocation != null) {
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Coordinates Captured: ${currentLocation?.latitude}, ${currentLocation?.longitude}", fontSize = 11.sp, color = Color.Black)
                            }
                        }
                    }

                    // Photo Thumbnails
                    if (capturedPhotos.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            capturedPhotos.forEach { uri ->
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.LightGray)
                                ) {
                                    Image(
                                        painter = rememberAsyncImagePainter(uri),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.LightGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    viewModel.saveAssessment(
                        farmerName, phone, idNumber, location,
                        guarantorName, guarantorPhone, guarantorId, relationship,
                        farmSize, cropType, capturedPhotos.toList(),
                        loanId = loan?.id ?: ""
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text("Save Assessment Offline", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), modifier = Modifier.padding(top = 8.dp))
}
