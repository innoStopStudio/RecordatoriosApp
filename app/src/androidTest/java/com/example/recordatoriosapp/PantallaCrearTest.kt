
package com.example.recordatoriosapp

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recordatoriosapp.data.RecordatorioRepository
import com.example.recordatoriosapp.model.Recordatorio
import com.example.recordatoriosapp.presentation.CreacionViewModel
import com.example.recordatoriosapp.presentation.PantallaCrear
import com.example.recordatoriosapp.ui.theme.RecordatoriosAppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PantallaCrearTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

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
    fun guardarSeHabilitaCuandoElTituloEsValido() {
        val viewModel = CreacionViewModel(repositorioSimulado)

        composeRule.setContent {
            RecordatoriosAppTheme {
                PantallaCrear(
                    viewModel = viewModel,
                    onVolver = {},
                    onGuardado = {}
                )
            }
        }

        // Al comenzar, el título está vacío.
        composeRule.onNodeWithText("Guardar recordatorio")
            .assertIsNotEnabled()

        // Ingresamos un título válido.
        composeRule.onNodeWithContentDescription("Título del recordatorio")
            .performTextInput("Revisar equipo")

        // El botón debe quedar habilitado.
        composeRule.onNodeWithText("Guardar recordatorio")
            .assertIsEnabled()
    }
}
