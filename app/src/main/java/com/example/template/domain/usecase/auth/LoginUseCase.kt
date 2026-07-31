package com.example.template.domain.usecase.auth

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.model.User
import com.example.template.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        Validators.validateEmail(email)?.let {
            return Result.Error(AppError.Validation(it))
        }
        Validators.validatePassword(password)?.let {
            return Result.Error(AppError.Validation(it))
        }
        return authRepository.login(email.trim(), password)
    }
}
