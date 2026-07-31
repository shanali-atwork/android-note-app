package com.example.template.data.repository

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.data.local.db.NoteDao
import com.example.template.data.mapper.toDomain
import com.example.template.data.mapper.toEntity
import com.example.template.domain.model.Note
import com.example.template.domain.repository.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao,
) : NotesRepository {
    override fun observeNotes(userEmail: String): Flow<List<Note>> =
        noteDao.observeNotes(userEmail).map { list -> list.map { it.toDomain() } }

    override suspend fun getNoteById(id: Long): Result<Note> {
        val entity = noteDao.getById(id)
        return if (entity != null) {
            Result.Success(entity.toDomain())
        } else {
            Result.Error(AppError.NotFound("Note not found."))
        }
    }

    override suspend fun addNote(note: Note): Result<Long> = try {
        val id = noteDao.upsert(note.copy(id = 0).toEntity())
        Result.Success(id)
    } catch (e: Exception) {
        Result.Error(AppError.Unknown(e.message ?: "Failed to add note."))
    }

    override suspend fun updateNote(note: Note): Result<Unit> = try {
        noteDao.update(note.toEntity())
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(AppError.Unknown(e.message ?: "Failed to update note."))
    }

    override suspend fun deleteNote(note: Note): Result<Unit> = try {
        noteDao.delete(note.toEntity())
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(AppError.Unknown(e.message ?: "Failed to delete note."))
    }

    override suspend fun deleteNotesForUser(userEmail: String): Result<Unit> = try {
        noteDao.deleteByUser(userEmail)
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(AppError.Unknown(e.message ?: "Failed to delete notes."))
    }
}
