
package com.example.recordatoriosapp.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object SesionActiva {

    private val auth = FirebaseAuth.getInstance()

    private val _sesion = MutableStateFlow<SesionUsuario?>(null)
    val sesion = _sesion.asStateFlow()

    private val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        actualizar(firebaseAuth.currentUser)
    }

    init {
        auth.addAuthStateListener(listener)
        actualizar(auth.currentUser)
    }

    private fun actualizar(usuario: FirebaseUser?) {
        _sesion.value = usuario?.let {
            SesionUsuario(usuarioId = it.uid)
        }
    }

    fun cerrar() {
        auth.signOut()
        _sesion.value = null
    }
}