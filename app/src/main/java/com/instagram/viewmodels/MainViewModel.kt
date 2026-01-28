package com.instagram.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.instagram.domain.repository.IAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepo: IAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainActivityUiState())
    val uiState = _uiState.asStateFlow()

    init {
        checkAuthenticationStatus()
    }

    private fun checkAuthenticationStatus() {
        _uiState.update { it.copy(loading = true) }

        viewModelScope.launch {
            val currentUser = authRepo.observeAuthState()
            delay(1500L)

            _uiState.update {
                it.copy(
                    loading = false,
                    isUserLoggedIn = currentUser != null
                )
            }
        }
    }
}

data class MainActivityUiState(
    val loading: Boolean = true,
    val isUserLoggedIn: Boolean = false
)
