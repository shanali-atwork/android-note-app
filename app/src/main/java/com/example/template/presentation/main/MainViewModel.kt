package com.example.template.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.domain.usecase.auth.LogoutUseCase
import com.example.template.domain.usecase.auth.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val userName: String = "",
    val userEmail: String = "",
    val showLogoutDialog: Boolean = false,
)

sealed interface MainUiEvent {
    data object LogoutClicked : MainUiEvent
    data object ConfirmLogout : MainUiEvent
    data object DismissLogoutDialog : MainUiEvent
}

sealed interface MainUiEffect {
    data object NavigateToLogin : MainUiEffect
}

@HiltViewModel
class MainViewModel @Inject constructor(
    observeSessionUseCase: ObserveSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val showLogoutDialog = MutableStateFlow(false)

    val state: StateFlow<MainUiState> = combine(
        observeSessionUseCase(),
        showLogoutDialog,
    ) { session, dialog ->
        MainUiState(
            userName = session.name.ifBlank { session.email.substringBefore("@") },
            userEmail = session.email,
            showLogoutDialog = dialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    private val _effects = Channel<MainUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: MainUiEvent) {
        when (event) {
            MainUiEvent.LogoutClicked -> showLogoutDialog.update { true }
            MainUiEvent.DismissLogoutDialog -> showLogoutDialog.update { false }
            MainUiEvent.ConfirmLogout -> confirmLogout()
        }
    }

    private fun confirmLogout() {
        viewModelScope.launch {
            showLogoutDialog.update { false }
            logoutUseCase()
            _effects.send(MainUiEffect.NavigateToLogin)
        }
    }
}
