package com.example.template.domain.repository

import com.example.template.core.common.Result
import com.example.template.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NotesRepository {
    fun observeNotes(userEmail: String): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Result<Note>
    suspend fun addNote(note: Note): Result<Long>
    suspend fun updateNote(note: Note): Result<Unit>
    suspend fun deleteNote(note: Note): Result<Unit>
    suspend fun deleteNotesForUser(userEmail: String): Result<Unit>
}
