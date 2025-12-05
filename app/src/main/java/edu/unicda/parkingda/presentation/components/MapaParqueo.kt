package edu.unicda.parkingda.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import edu.unicda.parkingda.R
import edu.unicda.parkingda.domain.entity.EspacioParqueo
import edu.unicda.parkingda.domain.entity.EstadoParqueo


@Composable
fun MapaParqueo(
    espacios: List<EspacioParqueo>,
    onEspacioClick: (EspacioParqueo) -> Unit,
    mostrarImagen: Boolean = true
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.5f)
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
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }

        espacios.forEach { espacio ->
            val (backgroundColor, borderColor, textColor) = when (espacio.estado) {
                EstadoParqueo.LIBRE -> Triple(
                    Color(0xFF4CAF50).copy(alpha = 0.9f),
                    Color(0xFF2E7D32),
                    Color.White
                )
                EstadoParqueo.OCUPADO -> Triple(
                    Color(0xFFF44336).copy(alpha = 0.9f),
                    Color(0xFFC62828),
                    Color.White
                )
                EstadoParqueo.RESERVADO -> Triple(
                    Color(0xFFFFC107).copy(alpha = 0.9f),
                    Color(0xFFF57C00),
                    Color.Black
                )
            }
            
            var isPressed by remember { mutableStateOf(false) }
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.9f else 1f,
                animationSpec = tween(100),
                label = "scale"
            )
            
            val offsetXDp = with(density) { (espacio.x * ancho).toDp() }
            val offsetYDp = with(density) { (espacio.y * alto).toDp() }
            
            Card(
                modifier = Modifier
                    .offset(
                        x = offsetXDp - 24.dp,
                        y = offsetYDp - 24.dp
                    )
                    .size(48.dp)
                    .scale(scale)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape
                    )
                    .clickable { 
                        isPressed = true
                        onEspacioClick(espacio)
                    },
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = backgroundColor
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 2.dp,
                            color = borderColor,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = espacio.id.toString(),
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun PreviewMapaParqueo() {

    val espaciosDePrueba = listOf(
        EspacioParqueo(id = 1, x = 0.2f, y = 0.2f, estado = EstadoParqueo.LIBRE),
        EspacioParqueo(id = 2, x = 0.5f, y = 0.5f, estado = EstadoParqueo.OCUPADO),
        EspacioParqueo(id = 3, x = 0.8f, y = 0.8f, estado = EstadoParqueo.RESERVADO)
    )


    MapaParqueo(
        espacios = espaciosDePrueba,
        onEspacioClick = { espacio ->
            println("Click en espacio ${espacio.id}")
        },

        mostrarImagen = true
    )
}


