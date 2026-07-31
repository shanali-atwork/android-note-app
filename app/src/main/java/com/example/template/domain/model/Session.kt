package com.example.template.domain.model

data class Session(
    val token: String,
    val email: String,
    val name: String,
    val isLoggedIn: Boolean,
) {
    val isValid: Boolean
        get() = isLoggedIn && token.isNotBlank() && email.isNotBlank()

    companion object {
        val Empty = Session(
            token = "",
            email = "",
            name = "",
            isLoggedIn = false,
        )
    }
}
