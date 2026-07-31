package com.example.template.domain.usecase.notes

import com.example.template.domain.model.Note
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.repository.SessionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetNotesUseCase @Inject constructor(
    private val notesRepository: NotesRepository,
    private val sessionRepository: SessionRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<Note>> =
        sessionRepository.observeSession().flatMapLatest { session ->
            if (session.email.isBlank()) {
                flowOf(emptyList())
            } else {
                notesRepository.observeNotes(session.email)
            }
        }
}
