package com.example.template.data.repository

import com.example.template.core.common.Result
import com.example.template.data.remote.api.AuthApi
import com.example.template.domain.model.User
import com.example.template.domain.repository.AuthRepository
import com.example.template.domain.repository.SessionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val sessionRepository: SessionRepository,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        return when (val response = authApi.login(email, password)) {
            is Result.Success -> {
                val existing = sessionRepository.getSession()
                val name = when {
                    existing.email.equals(email, ignoreCase = true) && existing.name.isNotBlank() ->
                        existing.name
                    else -> email.substringBefore("@").replaceFirstChar { it.uppercase() }
                }
                sessionRepository.saveSession(
                    token = response.data.token,
                    email = email,
                    name = name,
                )
                Result.Success(
                    data = User(email = email, name = name, token = response.data.token),
                    statusCode = response.statusCode,
                )
            }
            is Result.Error -> response
        }
    }

    override suspend fun register(name: String, email: String, password: String): Result<User> {
        return when (val response = authApi.register(email, password)) {
            is Result.Success -> {
                sessionRepository.saveSession(
                    token = response.data.token,
                    email = email,
                    name = name,
                )
                Result.Success(
                    data = User(email = email, name = name, token = response.data.token),
                    statusCode = response.statusCode,
                )
            }
            is Result.Error -> response
        }
    }
}
