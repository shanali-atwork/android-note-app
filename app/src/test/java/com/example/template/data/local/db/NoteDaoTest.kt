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
class NoteDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: NoteDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.noteDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun upsert_and_observeNotes_scopedByUser() = runTest {
        dao.upsert(
            NoteEntity(userEmail = "a@b.com", title = "A1", content = "c", updatedAt = 2)
        )
        dao.upsert(
            NoteEntity(userEmail = "other@b.com", title = "O1", content = "c", updatedAt = 3)
        )
        dao.upsert(
            NoteEntity(userEmail = "a@b.com", title = "A2", content = "c", updatedAt = 1)
        )

        dao.observeNotes("a@b.com").test {
            val notes = awaitItem()
            assertThat(notes).hasSize(2)
            assertThat(notes.map { it.title }).containsExactly("A1", "A2").inOrder()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun update_and_delete_work() = runTest {
        val id = dao.upsert(
            NoteEntity(userEmail = "a@b.com", title = "Old", content = "", updatedAt = 1)
        )
        val loaded = dao.getById(id)!!
        dao.update(loaded.copy(title = "New", updatedAt = 2))
        assertThat(dao.getById(id)!!.title).isEqualTo("New")

        dao.delete(dao.getById(id)!!)
        assertThat(dao.getById(id)).isNull()
    }

    @Test
    fun deleteByUser_removesOnlyThatUsersNotes() = runTest {
        dao.upsert(NoteEntity(userEmail = "a@b.com", title = "A", content = "", updatedAt = 1))
        dao.upsert(NoteEntity(userEmail = "b@b.com", title = "B", content = "", updatedAt = 1))
        dao.deleteByUser("a@b.com")

        dao.observeNotes("a@b.com").test {
            assertThat(awaitItem()).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
        dao.observeNotes("b@b.com").test {
            assertThat(awaitItem()).hasSize(1)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
