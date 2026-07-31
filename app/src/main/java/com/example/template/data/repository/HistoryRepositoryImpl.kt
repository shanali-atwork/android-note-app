package com.example.template.data.repository

import com.example.template.core.common.Constants
import com.example.template.data.local.db.HistoryDao
import com.example.template.data.mapper.toDomain
import com.example.template.data.mapper.toEntity
import com.example.template.domain.model.HistoryItem
import com.example.template.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
) : HistoryRepository {
    override fun observeHistory(userEmail: String, limit: Int): Flow<List<HistoryItem>> =
        historyDao.observeHistory(userEmail, limit).map { list -> list.map { it.toDomain() } }

    override suspend fun addEntry(item: HistoryItem) {
        historyDao.insert(item.copy(id = 0).toEntity())
        historyDao.trimToLimit(item.userEmail, Constants.MAX_HISTORY_ITEMS)
    }

    override suspend fun clearHistory(userEmail: String) {
        historyDao.clearForUser(userEmail)
    }
}
