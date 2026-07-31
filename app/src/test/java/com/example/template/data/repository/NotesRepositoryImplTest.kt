package com.example.template.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.example.template.core.common.Result
import com.example.template.data.local.db.AppDatabase
import com.example.template.domain.model.Note
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NotesRepositoryImplTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: NotesRepositoryImpl

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = NotesRepositoryImpl(db.noteDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun add_observe_update_delete_flow() = runTest {
        val add = repository.addNote(
            Note(userEmail = "a@b.com", title = "One", content = "Body")
        )
        assertThat(add).isInstanceOf(Result.Success::class.java)
        val id = (add as Result.Success).data

        repository.observeNotes("a@b.com").test {
            val first = awaitItem()
            assertThat(first).hasSize(1)
            assertThat(first.first().title).isEqualTo("One")

            repository.updateNote(first.first().copy(title = "Two"))
            val updated = awaitItem()
            assertThat(updated.first().title).isEqualTo("Two")

            repository.deleteNote(updated.first())
            assertThat(awaitItem()).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }

        val missing = repository.getNoteById(id)
        assertThat(missing.isError).isTrue()
    }
}
