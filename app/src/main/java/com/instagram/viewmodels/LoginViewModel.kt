package com.instagram.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.instagram.data.UserDatastoreRepository
import com.instagram.datastore.UserPreferences
import com.instagram.domain.models.User
import com.instagram.domain.repository.IAuthRepository
import com.instagram.domain.use_cases.LoginUseCase
import com.instagram.repository.FirebaseAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

sealed interface LoginViewState {
    object Loading : LoginViewState
    data class Error(val message: String) : LoginViewState
    data class Success(val user: FirebaseUser?) : LoginViewState
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val showPassword: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val shouldNavigate: Boolean = false,
    val user: User? = null,
    val firebaseUser: FirebaseUser? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val firebaseAuthRepository: FirebaseAuthRepository,
    private val authRepo: IAuthRepository,
    private val loginUseCase: LoginUseCase,
    private val userPreferencesRepository: UserDatastoreRepository
) : ViewModel() {

    private val _viewState = MutableStateFlow<LoginViewState?>(null)
    val viewState = _viewState.asStateFlow()

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    val userPreferences: StateFlow<UserPreferences?> =
        userPreferencesRepository.userPreferencesFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    // ---------------- UI EVENTS ----------------

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun toggleShowPassword() {
        _uiState.update { it.copy(showPassword = !it.showPassword) }
    }

    // ---------------- EMAIL LOGIN ----------------

    fun onLoginClicked() {
        _uiState.update { it.copy(loading = true, error = null) }

        viewModelScope.launch {
            loginUseCase(_uiState.value.email, _uiState.value.password)
                .onSuccess { user ->
                    if (user != null) {
                        _uiState.update {
                            it.copy(
                                loading = false,
                                isLoginSuccess = true,
                                shouldNavigate = true,
                                user = user
                            )
                        }

                        userPreferencesRepository.updateName(user.name)
                        userPreferencesRepository.updateId(user.userId)
                        userPreferencesRepository.updateUsername(user.username)
                        userPreferencesRepository.updateProfilePic(user.profilePic)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = error.localizedMessage ?: "Login failed"
                        )
                    }
                }
        }
    }

    // ---------------- GOOGLE LOGIN (FIXED) ----------------

    fun onGoogleLogin(idToken: String) {
        _uiState.update { it.copy(loading = true, error = null) }
        _viewState.value = LoginViewState.Loading

        viewModelScope.launch {
            firebaseAuthRepository.googleSignIn(idToken)
                .onSuccess { firebaseUser ->
                    Timber.d("Google login success")

                    _uiState.update {
                        it.copy(
                            loading = false,
                            isLoginSuccess = true,
                            shouldNavigate = true,
                            firebaseUser = firebaseUser
                        )
                    }

                    _viewState.value = LoginViewState.Success(firebaseUser)
                }
                .onFailure { error ->
                    Timber.e(error)

                    _uiState.update {
                        it.copy(
                            loading = false,
                            isLoginSuccess = false,
                            error = error.localizedMessage ?: "Google login failed"
                        )
                    }

                    _viewState.value =
                        LoginViewState.Error(error.localizedMessage ?: "Google login failed")
                }
        }
    }
}
