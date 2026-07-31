package com.example.template.data.mapper

import com.example.template.data.local.db.NoteEntity
import com.example.template.domain.model.Note

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    userEmail = userEmail,
    title = title,
    content = content,
    updatedAt = updatedAt,
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    userEmail = userEmail,
    title = title,
    content = content,
    updatedAt = updatedAt,
)
