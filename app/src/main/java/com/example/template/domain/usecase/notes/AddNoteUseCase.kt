package com.example.template.domain.usecase.notes

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.Note
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.repository.SessionRepository
import com.example.template.domain.usecase.history.RecordHistoryUseCase
import javax.inject.Inject

class AddNoteUseCase @Inject constructor(
    private val notesRepository: NotesRepository,
    private val sessionRepository: SessionRepository,
    private val recordHistoryUseCase: RecordHistoryUseCase,
) {
    suspend operator fun invoke(title: String, content: String): Result<Long> {
        Validators.validateNoteTitle(title)?.let {
            return Result.Error(AppError.Validation(it))
        }
        val session = sessionRepository.getSession()
        if (!session.isValid) {
            return Result.Error(AppError.Unauthorized("Not logged in"))
        }
        val trimmedTitle = title.trim()
        val note = Note(
            userEmail = session.email,
            title = trimmedTitle,
            content = content.trim(),
        )
        return when (val result = notesRepository.addNote(note)) {
            is Result.Success -> {
                recordHistoryUseCase(
                    action = HistoryAction.ADDED,
                    noteTitle = trimmedTitle,
                    noteId = result.data,
                )
                result
            }
            is Result.Error -> result
        }
    }
}
