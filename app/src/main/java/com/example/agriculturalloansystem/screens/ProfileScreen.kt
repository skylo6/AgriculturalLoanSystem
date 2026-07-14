package com.example.agriculturalloansystem.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.agriculturalloansystem.ProfileViewModel
import com.example.agriculturalloansystem.User

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    val user by viewModel.currentUser
    var isEditing by remember { mutableStateOf(false) }

    if (user == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    var name by remember(user) { mutableStateOf(user?.name ?: "") }
    var contact by remember(user) { mutableStateOf(user?.contact ?: "") }
    var idNumber by remember(user) { mutableStateOf(user?.idNumber ?: "") }
    var location by remember(user) { mutableStateOf(user?.location ?: "") }
    var bankName by remember(user) { mutableStateOf(user?.bankName ?: "") }
    var accountNumber by remember(user) { mutableStateOf(user?.accountNumber ?: "") }
    var accountHolderName by remember(user) { mutableStateOf(user?.accountHolderName ?: "") }

    val imageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            viewModel.uploadImage(it, "profile") { url ->
                val updatedUser = user?.copy(profileImageUrl = url)
                if (updatedUser != null) viewModel.updateProfile(updatedUser) {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    "Farmer Profile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Profile Header Glass
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painter = if (!user?.profileImageUrl.isNullOrEmpty()) {
                                    rememberAsyncImagePainter(user?.profileImageUrl)
                                } else {
                                    rememberAsyncImagePainter("https://via.placeholder.com/150")
                                },
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .clickable { imageLauncher.launch("image/*") },
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = Color(0xFF2E7D32),
                                contentColor = Color.White,
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.padding(8.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = user?.name ?: "", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = "Farmer ID: #${user?.uid?.take(6)?.uppercase()}", color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                        
                        Button(
                            onClick = { 
                                if (isEditing) {
                                    val updatedUser = user?.copy(
                                        name = name,
                                        contact = contact,
                                        idNumber = idNumber,
                                        location = location,
                                        bankName = bankName,
                                        accountNumber = accountNumber,
                                        accountHolderName = accountHolderName
                                    )
                                    if (updatedUser != null) viewModel.updateProfile(updatedUser) { isEditing = false }
                                } else {
                                    isEditing = true
                                }
                            },
                            modifier = Modifier.padding(top = 20.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (isEditing) Color(0xFF2E7D32) else Color.White.copy(alpha = 0.2f))
                        ) {
                            if (viewModel.isLoading.value) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(if (isEditing) Icons.Default.Save else Icons.Default.Edit, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isEditing) "Save Changes" else "Edit Profile", color = Color.White)
                            }
                        }
                    }
                }
            }

            // Glass Sections
            item {
                GlassProfileSection("Personal Information") {
                    ProfileFieldGlass("Full Name", name, isEditing) { name = it }
                    ProfileFieldGlass("Phone Number", contact, isEditing) { contact = it }
                    ProfileFieldGlass("National ID Number", idNumber, isEditing) { idNumber = it }
                    ProfileFieldGlass("Farm Location", location, isEditing) { location = it }
                }
            }

            item {
                GlassProfileSection("Verification Documents") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        DocUploadBoxGlass("ID Front View", user?.idFrontUrl, Modifier.weight(1f)) { uri ->
                            viewModel.uploadImage(uri, "docs") { url ->
                                user?.copy(idFrontUrl = url)?.let { viewModel.updateProfile(it) {} }
                            }
                        }
                        DocUploadBoxGlass("ID Back View", user?.idBackUrl, Modifier.weight(1f)) { uri ->
                            viewModel.uploadImage(uri, "docs") { url ->
                                user?.copy(idBackUrl = url)?.let { viewModel.updateProfile(it) {} }
                            }
                        }
                    }
                }
            }

            item {
                GlassProfileSection("Disbursement Bank Details") {
                    ProfileFieldGlass("Bank Name", bankName, isEditing) { bankName = it }
                    ProfileFieldGlass("Account Number", accountNumber, isEditing) { accountNumber = it }
                    ProfileFieldGlass("Account Holder Name", accountHolderName, isEditing) { accountHolderName = it }
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun GlassProfileSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF81C784), fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun ProfileFieldGlass(label: String, value: String, isEditing: Boolean, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
        if (isEditing) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp, color = Color.White),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF81C784),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp)
            )
        } else {
            Text(
                if (value.isEmpty()) "Not Provided" else value,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Color.White
            )
        }
    }
}

@Composable
fun DocUploadBoxGlass(label: String, imageUrl: String?, modifier: Modifier, onUpload: (Uri) -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { onUpload(it) }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clickable { launcher.launch("image/*") },
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (!imageUrl.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(imageUrl),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White.copy(alpha = 0.4f))
                        Text("Tap to Upload", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                    }
                }
            }
        }
        Text(label, modifier = Modifier.padding(top = 8.dp), fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
    }
}
