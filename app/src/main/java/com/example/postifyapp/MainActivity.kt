package com.example.postifyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.postifyapp.ui.screens.HomeScreen
import com.example.postifyapp.ui.screens.LoginScreen
import com.example.postifyapp.ui.screens.SignupScreen
import com.example.postifyapp.ui.theme.PostifyAppTheme
import com.example.postifyapp.ui.viewmodel.AuthViewModel
import com.example.postifyapp.ui.viewmodel.PostViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val postViewModel: PostViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        val currentUser = FirebaseAuth.getInstance().currentUser
        val startDestination = if (currentUser != null) "home" else "login"

        setContent {
            PostifyAppTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = startDestination) {
                    composable("login") {
                        LoginScreen(
                            viewModel = authViewModel, // Parameter matched
                            onNavigateToSignup = { navController.navigate("signup") },
                            onLoginSuccess = { navController.navigate("home") { popUpTo("login") { inclusive = true } } }
                        )
                    }
                    composable("signup") {
                        SignupScreen(
                            viewModel = authViewModel, // Parameter matched
                            onNavigateToLogin = { navController.navigate("login") },
                            onSignupSuccess = { navController.navigate("login") { popUpTo("signup") { inclusive = true } } }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            postViewModel = postViewModel,
                            onLogout = {
                                authViewModel.logout()
                                navController.navigate("login") { popUpTo("home") { inclusive = true } }
                            }
                        )
                    }
                }
            }
        }
    }
}