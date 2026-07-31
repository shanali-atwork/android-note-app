package com.example.template.presentation.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.model.Note
import com.example.template.domain.usecase.notes.AddNoteUseCase
import com.example.template.domain.usecase.notes.GetNoteByIdUseCase
import com.example.template.domain.usecase.notes.UpdateNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteEditorUiState(
    val noteId: Long? = null,
    val userEmail: String = "",
    val title: String = "",
    val content: String = "",
    val titleError: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface NoteEditorUiEvent {
    data class TitleChanged(val value: String) : NoteEditorUiEvent
    data class ContentChanged(val value: String) : NoteEditorUiEvent
    data object Save : NoteEditorUiEvent
}

sealed interface NoteEditorUiEffect {
    data object NavigateBack : NoteEditorUiEffect
}

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val addNoteUseCase: AddNoteUseCase,
    private val updateNoteUseCase: UpdateNoteUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NoteEditorUiState())
    val state: StateFlow<NoteEditorUiState> = _state.asStateFlow()

    private val _effects = Channel<NoteEditorUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun init(noteId: Long?) {
        if (noteId != null && _state.value.noteId != noteId) {
            loadNote(noteId)
        } else if (noteId == null && _state.value.noteId != null) {
            _state.value = NoteEditorUiState()
        }
    }

    private fun loadNote(noteId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, noteId = noteId) }
            when (val result = getNoteByIdUseCase(noteId)) {
                is Result.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            noteId = result.data.id,
                            userEmail = result.data.userEmail,
                            title = result.data.title,
                            content = result.data.content,
                        )
                    }
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(isLoading = false, errorMessage = result.error.displayMessage())
                    }
                }
            }
        }
    }

    fun onEvent(event: NoteEditorUiEvent) {
        when (event) {
            is NoteEditorUiEvent.TitleChanged -> _state.update {
                it.copy(title = event.value, titleError = null)
            }
            is NoteEditorUiEvent.ContentChanged -> _state.update {
                it.copy(content = event.value)
            }
            NoteEditorUiEvent.Save -> save()
        }
    }

    private fun save() {
        val current = _state.value
        val titleError = Validators.validateNoteTitle(current.title)
        if (titleError != null) {
            _state.update { it.copy(titleError = titleError) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null) }
            val result = if (current.noteId == null) {
                addNoteUseCase(current.title, current.content)
            } else {
                updateNoteUseCase(
                    note = Note(
                        id = current.noteId,
                        userEmail = current.userEmail,
                        title = current.title,
                        content = current.content,
                    ),
                    title = current.title,
                    content = current.content,
                )
            }
            when (result) {
                is Result.Success -> {
                    _state.update { it.copy(isSaving = false) }
                    _effects.send(NoteEditorUiEffect.NavigateBack)
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(isSaving = false, errorMessage = result.error.displayMessage())
                    }
                }
            }
        }
    }
}
