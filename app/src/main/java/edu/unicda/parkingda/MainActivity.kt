package edu.unicda.parkingda

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import edu.unicda.parkingda.presentation.ui.theme.ParkingDATheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import edu.unicda.parkingda.domain.entity.TipoUsuario
import edu.unicda.parkingda.presentation.navigation.NavRoutes
import edu.unicda.parkingda.presentation.screens.AdminScreen
import edu.unicda.parkingda.presentation.screens.StartScreen
import edu.unicda.parkingda.presentation.screens.VisitorScreen
import edu.unicda.parkingda.presentation.viewmodel.AuthViewModel
import edu.unicda.parkingda.presentation.viewmodel.ParqueoViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var googleSignInClient: com.google.android.gms.auth.api.signin.GoogleSignInClient? = null
    private var authViewModelInstance: AuthViewModel? = null
    
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        handleGoogleSignInResult(task)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            ParkingDATheme {
                val navController = rememberNavController()
                val authViewModel = viewModel<AuthViewModel>()
                authViewModelInstance = authViewModel // Guardar referencia
                // Usar la misma instancia de ParqueoViewModel en toda la app para sincronización
                val parqueoViewModel: ParqueoViewModel = viewModel()
                val estadoAutenticacion by authViewModel.estadoAutenticacion.collectAsState()
                
                // Inicializar Google Sign-In Client
                LaunchedEffect(Unit) {
                    googleSignInClient = authViewModel.crearGoogleSignInClient(this@MainActivity)
                    Log.d("MainActivity", "GoogleSignInClient inicializado: ${googleSignInClient != null}")
                }
                
                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.Start
                ) {
                    composable(NavRoutes.Start) {
                        StartScreen(
                            onAutenticacionExitosa = { usuario ->
                                Log.d(
                                    "MainActivity",
                                    "Autenticación exitosa: ${usuario.email}, Tipo: ${usuario.tipoUsuario}"
                                )
                                // Redirigir según el tipo de usuario
                                when (usuario.tipoUsuario) {
                                    TipoUsuario.ADMINISTRADOR -> {
                                        navController.navigate(NavRoutes.Admin) {
                                            popUpTo(NavRoutes.Start) { inclusive = true }
                                        }
                                    }

                                    TipoUsuario.ESTUDIANTE -> {
                                        navController.navigate(NavRoutes.Visitor) {
                                            popUpTo(NavRoutes.Start) { inclusive = true }
                                        }
                                    }
                                }
                            },
                            authViewModel = authViewModel,
                            onGoogleSignInClick = {
                                Log.d("MainActivity", "Clic en Google Sign-In")
                                googleSignInClient?.let {
                                    val signInIntent = it.signInIntent
                                    Log.d("MainActivity", "Lanzando intent de Google Sign-In")
                                    googleSignInLauncher.launch(signInIntent)
                                } ?: run {
                                    Log.e("MainActivity", "ERROR: GoogleSignInClient es null")
                                    authViewModel.establecerError("Error de configuración. Reinicia la aplicación.")
                                }
                            }
                        )
                    }
                    composable(NavRoutes.Admin) {
                        val usuarioActual by authViewModel.usuarioActual.collectAsState()
                        AdminScreen(
                            onBack = {
                                authViewModel.cerrarSesion()
                                navController.navigate(NavRoutes.Start) {
                                    popUpTo(NavRoutes.Admin) { inclusive = true }
                                }
                            },
                            viewModel = parqueoViewModel,
                            usuarioActual = usuarioActual
                        )
                    }
                    composable(NavRoutes.Visitor) {
                        val usuarioActual by authViewModel.usuarioActual.collectAsState()
                        VisitorScreen(
                            onBack = {
                                authViewModel.cerrarSesion()
                                navController.navigate(NavRoutes.Start) {
                                    popUpTo(NavRoutes.Visitor) { inclusive = true }
                                }
                            },
                            viewModel = parqueoViewModel,
                            usuarioActual = usuarioActual,
                            onLogout = {authViewModel.cerrarSesion()}
                        )
                    }
                }
            }
        }
    }
    
    private fun handleGoogleSignInResult(task: Task<GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)
            android.util.Log.d("MainActivity", "Resultado de Google Sign-In recibido: ${account?.email}")
            if (account != null && account.idToken != null) {
                // Usar la misma instancia de AuthViewModel
                authViewModelInstance?.let { authViewModel ->
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                        android.util.Log.d("MainActivity", "Iniciando sesión con Firebase...")
                        val result = authViewModel.iniciarSesionConGoogle(account)
                        result.onSuccess { usuario ->
                            android.util.Log.d("MainActivity", "Autenticación exitosa: ${usuario.email}")
                        }.onFailure { error ->
                            android.util.Log.e("MainActivity", "Error en autenticación: ${error.message}", error)
                        }
                    }
                } ?: run {
                    android.util.Log.e("MainActivity", "ERROR: AuthViewModel es null")
                }
            } else {
                android.util.Log.e("MainActivity", "ERROR: Account o idToken es null")
                authViewModelInstance?.establecerError("No se pudo obtener la cuenta de Google")
            }
        } catch (e: ApiException) {
            val errorMessage = when (e.statusCode) {
                com.google.android.gms.common.api.CommonStatusCodes.NETWORK_ERROR -> "Error de conexión. Verifica tu internet."
                com.google.android.gms.common.api.CommonStatusCodes.INTERNAL_ERROR -> "Error interno. Intenta nuevamente."
                12501 -> "Inicio de sesión cancelado"
                10 -> "Error de configuración. Verifica el Web Client ID en Firebase."
                else -> "Error al iniciar sesión: ${e.message ?: "Error desconocido"}"
            }
            android.util.Log.e("MainActivity", "Error en Google Sign-In: ${e.statusCode} - $errorMessage", e)
            authViewModelInstance?.establecerError(errorMessage)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error inesperado en Google Sign-In", e)
            authViewModelInstance?.establecerError("Error inesperado: ${e.message ?: "Error desconocido"}")
        }
    }
}
