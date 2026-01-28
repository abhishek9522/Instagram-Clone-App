package com.instagram.domain.repository

import com.google.firebase.auth.FirebaseUser
import com.instagram.domain.models.User

interface IAuthRepository {
    suspend fun login(email: String, password: String): Result<User?>
    suspend fun register(email: String, password: String): Result<User?>
    fun logout()
    fun getCurrentUser(): Result<User?>
    fun isLoggedIn(): Boolean
    fun observeAuthState(): FirebaseUser?
}