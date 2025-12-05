package edu.unicda.parkingda.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.unicda.parkingda.presentation.viewmodel.AuthViewModel
import edu.unicda.parkingda.presentation.viewmodel.EstadoAutenticacion
import edu.unicda.parkingda.R
import edu.unicda.parkingda.domain.entity.Usuario
import edu.unicda.parkingda.presentation.ui.theme.bluepowder
import edu.unicda.parkingda.presentation.ui.theme.blueuni
import edu.unicda.parkingda.presentation.ui.theme.reduni

@Composable
fun StartScreen(
    onAutenticacionExitosa: (Usuario) -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    onGoogleSignInClick: () -> Unit
) {
    val estadoAutenticacion by authViewModel.estadoAutenticacion.collectAsState()
    
    // Redirigir automáticamente cuando el usuario se autentique
    LaunchedEffect(estadoAutenticacion) {
        when (val estado = estadoAutenticacion) {
            is EstadoAutenticacion.Autenticado -> {
                onAutenticacionExitosa(estado.usuario)
            }
            else -> {}
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bluepowder,
                        Color.White,
                        bluepowder.copy(alpha = 0.3f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo de la universidad
            Image(
                painter = painterResource(id = R.drawable.logo_unicda),
                contentDescription = "Logo UNICDA",
                modifier = Modifier
                    .size(200.dp)
                    .padding(bottom = 24.dp)
            )
            
            // Título mejorado
            Text(
                text = "Sistema de Parqueo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = reduni,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = "UNICDA",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = blueuni,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 48.dp)
            )
            
            // Mostrar estado de carga o error
            when (val estado = estadoAutenticacion) {
                is EstadoAutenticacion.Cargando -> {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(16.dp),
                        color = blueuni
                    )
                    Text(
                        text = "Iniciando sesión...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = blueuni,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
                is EstadoAutenticacion.Error -> {
                    Text(
                        text = estado.mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF44336),
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                else -> {}
            }
            
            // Botón de Google Sign-In
            if (estadoAutenticacion !is EstadoAutenticacion.Cargando) {
                Card(
                    onClick = {
                        onGoogleSignInClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icono de Google (puedes usar un drawable personalizado o un emoji)
                        Text(
                            text = "G",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4285F4),
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Text(
                            text = "Iniciar sesión con Google",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1C1C1C)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Start Screen Preview")
@Composable
fun PreviewStartScreen() {
    StartScreen(
        onAutenticacionExitosa = {},
        onGoogleSignInClick = {}
    )
}


