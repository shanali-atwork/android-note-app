package com.example.template.presentation.main

import app.cash.turbine.test
import com.example.template.domain.model.Session
import com.example.template.domain.usecase.auth.LogoutUseCase
import com.example.template.domain.usecase.auth.ObserveSessionUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val sessionFlow = MutableStateFlow(
        Session(token = "t", email = "eve@reqres.in", name = "Eve", isLoggedIn = true)
    )
    private val observeSessionUseCase: ObserveSessionUseCase = mockk()
    private val logoutUseCase: LogoutUseCase = mockk(relaxed = true)
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        every { observeSessionUseCase() } returns sessionFlow
        viewModel = MainViewModel(observeSessionUseCase, logoutUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun logoutClicked_showsDialog() = runTest {
        viewModel.state.test {
            skipItems(1)
            viewModel.onEvent(MainUiEvent.LogoutClicked)
            advanceUntilIdle()
            assertThat(expectMostRecentItem().showLogoutDialog).isTrue()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun dismissLogoutDialog_hidesDialog() = runTest {
        viewModel.onEvent(MainUiEvent.LogoutClicked)
        advanceUntilIdle()
        viewModel.onEvent(MainUiEvent.DismissLogoutDialog)
        advanceUntilIdle()
        assertThat(viewModel.state.value.showLogoutDialog).isFalse()
    }

    @Test
    fun confirmLogout_clearsSessionAndNavigates() = runTest {
        coEvery { logoutUseCase() } returns Unit

        viewModel.effects.test {
            viewModel.onEvent(MainUiEvent.LogoutClicked)
            advanceUntilIdle()
            viewModel.onEvent(MainUiEvent.ConfirmLogout)
            advanceUntilIdle()

            assertThat(awaitItem()).isEqualTo(MainUiEffect.NavigateToLogin)
            coVerify { logoutUseCase() }
            assertThat(viewModel.state.value.showLogoutDialog).isFalse()
        }
    }
}
