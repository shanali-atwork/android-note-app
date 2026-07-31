package com.example.template.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val action: String,
    val noteTitle: String,
    val noteId: Long? = null,
    val timestamp: Long,
)
