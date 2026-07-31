package com.example.template.data.repository

import com.example.template.data.local.datastore.SessionDataStore
import com.example.template.domain.model.Session
import com.example.template.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDataStore: SessionDataStore,
) : SessionRepository {
    override fun observeSession(): Flow<Session> = sessionDataStore.sessionFlow

    override suspend fun getSession(): Session = sessionDataStore.getSession()

    override suspend fun saveSession(token: String, email: String, name: String) {
        sessionDataStore.saveSession(token, email, name)
    }

    override suspend fun clearSession() {
        sessionDataStore.clearSession()
    }
}
