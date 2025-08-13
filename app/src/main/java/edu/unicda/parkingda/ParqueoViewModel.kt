package edu.unicda.parkingda

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

open class ParqueoViewModel : ViewModel() {
    // Lista mutable de espacios de parqueo
    val espacios = mutableStateListOf(
        EspacioParqueo(1, 0.23f, 0.15f, EstadoParqueo.LIBRE),
        EspacioParqueo(2, 0.38f, 0.15f, EstadoParqueo.OCUPADO),
        EspacioParqueo(3, 0.53f, 0.15f, EstadoParqueo.RESERVADO),
        EspacioParqueo(4, 0.67f, 0.15f, EstadoParqueo.LIBRE),
        EspacioParqueo(5, 0.23f, 0.64f, EstadoParqueo.OCUPADO),
        EspacioParqueo(6, 0.38f, 0.64f, EstadoParqueo.RESERVADO),
        EspacioParqueo(7, 0.53f, 0.64f, EstadoParqueo.LIBRE),
        EspacioParqueo(8, 0.67f, 0.64f, EstadoParqueo.OCUPADO),
    )

    fun cambiarEstado(id: Int, nuevoEstado: EstadoParqueo) {
        val idx = espacios.indexOfFirst { it.id == id }
        if (idx != -1) {
            espacios[idx] = espacios[idx].copy(estado = nuevoEstado)
        }
    }
} 