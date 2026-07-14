package com.example.agriculturalloansystem.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import androidx.navigation.compose.composable
import com.example.agriculturalloansystem.AuthViewModel
import com.example.agriculturalloansystem.screens.*

@Composable
fun AppNavGraph() {

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(navController, authViewModel)
        }

        composable("register") {
            RegisterScreen(navController, authViewModel)
        }

        composable("forgot_password") {
            ForgotPasswordScreen(navController, authViewModel)
        }

        composable("home") {
            HomeScreen(navController, authViewModel)
        }

        composable("farmer") {
            FarmerScreen(navController, authViewModel)
        }

        composable("officer") {
            OfficerScreen()
        }

        composable("field_officer") {
            OfficerScreen()
        }

        composable("credit_officer") {
            AdminScreen()
        }

        composable("admin") {
            AdminScreen()
        }
    }
}

