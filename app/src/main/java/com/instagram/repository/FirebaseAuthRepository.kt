package com.instagram.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth
) {

    var currentUser: FirebaseUser? = auth.currentUser

    // ---------------- Email Login ----------------
    suspend fun signIn(email: String, password: String): Result<FirebaseUser?> {
        return try {
            currentUser = suspendCoroutine { cont ->
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            cont.resume(auth.currentUser!!)
                        } else {
                            cont.resumeWithException(
                                task.exception ?: Exception("Unknown error")
                            )
                        }
                    }
            }
            Result.success(currentUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------- Email Register ----------------
    suspend fun register(email: String, password: String): Result<FirebaseUser?> {
        return try {
            currentUser = suspendCoroutine { cont ->
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            cont.resume(auth.currentUser!!)
                        } else {
                            cont.resumeWithException(
                                task.exception ?: Exception("Unknown error")
                            )
                        }
                    }
            }
            Result.success(currentUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------- Reset Password ----------------
    suspend fun resetPassword(email: String): Result<String> {
        return try {
            suspendCoroutine<Unit> { cont ->
                auth.sendPasswordResetEmail(email)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            cont.resume(Unit)
                        } else {
                            cont.resumeWithException(
                                task.exception ?: Exception("Unknown error")
                            )
                        }
                    }
            }
            Result.success("Password reset email sent")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------- Google Sign In ----------------
    suspend fun googleSignIn(idToken: String): Result<FirebaseUser?> {
        return try {
            val credential =
                GoogleAuthProvider.getCredential(idToken, null)

            auth.signInWithCredential(credential).await()

            currentUser = auth.currentUser
            Result.success(currentUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------- Sign Out ----------------
    fun signOut() {
        auth.signOut()
    }
}
