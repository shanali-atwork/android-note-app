package com.example.template.domain.usecase.notes

import com.example.template.core.common.Result
import com.example.template.domain.model.Note
import com.example.template.domain.repository.NotesRepository
import javax.inject.Inject

class GetNoteByIdUseCase @Inject constructor(
    private val notesRepository: NotesRepository,
) {
    suspend operator fun invoke(id: Long): Result<Note> = notesRepository.getNoteById(id)
}
