package com.example.template.domain.usecase.auth

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.domain.model.User
import com.example.template.domain.repository.AuthRepository
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.repository.SessionRepository
import com.example.template.domain.model.Session
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AuthUseCasesTest {

    private val authRepository: AuthRepository = mockk()
    private val sessionRepository: SessionRepository = mockk(relaxed = true)
    private val notesRepository: NotesRepository = mockk(relaxed = true)

    @Test
    fun login_success_returnsUser() = runTest {
        val user = User("eve.holt@reqres.in", "Eve", "token")
        coEvery { authRepository.login(any(), any()) } returns Result.Success(user)

        val result = LoginUseCase(authRepository)("eve.holt@reqres.in", "cityslicka")

        assertThat(result).isEqualTo(Result.Success(user))
    }

    @Test
    fun login_invalidEmail_returnsValidationError() = runTest {
        val result = LoginUseCase(authRepository)("bad", "cityslicka")
        assertThat(result).isInstanceOf(Result.Error::class.java)
        assertThat((result as Result.Error).error).isInstanceOf(AppError.Validation::class.java)
        coVerify(exactly = 0) { authRepository.login(any(), any()) }
    }

    @Test
    fun login_repositoryFailure_propagatesError() = runTest {
        coEvery { authRepository.login(any(), any()) } returns
            Result.Error(AppError.Unauthorized())

        val result = LoginUseCase(authRepository)("eve.holt@reqres.in", "cityslicka")

        assertThat((result as Result.Error).error).isInstanceOf(AppError.Unauthorized::class.java)
    }

    @Test
    fun register_passwordMismatch_returnsValidationError() = runTest {
        val result = RegisterUseCase(authRepository)(
            name = "Eve",
            email = "eve.holt@reqres.in",
            password = "cityslicka",
            confirmPassword = "other",
        )
        assertThat((result as Result.Error).error).isInstanceOf(AppError.Validation::class.java)
    }

    @Test
    fun logout_clearsSession() = runTest {
        coEvery { sessionRepository.getSession() } returns Session(
            token = "t",
            email = "a@b.com",
            name = "A",
            isLoggedIn = true,
        )

        LogoutUseCase(sessionRepository, notesRepository)()

        coVerify { sessionRepository.clearSession() }
        coVerify(exactly = 0) { notesRepository.deleteNotesForUser(any()) }
    }

    @Test
    fun logout_withClearNotes_deletesUserNotes() = runTest {
        coEvery { sessionRepository.getSession() } returns Session(
            token = "t",
            email = "a@b.com",
            name = "A",
            isLoggedIn = true,
        )
        coEvery { notesRepository.deleteNotesForUser(any()) } returns Result.Success(Unit)

        LogoutUseCase(sessionRepository, notesRepository)(clearNotes = true)

        coVerify { notesRepository.deleteNotesForUser("a@b.com") }
        coVerify { sessionRepository.clearSession() }
    }
}
