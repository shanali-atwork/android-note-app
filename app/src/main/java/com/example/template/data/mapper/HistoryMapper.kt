package com.example.template.data.mapper

import com.example.template.data.local.db.HistoryEntity
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem

fun HistoryEntity.toDomain(): HistoryItem = HistoryItem(
    id = id,
    userEmail = userEmail,
    action = runCatching { HistoryAction.valueOf(action) }.getOrDefault(HistoryAction.EDITED),
    noteTitle = noteTitle,
    noteId = noteId,
    timestamp = timestamp,
)

fun HistoryItem.toEntity(): HistoryEntity = HistoryEntity(
    id = id,
    userEmail = userEmail,
    action = action.name,
    noteTitle = noteTitle,
    noteId = noteId,
    timestamp = timestamp,
)
