package com.example.projekakhir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projekakhir.presentation.auth.login.LoginScreen
import com.example.projekakhir.presentation.auth.register.RegisterScreen
import com.example.projekakhir.presentation.home.HomeScreen
import com.example.projekakhir.presentation.onboarding.OnBoardingScreen
import com.example.projekakhir.presentation.profile.ProfileScreen
import com.example.projekakhir.presentation.splash.SplashScreen
import com.example.projekakhir.presentation.transaction.add.AddTransactionScreen
import com.example.projekakhir.presentation.transaction.detail.TransactionDetailScreen
import com.example.projekakhir.presentation.wallet.WalletScreen
import com.example.projekakhir.ui.theme.ProjekAkhirTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ProjekAkhirTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {

                        composable("splash") {
                            SplashScreen(
                                onNavigateToOnboarding = {
                                    navController.navigate("onboarding") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("onboarding") {
                            OnBoardingScreen(
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("onboarding") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                }
                            )
                        }

                        composable("login") {
                            LoginScreen(
                                onNavigateToHomePage = {
                                    navController.navigate("home") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                onNavigateToLogin = {
                                    navController.navigate("login") {
                                        popUpTo("register") { inclusive = true }
                                    }
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("home") {
                            HomeScreen(
                                onNavigateToWallet = {
                                    navController.navigate("wallet")
                                },
                                onNavigateToProfile = {
                                    navController.navigate("profile")
                                },
                                onNavigateToAddTransaction = {
                                    navController.navigate("add_transaction")
                                }
                            )
                        }

                        composable("wallet") {
                            WalletScreen(
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onNavigateToProfile = {
                                    navController.navigate("profile")
                                },
                                onNavigateToAddTransaction = {
                                    navController.navigate("add_transaction")
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToDetailTransaction = { transactionId ->
                                    navController.navigate("detail_transaction/$transactionId")
                                }
                            )
                        }

                        composable("add_transaction") {
                            AddTransactionScreen(
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToWallet = {
                                    navController.navigate("wallet") {
                                        popUpTo("wallet") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("detail_transaction/{transactionId}") { backStackEntry ->
                            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
                            TransactionDetailScreen(
                                transactionId = transactionId,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("profile") {
                            ProfileScreen(
                                onNavigateToHome = {
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                onNavigateToWallet = {
                                    navController.navigate("wallet")
                                },
                                onNavigateToAddTransaction = {
                                    navController.navigate("add_transaction")
                                },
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
}