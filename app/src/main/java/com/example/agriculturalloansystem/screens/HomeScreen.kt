package com.example.agriculturalloansystem.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.agriculturalloansystem.AuthViewModel

@Composable
fun HomeScreen(navController: NavController, authViewModel: AuthViewModel) {
    val user = authViewModel.currentUser.value

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome, ${user?.name ?: "User"}!", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Email: ${user?.email ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
        Text("Role: ${user?.role ?: "N/A"}", style = MaterialTheme.typography.bodyLarge)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = {
            when(user?.role) {
                "farmer" -> navController.navigate("farmer")
                "officer" -> navController.navigate("officer")
                "admin" -> navController.navigate("admin")
            }
        }) {
            Text("Go to Dashboard")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(onClick = {
            navController.navigate("login") {
                popUpTo("login") { inclusive = true }
            }
        }) {
            Text("Logout")
        }
    }
}
