package com.example.template.presentation.auth

import app.cash.turbine.test
import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.domain.model.User
import com.example.template.domain.usecase.auth.LoginUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val loginUseCase: LoginUseCase = mockk()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        viewModel = LoginViewModel(loginUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun submit_withInvalidFields_setsFieldErrors() = runTest {
        viewModel.onEvent(LoginUiEvent.EmailChanged("bad"))
        viewModel.onEvent(LoginUiEvent.PasswordChanged("123"))
        viewModel.onEvent(LoginUiEvent.Submit)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertThat(state.emailError).isNotNull()
        assertThat(state.passwordError).isNotNull()
    }

    @Test
    fun submit_success_emitsNavigateEffect() = runTest {
        coEvery { loginUseCase(any(), any()) } returns Result.Success(
            User("eve.holt@reqres.in", "Eve", "token")
        )

        viewModel.effects.test {
            viewModel.onEvent(LoginUiEvent.EmailChanged("eve.holt@reqres.in"))
            viewModel.onEvent(LoginUiEvent.PasswordChanged("cityslicka"))
            viewModel.onEvent(LoginUiEvent.Submit)
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(LoginUiEffect.NavigateToDashboard)
        }
    }

    @Test
    fun submit_failure_setsErrorMessage() = runTest {
        coEvery { loginUseCase(any(), any()) } returns Result.Error(AppError.Unauthorized())

        viewModel.onEvent(LoginUiEvent.EmailChanged("eve.holt@reqres.in"))
        viewModel.onEvent(LoginUiEvent.PasswordChanged("cityslicka"))
        viewModel.onEvent(LoginUiEvent.Submit)
        advanceUntilIdle()

        assertThat(viewModel.state.value.errorMessage).isEqualTo("Invalid credentials.")
        assertThat(viewModel.state.value.isLoading).isFalse()
    }
}
