package com.example.template.di

import com.example.template.core.common.Result
import com.example.template.domain.model.HistoryItem
import com.example.template.domain.model.Note
import com.example.template.domain.model.Session
import com.example.template.domain.model.User
import com.example.template.domain.repository.AuthRepository
import com.example.template.domain.repository.HistoryRepository
import com.example.template.domain.repository.NotesRepository
import com.example.template.domain.repository.SessionRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class, NetworkModule::class, DatabaseModule::class],
)
object FakeRepositoryModule {

    @Provides
    @Singleton
    fun provideFakeSessionStore(): FakeSessionStore = FakeSessionStore()

    @Provides
    @Singleton
    fun provideFakeNotesStore(): FakeNotesStore = FakeNotesStore()

    @Provides
    @Singleton
    fun provideFakeHistoryStore(): FakeHistoryStore = FakeHistoryStore()

    @Provides
    @Singleton
    fun provideAuthRepository(
        sessionStore: FakeSessionStore,
    ): AuthRepository = object : AuthRepository {
        override suspend fun login(email: String, password: String): Result<User> {
            if (email == "fail@reqres.in") {
                return Result.Error(com.example.template.core.common.AppError.Unauthorized())
            }
            val name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
            sessionStore.save(token = "test-token", email = email, name = name)
            return Result.Success(User(email, name, "test-token"))
        }

        override suspend fun register(name: String, email: String, password: String): Result<User> {
            sessionStore.save(token = "test-token", email = email, name = name)
            return Result.Success(User(email, name, "test-token"))
        }
    }

    @Provides
    @Singleton
    fun provideSessionRepository(store: FakeSessionStore): SessionRepository =
        object : SessionRepository {
            override fun observeSession(): Flow<Session> = store.session
            override suspend fun getSession(): Session = store.session.value
            override suspend fun saveSession(token: String, email: String, name: String) {
                store.save(token, email, name)
            }
            override suspend fun clearSession() {
                store.clear()
            }
        }

    @Provides
    @Singleton
    fun provideNotesRepository(store: FakeNotesStore): NotesRepository =
        object : NotesRepository {
            override fun observeNotes(userEmail: String): Flow<List<Note>> =
                store.notes.map { list -> list.filter { it.userEmail == userEmail } }

            override suspend fun getNoteById(id: Long): Result<Note> {
                val note = store.notes.value.find { it.id == id }
                return if (note != null) Result.Success(note)
                else Result.Error(com.example.template.core.common.AppError.NotFound())
            }

            override suspend fun addNote(note: Note): Result<Long> {
                val id = store.nextId++
                store.notes.update { it + note.copy(id = id) }
                return Result.Success(id)
            }

            override suspend fun updateNote(note: Note): Result<Unit> {
                store.notes.update { list -> list.map { if (it.id == note.id) note else it } }
                return Result.Success(Unit)
            }

            override suspend fun deleteNote(note: Note): Result<Unit> {
                store.notes.update { list -> list.filterNot { it.id == note.id } }
                return Result.Success(Unit)
            }

            override suspend fun deleteNotesForUser(userEmail: String): Result<Unit> {
                store.notes.update { list -> list.filterNot { it.userEmail == userEmail } }
                return Result.Success(Unit)
            }
        }

    @Provides
    @Singleton
    fun provideHistoryRepository(store: FakeHistoryStore): HistoryRepository =
        object : HistoryRepository {
            override fun observeHistory(userEmail: String, limit: Int): Flow<List<HistoryItem>> =
                store.items.map { list ->
                    list.filter { it.userEmail == userEmail }
                        .sortedByDescending { it.timestamp }
                        .take(limit)
                }

            override suspend fun addEntry(item: HistoryItem) {
                val id = store.nextId++
                store.items.update { current ->
                    (listOf(item.copy(id = id)) + current)
                        .filter { it.userEmail == item.userEmail }
                        .sortedByDescending { it.timestamp }
                        .take(20) + current.filter { it.userEmail != item.userEmail }
                }
            }

            override suspend fun clearHistory(userEmail: String) {
                store.items.update { list -> list.filterNot { it.userEmail == userEmail } }
            }
        }
}

class FakeSessionStore {
    val session = MutableStateFlow(Session.Empty)

    fun save(token: String, email: String, name: String) {
        session.value = Session(token, email, name, true)
    }

    fun clear() {
        session.value = Session.Empty
    }

    fun seedLoggedIn(
        email: String = "eve.holt@reqres.in",
        name: String = "Eve",
        token: String = "token",
    ) {
        save(token, email, name)
    }
}

class FakeNotesStore {
    var nextId = 1L
    val notes = MutableStateFlow<List<Note>>(emptyList())
}

class FakeHistoryStore {
    var nextId = 1L
    val items = MutableStateFlow<List<HistoryItem>>(emptyList())
}
