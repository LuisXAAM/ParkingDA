package edu.unicda.parkingda

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity

@Composable
fun MapaParqueo(
    espacios: List<EspacioParqueo>,
    onEspacioClick: (EspacioParqueo) -> Unit,
    mostrarImagen: Boolean = true // Nuevo parámetro opcional
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.5f) // Ajusta según tu imagen
    ) {
        val ancho = constraints.maxWidth.toFloat()
        val alto = constraints.maxHeight.toFloat()
        val density = LocalDensity.current

        if (mostrarImagen) {
            Image(
                painter = painterResource(id = R.drawable.plano_parqueo),
                contentDescription = "Mapa del parqueo",
                modifier = Modifier.fillMaxSize()
            )
        }

        espacios.forEach { espacio ->
            val color = when (espacio.estado) {
                EstadoParqueo.LIBRE -> Color.Green
                EstadoParqueo.OCUPADO -> Color.Red
                EstadoParqueo.RESERVADO -> Color.Yellow
            }
            val offsetXDp = with(density) { (espacio.x * ancho).toDp() }
            val offsetYDp = with(density) { (espacio.y * alto).toDp() }
            Box(
                modifier = Modifier
                    .offset(
                        x = offsetXDp,
                        y = offsetYDp
                    )
                    .size(32.dp)
                    .clickable { onEspacioClick(espacio) },
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Text(
                    text = espacio.id.toString(),
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }
    }
} 