package com.example.template.data.local.db

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HistoryDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: HistoryDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.historyDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insert_and_observe_scopedByUser_orderedNewestFirst() = runTest {
        dao.insert(
            HistoryEntity(
                userEmail = "a@b.com",
                action = "ADDED",
                noteTitle = "Old",
                noteId = 1,
                timestamp = 10,
            )
        )
        dao.insert(
            HistoryEntity(
                userEmail = "other@b.com",
                action = "ADDED",
                noteTitle = "Other",
                noteId = 2,
                timestamp = 30,
            )
        )
        dao.insert(
            HistoryEntity(
                userEmail = "a@b.com",
                action = "EDITED",
                noteTitle = "New",
                noteId = 3,
                timestamp = 20,
            )
        )

        dao.observeHistory("a@b.com", limit = 20).test {
            val items = awaitItem()
            assertThat(items).hasSize(2)
            assertThat(items.map { it.noteTitle }).containsExactly("New", "Old").inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun observeHistory_respectsLimit() = runTest {
        repeat(5) { index ->
            dao.insert(
                HistoryEntity(
                    userEmail = "a@b.com",
                    action = "ADDED",
                    noteTitle = "N$index",
                    noteId = index.toLong(),
                    timestamp = index.toLong(),
                )
            )
        }

        dao.observeHistory("a@b.com", limit = 3).test {
            val items = awaitItem()
            assertThat(items).hasSize(3)
            assertThat(items.map { it.noteTitle }).containsExactly("N4", "N3", "N2").inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun clearForUser_removesOnlyThatUsersHistory() = runTest {
        dao.insert(
            HistoryEntity(
                userEmail = "a@b.com",
                action = "ADDED",
                noteTitle = "A",
                noteId = 1,
                timestamp = 1,
            )
        )
        dao.insert(
            HistoryEntity(
                userEmail = "b@b.com",
                action = "ADDED",
                noteTitle = "B",
                noteId = 2,
                timestamp = 1,
            )
        )

        dao.clearForUser("a@b.com")

        dao.observeHistory("a@b.com", 20).test {
            assertThat(awaitItem()).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
        dao.observeHistory("b@b.com", 20).test {
            assertThat(awaitItem()).hasSize(1)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun trimToLimit_keepsNewestEntries() = runTest {
        repeat(5) { index ->
            dao.insert(
                HistoryEntity(
                    userEmail = "a@b.com",
                    action = "ADDED",
                    noteTitle = "N$index",
                    noteId = index.toLong(),
                    timestamp = index.toLong(),
                )
            )
        }

        dao.trimToLimit("a@b.com", keep = 2)

        dao.observeHistory("a@b.com", 20).test {
            val items = awaitItem()
            assertThat(items).hasSize(2)
            assertThat(items.map { it.noteTitle }).containsExactly("N4", "N3").inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
