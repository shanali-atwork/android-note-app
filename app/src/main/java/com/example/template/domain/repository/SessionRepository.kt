package com.example.template.domain.repository

import com.example.template.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(): Flow<Session>
    suspend fun getSession(): Session
    suspend fun saveSession(token: String, email: String, name: String)
    suspend fun clearSession()
}
