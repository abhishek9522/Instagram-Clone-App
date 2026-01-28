package com.instagram.viewmodels

import com.instagram.repository.CloudinaryRepository
import com.instagram.repository.FirebaseAuthRepository
import com.instagram.repository.PostRepository
import javax.inject.Inject

class WritePostViewModel @Inject constructor(
    private val cloudinaryRepository: CloudinaryRepository,
    private val postRepository: PostRepository,
    private val authRepository: FirebaseAuthRepository
) {
}