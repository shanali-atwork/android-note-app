package com.example.template.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.usecase.auth.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusCode: Int? = null,
)

sealed interface RegisterUiEvent {
    data class NameChanged(val value: String) : RegisterUiEvent
    data class EmailChanged(val value: String) : RegisterUiEvent
    data class PasswordChanged(val value: String) : RegisterUiEvent
    data class ConfirmPasswordChanged(val value: String) : RegisterUiEvent
    data object Submit : RegisterUiEvent
    data object NavigateToLogin : RegisterUiEvent
}

sealed interface RegisterUiEffect {
    data object NavigateToDashboard : RegisterUiEffect
    data object NavigateToLogin : RegisterUiEffect
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _effects = Channel<RegisterUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: RegisterUiEvent) {
        when (event) {
            is RegisterUiEvent.NameChanged -> _state.update {
                it.copy(name = event.value, nameError = null, errorMessage = null, statusCode = null)
            }
            is RegisterUiEvent.EmailChanged -> _state.update {
                it.copy(email = event.value, emailError = null, errorMessage = null, statusCode = null)
            }
            is RegisterUiEvent.PasswordChanged -> _state.update {
                it.copy(password = event.value, passwordError = null, errorMessage = null, statusCode = null)
            }
            is RegisterUiEvent.ConfirmPasswordChanged -> _state.update {
                it.copy(
                    confirmPassword = event.value,
                    confirmPasswordError = null,
                    errorMessage = null,
                    statusCode = null,
                )
            }
            RegisterUiEvent.Submit -> submit()
            RegisterUiEvent.NavigateToLogin -> viewModelScope.launch {
                _effects.send(RegisterUiEffect.NavigateToLogin)
            }
        }
    }

    private fun submit() {
        val current = _state.value
        val nameError = Validators.validateName(current.name)
        val emailError = Validators.validateEmail(current.email)
        val passwordError = Validators.validatePassword(current.password)
        val confirmError = Validators.validateConfirmPassword(current.password, current.confirmPassword)
        if (nameError != null || emailError != null || passwordError != null || confirmError != null) {
            _state.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmError,
                )
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null, statusCode = null) }
            when (
                val result = registerUseCase(
                    current.name,
                    current.email,
                    current.password,
                    current.confirmPassword,
                )
            ) {
                is Result.Success -> {
                    _state.update {
                        it.copy(isLoading = false, statusCode = result.statusCode)
                    }
                    _effects.send(RegisterUiEffect.NavigateToDashboard)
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
