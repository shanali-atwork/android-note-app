package com.example.template.domain.usecase.notes

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.Note
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.usecase.history.RecordHistoryUseCase
import javax.inject.Inject

class UpdateNoteUseCase @Inject constructor(
    private val notesRepository: NotesRepository,
    private val recordHistoryUseCase: RecordHistoryUseCase,
) {
    suspend operator fun invoke(note: Note, title: String, content: String): Result<Unit> {
        Validators.validateNoteTitle(title)?.let {
            return Result.Error(AppError.Validation(it))
        }
        val trimmedTitle = title.trim()
        return when (
            val result = notesRepository.updateNote(
                note.copy(
                    title = trimmedTitle,
                    content = content.trim(),
                    updatedAt = System.currentTimeMillis(),
                )
            )
        ) {
            is Result.Success -> {
                recordHistoryUseCase(
                    action = HistoryAction.EDITED,
                    noteTitle = trimmedTitle,
                    noteId = note.id,
                )
                result
            }
            is Result.Error -> result
        }
    }
}
