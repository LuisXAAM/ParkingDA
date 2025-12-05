package edu.unicda.parkingda.presentation.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import edu.unicda.parkingda.domain.entity.TipoUsuario
import edu.unicda.parkingda.domain.entity.Usuario
import edu.unicda.parkingda.domain.entity.EspacioParqueo
import edu.unicda.parkingda.domain.entity.EstadoParqueo
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

open class ParqueoViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val COLLECTION_ESPACIOS = "espacios"

    // Lista mutable de espacios de parqueo
    val espacios = mutableStateListOf<EspacioParqueo>()

    private var listenerRegistration: ListenerRegistration? = null

    init {
        // Configurar Firestore para persistencia offline
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                .build()
            db.firestoreSettings = settings
        } catch (e: Exception) {
            Log.w("ParqueoViewModel", "No se pudo configurar persistencia de Firestore: ${e.message}")
        }

        // Cargar espacios desde Firestore y escuchar cambios en tiempo real
        cargarEspaciosDesdeFirestore()
        escucharCambiosEnTiempoReal()
    }

    /**
     * Carga los espacios desde Firestore. Si no existen, crea los espacios iniciales.
     */

    private fun cargarEspaciosDesdeFirestore() {
        viewModelScope.launch {
            try {
                val snapshot = db.collection(COLLECTION_ESPACIOS).get().await()

                if (snapshot.isEmpty) {
                    // No hay espacios en Firestore, crear los iniciales
                    crearEspaciosIniciales()
                } else {
                    // Cargar espacios desde Firestore
                    val espaciosCargados = snapshot.documents.mapNotNull { document ->
                        try {
                            val id = document.getLong("id")?.toInt() ?: document.id.toInt()
                            val x = document.getDouble("x")?.toFloat() ?: 0f
                            val y = document.getDouble("y")?.toFloat() ?: 0f
                            val estadoStr = document.getString("estado") ?: EstadoParqueo.LIBRE.name
                            val estado = EstadoParqueo.valueOf(estadoStr)
                            val reservadoPor = document.getString("reservadoPor")
                            val reservadoPorEmail = document.getString("reservadoPorEmail")
                            val reservadoPorUid = document.getString("reservadoPorUid")
                            EspacioParqueo(
                                id = id,
                                x = x,
                                y = y,
                                estado = estado,
                                reservadoPor = reservadoPor,
                                reservadoPorEmail = reservadoPorEmail,
                                reservadoPorUid = reservadoPorUid
                            )
                        } catch (e: Exception) {
                            Log.e("ParqueoViewModel", "Error al parsear documento ${document.id}: ${e.message}")
                            null
                        }
                    }.sortedBy { it.id }

                    espacios.clear()
                    espacios.addAll(espaciosCargados)
                    Log.d("ParqueoViewModel", "Espacios cargados desde Firestore: ${espacios.size}")
                }
            } catch (e: Exception) {
                Log.e("ParqueoViewModel", "Error al cargar espacios desde Firestore: ${e.message}", e)
                // Si hay error, usar espacios por defecto
                crearEspaciosPorDefecto()
            }
        }
    }

    /**
     * Escucha cambios en tiempo real desde Firestore
     */
    private fun escucharCambiosEnTiempoReal() {
        listenerRegistration = db.collection(COLLECTION_ESPACIOS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("ParqueoViewModel", "Error en listener de Firestore: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val espaciosActualizados = snapshot.documents.mapNotNull { document ->
                        try {
                            val id = document.getLong("id")?.toInt() ?: document.id.toInt()
                            val x = document.getDouble("x")?.toFloat() ?: 0f
                            val y = document.getDouble("y")?.toFloat() ?: 0f
                            val estadoStr = document.getString("estado") ?: EstadoParqueo.LIBRE.name
                            val estado = EstadoParqueo.valueOf(estadoStr)
                            val reservadoPor = document.getString("reservadoPor")
                            val reservadoPorEmail = document.getString("reservadoPorEmail")
                            val reservadoPorUid = document.getString("reservadoPorUid")
                            EspacioParqueo(
                                id = id,
                                x = x,
                                y = y,
                                estado = estado,
                                reservadoPor = reservadoPor,
                                reservadoPorEmail = reservadoPorEmail,
                                reservadoPorUid = reservadoPorUid
                            )
                        } catch (e: Exception) {
                            Log.e("ParqueoViewModel", "Error al parsear documento ${document.id}: ${e.message}")
                            null
                        }
                    }.sortedBy { it.id }

                    // Actualizar la lista manteniendo el orden
                    espacios.clear()
                    espacios.addAll(espaciosActualizados)
                    Log.d("ParqueoViewModel", "Espacios actualizados desde Firestore: ${espacios.size}")
                }
            }
    }

    /**
     * Crea los espacios iniciales en Firestore
     */

    private fun crearEspaciosIniciales() {
        viewModelScope.launch {
            val espaciosIniciales = listOf(
                EspacioParqueo(1, 0.21f, 0.17f, EstadoParqueo.LIBRE),
                EspacioParqueo(2, 0.36f, 0.17f, EstadoParqueo.OCUPADO),
                EspacioParqueo(3, 0.51f, 0.17f, EstadoParqueo.RESERVADO),
                EspacioParqueo(4, 0.65f, 0.17f, EstadoParqueo.LIBRE),
                EspacioParqueo(5, 0.21f, 0.66f, EstadoParqueo.OCUPADO),
                EspacioParqueo(6, 0.36f, 0.66f, EstadoParqueo.RESERVADO),
                EspacioParqueo(7, 0.51f, 0.66f, EstadoParqueo.LIBRE),
                EspacioParqueo(8, 0.65f, 0.70f, EstadoParqueo.OCUPADO),
            )

            espaciosIniciales.forEach { espacio ->
                try {
                    db.collection(COLLECTION_ESPACIOS).document(espacio.id.toString())
                        .set(
                            mapOf(
                                "id" to espacio.id,
                                "x" to espacio.x.toDouble(),
                                "y" to espacio.y.toDouble(),
                                "estado" to espacio.estado.name
                            )
                        )
                        .await()
                } catch (e: Exception) {
                    Log.e("ParqueoViewModel", "Error al crear espacio inicial ${espacio.id}: ${e.message}")
                }
            }

            // Agregar a la lista local
            espacios.clear()
            espacios.addAll(espaciosIniciales)
            Log.d("ParqueoViewModel", "Espacios iniciales creados en Firestore")
        }
    }

    /**
     * Crea espacios por defecto solo en memoria (si Firestore falla)
     */
    private fun crearEspaciosPorDefecto() {
        val espaciosPorDefecto = listOf(
            EspacioParqueo(1, 0.28f, 0.23f, EstadoParqueo.LIBRE),
            EspacioParqueo(2, 0.43f, 0.23f, EstadoParqueo.OCUPADO),
            EspacioParqueo(3, 0.58f, 0.23f, EstadoParqueo.RESERVADO),
            EspacioParqueo(4, 0.72f, 0.23f, EstadoParqueo.LIBRE),
            EspacioParqueo(5, 0.28f, 0.72f, EstadoParqueo.OCUPADO),
            EspacioParqueo(6, 0.43f, 0.72f, EstadoParqueo.RESERVADO),
            EspacioParqueo(7, 0.58f, 0.72f, EstadoParqueo.LIBRE),
            EspacioParqueo(8, 0.72f, 0.72f, EstadoParqueo.OCUPADO),
        )
        espacios.clear()
        espacios.addAll(espaciosPorDefecto)
    }

    /**
     * Verifica si un usuario ya tiene un espacio reservado
     * @param usuarioActual Usuario a verificar
     * @return El espacio reservado por el usuario, o null si no tiene ninguno
     */
    fun obtenerEspacioReservadoPorUsuario(usuarioActual: Usuario?): EspacioParqueo? {
        if (usuarioActual == null) return null
        return espacios.firstOrNull {
            it.estado == EstadoParqueo.RESERVADO &&
            it.reservadoPorUid == usuarioActual.uid
        }
    }

    /**
     * Cambia el estado de un espacio y lo guarda en Firestore
     * @param id ID del espacio
     * @param nuevoEstado Nuevo estado del espacio
     * @param usuarioActual Usuario que realiza el cambio (opcional, requerido solo para reservas)
     * @return Resultado de la operación: Success si se cambió, Failure con mensaje si hay error
     */
    fun cambiarEstado(id: Int, nuevoEstado: EstadoParqueo, usuarioActual: Usuario? = null) {
        // Verificar si el usuario ya tiene un espacio reservado (solo para administradores)
        if (nuevoEstado == EstadoParqueo.RESERVADO && usuarioActual != null && usuarioActual.tipoUsuario == TipoUsuario.ADMINISTRADOR) {
            val espacioReservadoExistente = obtenerEspacioReservadoPorUsuario(usuarioActual)
            if (espacioReservadoExistente != null && espacioReservadoExistente.id != id) {
                // El usuario ya tiene otro espacio reservado - no permitir la reserva
                Log.w("ParqueoViewModel", "Usuario ${usuarioActual.email} ya tiene el espacio #${espacioReservadoExistente.id} reservado")
                return // Salir sin hacer cambios
            }
        }

        val idx = espacios.indexOfFirst { it.id == id }
        if (idx != -1) {
            val espacioAnterior = espacios[idx]

            // Si se está reservando, guardar información del usuario
            // Si se libera u ocupa, limpiar la información de reserva
            val nuevoEspacio = when (nuevoEstado) {
                EstadoParqueo.RESERVADO -> {
                    if (usuarioActual != null) {
                        espacioAnterior.copy(
                            estado = nuevoEstado,
                            reservadoPor = usuarioActual.nombre ?: usuarioActual.email,
                            reservadoPorEmail = usuarioActual.email,
                            reservadoPorUid = usuarioActual.uid
                        )
                    } else {
                        espacioAnterior.copy(estado = nuevoEstado)
                    }
                }
                else -> {
                    // Limpiar información de reserva cuando se libera u ocupa
                    espacioAnterior.copy(
                        estado = nuevoEstado,
                        reservadoPor = null,
                        reservadoPorEmail = null,
                        reservadoPorUid = null
                    )
                }
            }

            // Actualización optimista (actualizar UI inmediatamente)
            espacios[idx] = nuevoEspacio

            // Guardar en Firestore
            viewModelScope.launch {
                try {
                    // Agregar información de reserva si corresponde
                    if (nuevoEstado == EstadoParqueo.RESERVADO && usuarioActual != null) {
                        // Si se reserva, actualizar estado e información del usuario
                        db.collection(COLLECTION_ESPACIOS).document(id.toString())
                            .update(
                                mapOf(
                                    "estado" to nuevoEstado.name,
                                    "reservadoPor" to (usuarioActual.nombre ?: usuarioActual.email),
                                    "reservadoPorEmail" to usuarioActual.email,
                                    "reservadoPorUid" to usuarioActual.uid
                                )
                            )
                            .await()
                    } else {
                        // Si se libera u ocupa, actualizar estado y eliminar información de reserva
                        db.collection(COLLECTION_ESPACIOS).document(id.toString())
                            .update(
                                mapOf(
                                    "estado" to nuevoEstado.name,
                                    "reservadoPor" to FieldValue.delete(),
                                    "reservadoPorEmail" to FieldValue.delete(),
                                    "reservadoPorUid" to FieldValue.delete()
                                )
                            )
                            .await()
                    }
                    Log.d("ParqueoViewModel", "Estado del espacio $id actualizado en Firestore: ${nuevoEstado.name}")
                } catch (e: Exception) {
                    Log.e("ParqueoViewModel", "Error al actualizar estado en Firestore: ${e.message}", e)
                    // Revertir cambio optimista si falla
                    espacios[idx] = espacioAnterior
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Detener el listener cuando el ViewModel se destruye
        listenerRegistration?.remove()
    }
}