package com.example.template.domain.usecase.notes

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.domain.model.Note
import com.example.template.domain.model.Session
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.repository.SessionRepository
import com.example.template.domain.usecase.history.RecordHistoryUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class NotesUseCasesTest {

    private val notesRepository: NotesRepository = mockk()
    private val sessionRepository: SessionRepository = mockk()
    private val recordHistoryUseCase: RecordHistoryUseCase = mockk(relaxed = true)

    @Test
    fun getNotes_emitsRepositoryFlowForSessionUser() = runTest {
        val notes = listOf(
            Note(id = 1, userEmail = "a@b.com", title = "T", content = "C"),
        )
        every { sessionRepository.observeSession() } returns flowOf(
            Session(token = "t", email = "a@b.com", name = "A", isLoggedIn = true)
        )
        every { notesRepository.observeNotes("a@b.com") } returns flowOf(notes)

        val result = GetNotesUseCase(notesRepository, sessionRepository)().first()

        assertThat(result).isEqualTo(notes)
    }

    @Test
    fun addNote_emptyTitle_returnsValidationError() = runTest {
        val result = AddNoteUseCase(notesRepository, sessionRepository, recordHistoryUseCase)("", "body")
        assertThat((result as Result.Error).error).isInstanceOf(AppError.Validation::class.java)
        coVerify(exactly = 0) { notesRepository.addNote(any()) }
    }

    @Test
    fun addNote_success_delegatesToRepository() = runTest {
        coEvery { sessionRepository.getSession() } returns Session(
            token = "t",
            email = "a@b.com",
            name = "A",
            isLoggedIn = true,
        )
        coEvery { notesRepository.addNote(any()) } returns Result.Success(10L)

        val result = AddNoteUseCase(notesRepository, sessionRepository, recordHistoryUseCase)("Title", "Body")

        assertThat(result).isEqualTo(Result.Success(10L))
        coVerify {
            notesRepository.addNote(
                match { it.title == "Title" && it.content == "Body" && it.userEmail == "a@b.com" }
            )
        }
        coVerify { recordHistoryUseCase(any(), "Title", 10L) }
    }

    @Test
    fun deleteNote_delegatesToRepository() = runTest {
        val note = Note(id = 1, userEmail = "a@b.com", title = "T", content = "")
        coEvery { notesRepository.deleteNote(note) } returns Result.Success(Unit)

        val result = DeleteNoteUseCase(notesRepository, recordHistoryUseCase)(note)

        assertThat(result).isEqualTo(Result.Success(Unit))
        coVerify { recordHistoryUseCase(any(), "T", 1L) }
    }

    @Test
    fun getNoteById_success() = runTest {
        val note = Note(id = 5, userEmail = "a@b.com", title = "T", content = "C")
        coEvery { notesRepository.getNoteById(5) } returns Result.Success(note)

        val result = GetNoteByIdUseCase(notesRepository)(5)

        assertThat(result).isEqualTo(Result.Success(note))
    }

    @Test
    fun updateNote_success() = runTest {
        val note = Note(id = 5, userEmail = "a@b.com", title = "Old", content = "C")
        coEvery { notesRepository.updateNote(any()) } returns Result.Success(Unit)

        val result = UpdateNoteUseCase(notesRepository, recordHistoryUseCase)(note, "New", "Body")

        assertThat(result).isEqualTo(Result.Success(Unit))
        coVerify { notesRepository.updateNote(match { it.title == "New" && it.content == "Body" }) }
        coVerify { recordHistoryUseCase(any(), "New", 5L) }
    }
}
