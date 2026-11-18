
package com.example.recordatoriosapp

import com.example.recordatoriosapp.data.RecordatorioRepository
import com.example.recordatoriosapp.model.Recordatorio
import com.example.recordatoriosapp.presentation.CreacionViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreacionViewModelTest {

    private val repositorioSimulado = object : RecordatorioRepository {
        override fun observarRecordatorios(): Flow<List<Recordatorio>> =
            flowOf(emptyList())

        override suspend fun obtenerRecordatorios(): List<Recordatorio> =
            emptyList()

        override suspend fun guardarRecordatorio(recordatorio: Recordatorio) {}

        override suspend fun actualizarRecordatorio(recordatorio: Recordatorio) {}

        override suspend fun eliminarRecordatorio(id: String) {}
    }

    @Test
    fun tituloVacio_impideGuardar() {
        val viewModel = CreacionViewModel(repositorioSimulado)

        assertFalse(viewModel.uiState.value.formularioValido)

        viewModel.guardar()

        assertFalse(viewModel.uiState.value.guardadoExitoso)
    }

    @Test
    fun tituloValido_habilitaFormulario() {
        val viewModel = CreacionViewModel(repositorioSimulado)

        viewModel.cambiarTitulo("Revisar equipo")

        assertTrue(viewModel.uiState.value.formularioValido)
    }
}