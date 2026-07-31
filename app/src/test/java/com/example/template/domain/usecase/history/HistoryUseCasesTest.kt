package com.example.template.domain.usecase.history

import com.example.template.core.common.Constants
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem
import com.example.template.domain.model.Session
import com.example.template.domain.repository.HistoryRepository
import com.example.template.domain.repository.SessionRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class HistoryUseCasesTest {

    private val historyRepository: HistoryRepository = mockk(relaxed = true)
    private val sessionRepository: SessionRepository = mockk()

    @Test
    fun recordHistory_whenLoggedIn_addsEntry() = runTest {
        coEvery { sessionRepository.getSession() } returns Session(
            token = "t",
            email = "a@b.com",
            name = "A",
            isLoggedIn = true,
        )
        val slot = slot<HistoryItem>()
        coEvery { historyRepository.addEntry(capture(slot)) } returns Unit

        RecordHistoryUseCase(historyRepository, sessionRepository)(
            action = HistoryAction.ADDED,
            noteTitle = " Shopping ",
            noteId = 7L,
        )

        assertThat(slot.captured.userEmail).isEqualTo("a@b.com")
        assertThat(slot.captured.action).isEqualTo(HistoryAction.ADDED)
        assertThat(slot.captured.noteTitle).isEqualTo("Shopping")
        assertThat(slot.captured.noteId).isEqualTo(7L)
    }

    @Test
    fun recordHistory_whenNotLoggedIn_doesNothing() = runTest {
        coEvery { sessionRepository.getSession() } returns Session.Empty

        RecordHistoryUseCase(historyRepository, sessionRepository)(
            action = HistoryAction.DELETED,
            noteTitle = "Gone",
        )

        coVerify(exactly = 0) { historyRepository.addEntry(any()) }
    }

    @Test
    fun recordHistory_blankTitle_usesUntitledFallback() = runTest {
        coEvery { sessionRepository.getSession() } returns Session(
            token = "t",
            email = "a@b.com",
            name = "A",
            isLoggedIn = true,
        )
        val slot = slot<HistoryItem>()
        coEvery { historyRepository.addEntry(capture(slot)) } returns Unit

        RecordHistoryUseCase(historyRepository, sessionRepository)(
            action = HistoryAction.EDITED,
            noteTitle = "   ",
        )

        assertThat(slot.captured.noteTitle).isEqualTo("(Untitled)")
    }

    @Test
    fun observeHistory_emitsForSessionUser() = runTest {
        val items = listOf(
            HistoryItem(
                id = 1,
                userEmail = "a@b.com",
                action = HistoryAction.ADDED,
                noteTitle = "One",
            )
        )
        every { sessionRepository.observeSession() } returns flowOf(
            Session(token = "t", email = "a@b.com", name = "A", isLoggedIn = true)
        )
        every {
            historyRepository.observeHistory("a@b.com", Constants.MAX_HISTORY_ITEMS)
        } returns flowOf(items)

        val result = ObserveHistoryUseCase(historyRepository, sessionRepository)().first()

        assertThat(result).isEqualTo(items)
    }

    @Test
    fun observeHistory_blankSession_emitsEmpty() = runTest {
        every { sessionRepository.observeSession() } returns flowOf(Session.Empty)

        val result = ObserveHistoryUseCase(historyRepository, sessionRepository)().first()

        assertThat(result).isEmpty()
        verify(exactly = 0) { historyRepository.observeHistory(any(), any()) }
    }

    @Test
    fun clearHistory_whenLoggedIn_clearsForUser() = runTest {
        coEvery { sessionRepository.getSession() } returns Session(
            token = "t",
            email = "a@b.com",
            name = "A",
            isLoggedIn = true,
        )

        ClearHistoryUseCase(historyRepository, sessionRepository)()

        coVerify { historyRepository.clearHistory("a@b.com") }
    }

    @Test
    fun clearHistory_whenNoEmail_doesNothing() = runTest {
        coEvery { sessionRepository.getSession() } returns Session.Empty

        ClearHistoryUseCase(historyRepository, sessionRepository)()

        coVerify(exactly = 0) { historyRepository.clearHistory(any()) }
    }
}
