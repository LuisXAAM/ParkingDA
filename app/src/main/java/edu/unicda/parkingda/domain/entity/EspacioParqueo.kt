package edu.unicda.parkingda.domain.entity

enum class EstadoParqueo {
    LIBRE, OCUPADO, RESERVADO
}

data class EspacioParqueo(
    val id: Int,
    val x: Float, // posición X relativa (0.0 a 1.0)
    val y: Float, // posición Y relativa (0.0 a 1.0)
    val estado: EstadoParqueo,
    val reservadoPor: String? = null, // Nombre del usuario que reservó
    val reservadoPorEmail: String? = null, // Email del usuario que reservó
    val reservadoPorUid: String? = null // UID del usuario que reservó
)


