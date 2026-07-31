package com.example.template.domain.usecase.history

import com.example.template.core.common.Constants
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem
import com.example.template.domain.repository.HistoryRepository
import com.example.template.domain.repository.SessionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class RecordHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(
        action: HistoryAction,
        noteTitle: String,
        noteId: Long? = null,
    ) {
        val session = sessionRepository.getSession()
        if (!session.isValid) return
        historyRepository.addEntry(
            HistoryItem(
                userEmail = session.email,
                action = action,
                noteTitle = noteTitle.trim().ifBlank { "(Untitled)" },
                noteId = noteId,
                timestamp = System.currentTimeMillis(),
            )
        )
    }
}

class ObserveHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val sessionRepository: SessionRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<HistoryItem>> =
        sessionRepository.observeSession().flatMapLatest { session ->
            if (session.email.isBlank()) {
                flowOf(emptyList())
            } else {
                historyRepository.observeHistory(session.email, Constants.MAX_HISTORY_ITEMS)
            }
        }
}

class ClearHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke() {
        val session = sessionRepository.getSession()
        if (session.email.isBlank()) return
        historyRepository.clearHistory(session.email)
    }
}
