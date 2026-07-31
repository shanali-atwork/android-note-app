package com.example.template.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.domain.model.HistoryItem
import com.example.template.domain.usecase.history.ClearHistoryUseCase
import com.example.template.domain.usecase.history.ObserveHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val items: List<HistoryItem> = emptyList(),
    val isLoading: Boolean = true,
)

sealed interface HistoryUiEvent {
    data object ClearHistory : HistoryUiEvent
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistoryUseCase: ObserveHistoryUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase,
) : ViewModel() {

    val state: StateFlow<HistoryUiState> = observeHistoryUseCase()
        .map { items -> HistoryUiState(items = items, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState(),
        )

    fun onEvent(event: HistoryUiEvent) {
        when (event) {
            HistoryUiEvent.ClearHistory -> viewModelScope.launch {
                clearHistoryUseCase()
            }
        }
    }
}
