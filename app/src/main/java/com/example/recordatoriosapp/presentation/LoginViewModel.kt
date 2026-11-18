
package com.example.recordatoriosapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recordatoriosapp.data.remote.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val sesion: FirebaseUser? = null
)

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    val uiState: StateFlow<LoginUiState> =
        _uiState.asStateFlow()

    fun actualizarEmail(valor: String) {
        _uiState.value = _uiState.value.copy(
            email = valor,
            mensajeError = null
        )
    }

    fun actualizarPassword(valor: String) {
        _uiState.value = _uiState.value.copy(
            password = valor,
            mensajeError = null
        )
    }

    fun iniciarSesion() {
        autenticar(registrar = false)
    }

    fun registrarUsuario() {
        autenticar(registrar = true)
    }

    private fun autenticar(registrar: Boolean) {
        val estado = _uiState.value

        if (estado.cargando) return

        if (estado.email.isBlank() || estado.password.isBlank()) {
            _uiState.value = estado.copy(
                mensajeError = "Completá el correo y la contraseña."
            )
            return
        }

        _uiState.value = estado.copy(
            cargando = true,
            mensajeError = null
        )

        viewModelScope.launch {
            val resultado = if (registrar) {
                repository.registrarUsuario(
                    estado.email,
                    estado.password
                )
            } else {
                repository.iniciarSesion(
                    estado.email,
                    estado.password
                )
            }

            resultado.fold(
                onSuccess = { usuario ->
                    _uiState.value = _uiState.value.copy(
                        password = "",
                        cargando = false,
                        sesion = usuario
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        cargando = false,
                        mensajeError = error.message
                            ?: "No se pudo completar la autenticación."
                    )
                }
            )
        }
    }
}