
package com.example.recordatoriosapp.data

import com.example.recordatoriosapp.data.local.RecordatorioDao
import com.example.recordatoriosapp.data.mapper.toDomain
import com.example.recordatoriosapp.data.mapper.toEntity
import com.example.recordatoriosapp.data.remote.SesionActiva
import com.example.recordatoriosapp.model.Recordatorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.delay
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecordatorioRepositoryRoom(
    private val dao: RecordatorioDao
) : RecordatorioRepository {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private val sincronizador = SincronizadorRecordatorios(dao)

    private val mutexSincronizacion = Mutex()

    private val _estadoSincronizacion =
        MutableStateFlow<EstadoSincronizacion>(
            EstadoSincronizacion.SinComprobar
        )

    val estadoSincronizacion = _estadoSincronizacion.asStateFlow()

    init {
        scope.launch {
            SesionActiva.sesion.collect { sesion ->
                if (sesion != null) {
                    solicitarSincronizacion()
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observarRecordatorios(): Flow<List<Recordatorio>> {
        return SesionActiva.sesion.flatMapLatest { sesion ->
            if (sesion == null) {
                flowOf(emptyList())
            } else {
                dao.observarDelUsuario(sesion.usuarioId)
                    .map { entidades ->
                        entidades.map { entidad ->
                            entidad.toDomain()
                        }
                    }
            }
        }
    }

    override suspend fun obtenerRecordatorios(): List<Recordatorio> {
        return observarRecordatorios().first()
    }

    override suspend fun guardarRecordatorio(
        recordatorio: Recordatorio
    ) {
        val sesion = SesionActiva.sesion.value
            ?: throw IllegalStateException(
                "Es necesario iniciar sesión."
            )

        dao.insertar(
            recordatorio.toEntity(
                pendienteSincronizacion = true,
                usuarioId = sesion.usuarioId
            ).copy(
                estadoSincronizacion = "PENDIENTE_CREAR",
                versionLocal = 1L,
                eliminado = false
            )
        )

        solicitarSincronizacion()
    }

    override suspend fun actualizarRecordatorio(
        recordatorio: Recordatorio
    ) {
        val sesion = SesionActiva.sesion.value
            ?: throw IllegalStateException(
                "Es necesario iniciar sesión."
            )

        val entidad = recordatorio.toEntity(
            usuarioId = sesion.usuarioId
        )

        val modificados = dao.actualizarLocal(
            id = entidad.id,
            usuarioId = sesion.usuarioId,
            titulo = entidad.titulo,
            descripcion = entidad.descripcion,
            categoria = entidad.categoria,
            prioridad = entidad.prioridad,
            estado = entidad.estado,
            fechaAviso = entidad.fechaAviso,
            ubicacion = entidad.ubicacion
        )

        if (modificados == 0) {
            throw IllegalArgumentException(
                "El recordatorio no existe o no pertenece al usuario."
            )
        }

        solicitarSincronizacion()
    }

    override suspend fun eliminarRecordatorio(id: String) {
        val sesion = SesionActiva.sesion.value
            ?: throw IllegalStateException(
                "Es necesario iniciar sesión."
            )

        val modificados = dao.marcarEliminado(
            id = id,
            usuarioId = sesion.usuarioId
        )

        if (modificados == 0) {
            throw IllegalArgumentException(
                "El recordatorio no existe o no pertenece al usuario."
            )
        }

        solicitarSincronizacion()
    }



    fun solicitarSincronizacion() {
        scope.launch {
            mutexSincronizacion.withLock {
                val usuarioId = SesionActiva.sesion.value?.usuarioId

                if (usuarioId == null) {
                    _estadoSincronizacion.value =
                        EstadoSincronizacion.SinComprobar
                    return@withLock
                }

                _estadoSincronizacion.value =
                    EstadoSincronizacion.Sincronizando

                for (intento in 1..3) {
                    try {
                        sincronizador.sincronizar(usuarioId)

                        _estadoSincronizacion.value =
                            EstadoSincronizacion.Pendiente(
                                "Sincronización finalizada."
                            )
                        return@withLock

                    } catch (e: CancellationException) {
                        throw e

                    } catch (e: Exception) {
                        if (SesionActiva.sesion.value?.usuarioId != usuarioId) {
                            _estadoSincronizacion.value =
                                EstadoSincronizacion.SinComprobar
                            return@withLock
                        }

                        if (intento == 3) {
                            _estadoSincronizacion.value =
                                EstadoSincronizacion.Error(
                                    "No se pudo sincronizar. " +
                                            "Los cambios siguen guardados."
                                )
                            return@withLock
                        }

                        delay(2000L * intento)
                    }
                }
            }
        }
    }
}