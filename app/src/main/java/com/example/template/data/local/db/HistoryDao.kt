package com.example.template.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query(
        """
        SELECT * FROM history
        WHERE userEmail = :userEmail
        ORDER BY timestamp DESC
        LIMIT :limit
        """
    )
    fun observeHistory(userEmail: String, limit: Int): Flow<List<HistoryEntity>>

    @Insert
    suspend fun insert(entity: HistoryEntity): Long

    @Query("DELETE FROM history WHERE userEmail = :userEmail")
    suspend fun clearForUser(userEmail: String)

    @Query(
        """
        DELETE FROM history
        WHERE userEmail = :userEmail
          AND id NOT IN (
            SELECT id FROM history
            WHERE userEmail = :userEmail
            ORDER BY timestamp DESC
            LIMIT :keep
          )
        """
    )
    suspend fun trimToLimit(userEmail: String, keep: Int)
}
