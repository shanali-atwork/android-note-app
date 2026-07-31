package com.example.template.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.usecase.auth.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusCode: Int? = null,
)

sealed interface LoginUiEvent {
    data class EmailChanged(val value: String) : LoginUiEvent
    data class PasswordChanged(val value: String) : LoginUiEvent
    data object Submit : LoginUiEvent
    data object NavigateToRegister : LoginUiEvent
    data object ClearError : LoginUiEvent
}

sealed interface LoginUiEffect {
    data object NavigateToDashboard : LoginUiEffect
    data object NavigateToRegister : LoginUiEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _effects = Channel<LoginUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.EmailChanged -> _state.update {
                it.copy(email = event.value, emailError = null, errorMessage = null, statusCode = null)
            }
            is LoginUiEvent.PasswordChanged -> _state.update {
                it.copy(password = event.value, passwordError = null, errorMessage = null, statusCode = null)
            }
            LoginUiEvent.Submit -> submit()
            LoginUiEvent.NavigateToRegister -> viewModelScope.launch {
                _effects.send(LoginUiEffect.NavigateToRegister)
            }
            LoginUiEvent.ClearError -> _state.update { it.copy(errorMessage = null) }
        }
    }

    private fun submit() {
        val current = _state.value
        val emailError = Validators.validateEmail(current.email)
        val passwordError = Validators.validatePassword(current.password)
        if (emailError != null || passwordError != null) {
            _state.update {
                it.copy(emailError = emailError, passwordError = passwordError)
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, statusCode = null) }
            when (val result = loginUseCase(current.email, current.password)) {
                is Result.Success -> {
                    _state.update {
                        it.copy(isLoading = false, statusCode = result.statusCode)
                    }
                    _effects.send(LoginUiEffect.NavigateToDashboard)
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.displayMessage(),
                            statusCode = result.statusCode ?: result.error.statusCode,
                        )
                    }
                }
            }
        }
    }
}
