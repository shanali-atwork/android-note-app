package com.example.template.domain.usecase.notes

import com.example.template.core.common.Result
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.Note
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.usecase.history.RecordHistoryUseCase
import javax.inject.Inject

class DeleteNoteUseCase @Inject constructor(
    private val notesRepository: NotesRepository,
    private val recordHistoryUseCase: RecordHistoryUseCase,
) {
    suspend operator fun invoke(note: Note): Result<Unit> =
        when (val result = notesRepository.deleteNote(note)) {
            is Result.Success -> {
                recordHistoryUseCase(
                    action = HistoryAction.DELETED,
                    noteTitle = note.title,
                    noteId = note.id,
                )
                result
            }
            is Result.Error -> result
        }
}
