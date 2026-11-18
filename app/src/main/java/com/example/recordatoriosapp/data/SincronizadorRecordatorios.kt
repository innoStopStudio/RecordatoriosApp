
package com.example.recordatoriosapp.data

import com.example.recordatoriosapp.data.local.RecordatorioDao
import com.example.recordatoriosapp.data.local.RecordatorioEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SincronizadorRecordatorios(
    private val dao: RecordatorioDao
) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun sincronizar(usuarioId: String) {
        comprobarUsuario(usuarioId)
        enviarPendientes(usuarioId)
        descargarRemotos(usuarioId)
    }

    private fun comprobarUsuario(usuarioId: String) {
        check(auth.currentUser?.uid == usuarioId) {
            "La sesión cambió durante la sincronización."
        }
    }

    private fun coleccion(usuarioId: String) =
        firestore.collection("users")
            .document(usuarioId)
            .collection("reminders")

    private suspend fun enviarPendientes(usuarioId: String) {
        val pendientes = dao.obtenerPendientesDelUsuario(usuarioId)

        for (entidad in pendientes) {
            comprobarUsuario(usuarioId)

            val documento = coleccion(usuarioId).document(entidad.id)

            when (entidad.estadoSincronizacion) {
                "PENDIENTE_CREAR",
                "PENDIENTE_ACTUALIZAR" -> {
                    documento.set(entidad.aFirestore()).await()

                    comprobarUsuario(usuarioId)

                    dao.confirmarSincronizacion(
                        id = entidad.id,
                        usuarioId = usuarioId,
                        version = entidad.versionLocal,
                        estadoEsperado = entidad.estadoSincronizacion
                    )
                }

                "PENDIENTE_ELIMINAR" -> {
                    documento.delete().await()

                    comprobarUsuario(usuarioId)

                    dao.confirmarEliminacion(
                        id = entidad.id,
                        usuarioId = usuarioId,
                        version = entidad.versionLocal
                    )
                }
            }
        }
    }

    private suspend fun descargarRemotos(usuarioId: String) {
        comprobarUsuario(usuarioId)

        val documentos = coleccion(usuarioId).get().await()

        comprobarUsuario(usuarioId)

        for (documento in documentos.documents) {
            comprobarUsuario(usuarioId)

            val datos = documento.data ?: continue

            val entidad = RecordatorioEntity(
                id = documento.id,
                titulo = datos["titulo"] as? String ?: continue,
                descripcion = datos["descripcion"] as? String,
                categoria = datos["categoria"] as? String ?: "",
                prioridad = datos["prioridad"] as? String ?: "",
                estado = datos["estado"] as? String ?: "",
                fechaAviso = datos["fechaAviso"] as? String,
                ubicacion = datos["ubicacion"] as? String,
                pendienteSincronizacion = false,
                usuarioId = usuarioId,
                estadoSincronizacion = "SINCRONIZADO",
                versionLocal = 1L,
                eliminado = false
            )

            dao.incorporarDesdeRemoto(entidad)
        }
    }

    private fun RecordatorioEntity.aFirestore(): Map<String, Any?> =
        mapOf(
            "titulo" to titulo,
            "descripcion" to descripcion,
            "categoria" to categoria,
            "prioridad" to prioridad,
            "estado" to estado,
            "fechaAviso" to fechaAviso,
            "ubicacion" to ubicacion
        )
}