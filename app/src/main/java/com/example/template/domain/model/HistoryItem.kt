package com.example.template.domain.model

enum class HistoryAction {
    ADDED,
    EDITED,
    DELETED,
}

data class HistoryItem(
    val id: Long = 0,
    val userEmail: String,
    val action: HistoryAction,
    val noteTitle: String,
    val noteId: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
)
