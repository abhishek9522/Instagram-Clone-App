package com.instagram.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.instagram.data.mapper.UserMapper.toDomainUser
import com.instagram.data.remote.IAuthService
import com.instagram.domain.models.User
import com.instagram.domain.repository.IAuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authService: IAuthService
) : IAuthRepository {
    override suspend fun login(
        email: String,
        password: String
    ): Result<User?> {
        return runCatching {
            val result = authService.login(email, password)
            if (result == null) {
                throw IllegalStateException("Login operation returned a null result.")
            }
            result.toDomainUser()
        }
    }

    override suspend fun register(
        email: String,
        password: String
    ): Result<User?> {
        return try {
            val result = authService.register(email, password)
            Result.success(result?.toDomainUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun logout() {
        authService.logout()
    }

    override fun getCurrentUser(): Result<User?> {
        return try {
            val result = authService.getCurrentUser()
            Result.success(result?.toDomainUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isLoggedIn(): Boolean {
        return getCurrentUser().getOrNull() != null
    }

    override fun observeAuthState(): FirebaseUser? {
        return FirebaseAuth.getInstance().currentUser
        }
}