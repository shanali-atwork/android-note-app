package com.example.template.presentation.history

import app.cash.turbine.test
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem
import com.example.template.domain.usecase.history.ClearHistoryUseCase
import com.example.template.domain.usecase.history.ObserveHistoryUseCase
import com.google.common.truth.Truth.assertThat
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
class HistoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val historyFlow = MutableStateFlow<List<HistoryItem>>(emptyList())
    private val observeHistoryUseCase: ObserveHistoryUseCase = mockk()
    private val clearHistoryUseCase: ClearHistoryUseCase = mockk(relaxed = true)
    private lateinit var viewModel: HistoryViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        every { observeHistoryUseCase() } returns historyFlow
        viewModel = HistoryViewModel(observeHistoryUseCase, clearHistoryUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun observeHistory_updatesState() = runTest {
        val items = listOf(
            HistoryItem(
                id = 1,
                userEmail = "a@b.com",
                action = HistoryAction.ADDED,
                noteTitle = "Note A",
            )
        )

        viewModel.state.test {
            skipItems(1)
            historyFlow.value = items
            advanceUntilIdle()
            val state = expectMostRecentItem()
            assertThat(state.isLoading).isFalse()
            assertThat(state.items).isEqualTo(items)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun clearHistory_invokesUseCase() = runTest {
        viewModel.onEvent(HistoryUiEvent.ClearHistory)
        advanceUntilIdle()
        coVerify { clearHistoryUseCase() }
    }
}
