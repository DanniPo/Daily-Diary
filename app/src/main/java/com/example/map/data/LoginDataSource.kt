package com.example.map.data

import com.example.map.data.model.LoggedInUser
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import java.io.IOException

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
class LoginDataSource {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    suspend fun login(username: String, password: String): Result<LoggedInUser> {
        return try {
            // Sign in with Firebase
            val result = auth.signInWithEmailAndPassword(username, password).await()
            val user = result.user

            if (user != null) {
                Result.Success(
                    LoggedInUser(
                        userId = user.uid,
                        displayName = user.email ?: "User"
                    )
                )
            } else {
                Result.Error(IOException("Login failed"))
            }
        } catch (e: Exception) {
            Result.Error(IOException("Error logging in", e))
        }
    }

    fun logout() {
        auth.signOut()
    }
}