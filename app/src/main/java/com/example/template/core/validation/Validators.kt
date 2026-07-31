package com.example.template.core.validation

import com.example.template.core.common.Constants

object Validators {
    private val emailRegex = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email is required"
            !emailRegex.matches(trimmed) -> "Enter a valid email"
            else -> null
        }
    }

    fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < Constants.MIN_PASSWORD_LENGTH ->
            "Password must be at least ${Constants.MIN_PASSWORD_LENGTH} characters"
        else -> null
    }

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Name is required"
            trimmed.length < Constants.MIN_NAME_LENGTH ->
                "Name must be at least ${Constants.MIN_NAME_LENGTH} characters"
            else -> null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): String? = when {
        confirmPassword.isEmpty() -> "Confirm password is required"
        password != confirmPassword -> "Passwords do not match"
        else -> null
    }

    fun validateNoteTitle(title: String): String? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> "Title is required"
            else -> null
        }
    }
}
