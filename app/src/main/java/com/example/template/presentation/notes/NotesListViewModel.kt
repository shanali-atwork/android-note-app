package com.example.template.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.domain.model.Note
import com.example.template.domain.usecase.notes.DeleteNoteUseCase
import com.example.template.domain.usecase.notes.GetNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotesListUiState(
    val notes: List<Note> = emptyList(),
    val isLoading: Boolean = true,
)

sealed interface NotesListUiEvent {
    data class DeleteNote(val note: Note) : NotesListUiEvent
}

@HiltViewModel
class NotesListViewModel @Inject constructor(
    getNotesUseCase: GetNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase,
) : ViewModel() {

    val state: StateFlow<NotesListUiState> = getNotesUseCase()
        .map { notes -> NotesListUiState(notes = notes, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotesListUiState(),
        )

    fun onEvent(event: NotesListUiEvent) {
        when (event) {
            is NotesListUiEvent.DeleteNote -> viewModelScope.launch {
                deleteNoteUseCase(event.note)
            }
        }
    }
}
