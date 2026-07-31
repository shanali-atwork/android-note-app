package com.example.template.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.example.template.core.common.Constants
import com.example.template.data.local.db.AppDatabase
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistoryRepositoryImplTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: HistoryRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HistoryRepositoryImpl(db.historyDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addEntry_observe_and_clear() = runTest {
        repository.addEntry(
            HistoryItem(
                userEmail = "a@b.com",
                action = HistoryAction.ADDED,
                noteTitle = "First",
                noteId = 1,
                timestamp = 1,
            )
        )
        repository.addEntry(
            HistoryItem(
                userEmail = "a@b.com",
                action = HistoryAction.EDITED,
                noteTitle = "Second",
                noteId = 1,
                timestamp = 2,
            )
        )

        repository.observeHistory("a@b.com", limit = 20).test {
            val items = awaitItem()
            assertThat(items).hasSize(2)
            assertThat(items.map { it.action })
                .containsExactly(HistoryAction.EDITED, HistoryAction.ADDED)
                .inOrder()
            assertThat(items.map { it.noteTitle }).containsExactly("Second", "First").inOrder()

            repository.clearHistory("a@b.com")
            assertThat(awaitItem()).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun addEntry_trimsToMaxHistoryItems() = runTest {
        repeat(Constants.MAX_HISTORY_ITEMS + 5) { index ->
            repository.addEntry(
                HistoryItem(
                    userEmail = "a@b.com",
                    action = HistoryAction.ADDED,
                    noteTitle = "N$index",
                    noteId = index.toLong(),
                    timestamp = index.toLong(),
                )
            )
        }

        repository.observeHistory("a@b.com", limit = 50).test {
            val items = awaitItem()
            assertThat(items).hasSize(Constants.MAX_HISTORY_ITEMS)
            assertThat(items.first().noteTitle)
                .isEqualTo("N${Constants.MAX_HISTORY_ITEMS + 4}")
            cancelAndIgnoreRemainingEvents()
        }
    }
}
