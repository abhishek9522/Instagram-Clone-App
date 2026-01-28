package com.instagram.domain.repository

import com.instagram.domain.models.Post
import com.instagram.domain.models.User
import kotlinx.coroutines.flow.Flow

interface IUserRepository {
    suspend fun observeUserById(uid: String): Flow<Result<User?>>
    suspend fun getUserById(uid: String): Result<User?>

    suspend fun createUser(uid: String, user: User): Result<Unit>

    suspend fun createPost(urls: List<String>, typeString: String, captionString: String): Result<Unit>

    suspend fun getUserPosts(userId: String): Result<List<Post?>>

    fun clearUser()

}