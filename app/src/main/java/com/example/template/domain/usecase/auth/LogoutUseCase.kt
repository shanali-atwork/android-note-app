package com.example.template.domain.usecase.auth

import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.repository.SessionRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val notesRepository: NotesRepository,
) {
    suspend operator fun invoke(clearNotes: Boolean = false) {
        if (clearNotes) {
            val session = sessionRepository.getSession()
            if (session.email.isNotBlank()) {
                notesRepository.deleteNotesForUser(session.email)
            }
        }
        sessionRepository.clearSession()
    }
}
