package com.example.registercourse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.registercourse.navigation.Screen
import com.example.registercourse.ui.screen.RegistrationScreen
import com.example.registercourse.ui.screen.VerificationScreen
import com.example.registercourse.ui.theme.RegisterCourseTheme
import com.example.registercourse.ui.viewmodel.RegistrationViewModel
import com.example.registercourse.ui.viewmodel.VerificationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RegisterCourseTheme {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = Screen.Registration.route
                ) {
                    composable(Screen.Registration.route) {
                        RegistrationScreen(
                            viewModel = viewModel(),
                            onNavigateToVerification = {
                                navController.navigate(Screen.Verification.route) {
                                    popUpTo(Screen.Registration.route) { inclusive = false }
                                }
                            }
                        )
                    }
                    
                    composable(Screen.Verification.route) {
                        VerificationScreen(
                            viewModel = viewModel(),
                            onNavigateToRegistration = {
                                navController.navigate(Screen.Registration.route) {
                                    popUpTo(Screen.Verification.route) { inclusive = false }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
