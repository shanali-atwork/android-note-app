package com.example.template.domain.repository

import com.example.template.core.common.Result
import com.example.template.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(name: String, email: String, password: String): Result<User>
}
