
package com.example.recordatoriosapp.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun iniciarSesion(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val resultado = auth.signInWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            val usuario = resultado.user
                ?: error("No se pudo recuperar el usuario.")

            Result.success(usuario)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registrarUsuario(
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val resultado = auth.createUserWithEmailAndPassword(
                email.trim(),
                password
            ).await()

            val usuario = resultado.user
                ?: error("No se pudo recuperar el usuario.")

            Result.success(usuario)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun obtenerUsuarioActual(): FirebaseUser? =
        auth.currentUser

    fun cerrarSesion() {
        auth.signOut()
    }
}