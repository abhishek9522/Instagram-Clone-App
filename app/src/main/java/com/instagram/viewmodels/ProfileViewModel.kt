package com.instagram.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.instagram.data.UserDatastoreRepository
import com.instagram.data.repository.UserRepository
import com.instagram.domain.models.User
import com.instagram.domain.repository.IAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: IAuthRepository,
    private val userPreferencesRepository: UserDatastoreRepository
) : ViewModel() {

    val user = userRepository.user
    val posts = userRepository.posts

    init {
        viewModelScope.launch {
            val currentUserId = authRepository.observeAuthState()?.uid
            if(currentUserId != null && userRepository.user.value == User()){
                userRepository.getUserById(currentUserId)
                userRepository.getUserPosts(currentUserId).onSuccess {
                    Timber.d("Bew Strigde")
                    Timber.d(posts.toString())
                }.onFailure {
                    Timber.e(it.localizedMessage)
                }
            }

        }
    }

    fun signOut() {
        viewModelScope.launch {
//            authRepository.
            userPreferencesRepository.clearAll()
            userRepository.clearUser()
        }
    }
}