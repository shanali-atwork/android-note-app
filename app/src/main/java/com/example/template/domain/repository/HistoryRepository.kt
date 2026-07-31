package com.example.template.domain.repository

import com.example.template.domain.model.HistoryItem
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeHistory(userEmail: String, limit: Int = 20): Flow<List<HistoryItem>>
    suspend fun addEntry(item: HistoryItem)
    suspend fun clearHistory(userEmail: String)
}
