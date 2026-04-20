package com.pvcc.cuttrack2024

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pvcc.cuttrack2024.data.SessionManager
import com.pvcc.cuttrack2024.data.network.RetrofitClient
import com.pvcc.cuttrack2024.notifications.NotificationHelper
import com.pvcc.cuttrack2024.ui.screens.*
import com.pvcc.cuttrack2024.ui.theme.CUTTRACKTheme
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            getFCMToken()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannel()
        
        askNotificationPermission()

        enableEdgeToEdge()
        setContent {
            CUTTRACKTheme {
                AppNavigation()
            }
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                getFCMToken()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            getFCMToken()
        }
    }

    private fun getFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM_TOKEN", "Fallo al obtener el token de Firebase", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d("FCM_TOKEN", "Token actual: $token")
            
            val sessionManager = SessionManager(this)
            val user = sessionManager.getUser()
            if (user != null) {
                lifecycleScope.launch {
                    try {
                        RetrofitClient.apiService.updateToken(user.id, mapOf("fcm_token" to token))
                        Log.d("FCM_TOKEN", "Token enviado al backend con éxito")
                    } catch (e: Exception) {
                        Log.e("FCM_TOKEN", "Error al enviar token: ${e.message}")
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val sessionManager = SessionManager(context)
    
    val startDestination = if (sessionManager.isLoggedIn()) "dashboard" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }
        composable("register") {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("login")
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable("dashboard") {
            DashboardScreen(
                onNavigateToAddCorte = {
                    navController.navigate("add_corte")
                },
                onNavigateToHistorial = {
                    navController.navigate("historial")
                },
                onNavigateToSettings = {
                    navController.navigate("settings")
                },
                onNavigateToStats = {
                    navController.navigate("stats")
                },
                onLogout = {
                    sessionManager.logout()
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }
        composable("add_corte") {
            AddCorteScreen(
                onBack = { navController.popBackStack() },
                onCorteAdded = {
                    val user = sessionManager.getUser()
                    val freq = user?.frecuencia_corte ?: 30
                    NotificationHelper(context).scheduleNotification(freq)
                    navController.popBackStack()
                }
            )
        }
        composable("historial") {
            HistorialScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("stats") {
            StatisticsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
