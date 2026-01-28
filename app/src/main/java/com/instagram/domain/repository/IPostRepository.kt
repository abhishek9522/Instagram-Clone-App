package com.instagram.domain.repository

import com.instagram.domain.models.Post

interface IPostRepository {

    suspend fun createPost(post: Post): Result<Unit>
}