package com.example.template.domain.usecase.auth

import com.example.template.core.common.AppError
import com.example.template.core.common.Result
import com.example.template.core.validation.Validators
import com.example.template.domain.model.User
import com.example.template.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): Result<User> {
        Validators.validateName(name)?.let {
            return Result.Error(AppError.Validation(it))
        }
        Validators.validateEmail(email)?.let {
            return Result.Error(AppError.Validation(it))
        }
        Validators.validatePassword(password)?.let {
            return Result.Error(AppError.Validation(it))
        }
        Validators.validateConfirmPassword(password, confirmPassword)?.let {
            return Result.Error(AppError.Validation(it))
        }
        return authRepository.register(name.trim(), email.trim(), password)
    }
}
