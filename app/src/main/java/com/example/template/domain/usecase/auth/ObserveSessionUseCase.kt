package com.example.template.domain.usecase.auth

import com.example.template.domain.model.Session
import com.example.template.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
) {
    operator fun invoke(): Flow<Session> = sessionRepository.observeSession()
}
