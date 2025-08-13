package edu.unicda.parkingda

import androidx.compose.ui.graphics.Color

enum class EstadoParqueo {
    LIBRE, OCUPADO, RESERVADO
}

data class EspacioParqueo(
    val id: Int,
    val x: Float, // posición X relativa (0.0 a 1.0)
    val y: Float, // posición Y relativa (0.0 a 1.0)
    val estado: EstadoParqueo
) 