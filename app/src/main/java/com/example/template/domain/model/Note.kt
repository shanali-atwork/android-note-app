package com.example.template.domain.model

data class Note(
    val id: Long = 0,
    val userEmail: String,
    val title: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis(),
)
