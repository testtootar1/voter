package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.VoterHubViewModel
import com.example.ui.VoterHubViewModelFactory
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MainAppScreen
import com.example.ui.screens.OtpScreen
import com.example.ui.screens.TokenScreen
import com.example.ui.screens.VoterProfileScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialise local Room database and repository
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(database.appDao())

        // 2. Setup standard architecture ViewModel provider
        val factory = VoterHubViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[VoterHubViewModel::class.java]

        setContent {
            val settings by viewModel.settings.collectAsState()

            // Bind global theme state directly to Room DB settings
            MyApplicationTheme(darkTheme = settings.isDarkMode) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {
                    // Route 1: Secure Login Screen
                    composable("login") {
                        LoginScreen(
                            onNavigateToOtp = { phone ->
                                viewModel.requestOtp(phone)
                                navController.navigate("otp/${phone}")
                            }
                        )
                    }

                    // Route 2: 6-digit OTP Verification
                    composable(
                        route = "otp/{phone}",
                        arguments = listOf(navArgument("phone") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val phone = backStackEntry.arguments?.getString("phone") ?: ""
                        OtpScreen(
                            phoneNumber = phone,
                            onVerifyOtp = { code ->
                                val success = viewModel.verifyOtp(code)
                                if (success) {
                                    navController.navigate("app") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                                success
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Route 3: Main Constituency Dashboard (with 6 bottom tabs)
                    composable("app") {
                        MainAppScreen(
                            viewModel = viewModel,
                            onNavigateToProfile = { voterId ->
                                navController.navigate("profile/$voterId")
                            },
                            onNavigateToToken = { voterId ->
                                navController.navigate("token/$voterId")
                            },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("app") { inclusive = true }
                                }
                            }
                        )
                    }

                    // Route 4: Voter Profile Detailed View
                    composable(
                        route = "profile/{voterId}",
                        arguments = listOf(navArgument("voterId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val voterId = backStackEntry.arguments?.getInt("voterId") ?: 0
                        VoterProfileScreen(
                            voterId = voterId,
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onNavigateToToken = { id ->
                                navController.navigate("token/$id")
                            }
                        )
                    }

                    // Route 5: Credit-Card sized Printing Token View
                    composable(
                        route = "token/{voterId}",
                        arguments = listOf(navArgument("voterId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val voterId = backStackEntry.arguments?.getInt("voterId") ?: 0
                        TokenScreen(
                            voterId = voterId,
                            viewModel = viewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
