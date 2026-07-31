package com.example.template.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.common.Constants
import com.example.template.domain.usecase.auth.ObserveSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashEffect {
    data object NavigateToDashboard : SplashEffect
    data object NavigateToLogin : SplashEffect
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
) : ViewModel() {

    private val _effects = Channel<SplashEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            delay(Constants.SPLASH_DURATION_MS)
            val session = observeSessionUseCase().first()
            if (session.isValid) {
                _effects.send(SplashEffect.NavigateToDashboard)
            } else {
                _effects.send(SplashEffect.NavigateToLogin)
            }
        }
    }
}
