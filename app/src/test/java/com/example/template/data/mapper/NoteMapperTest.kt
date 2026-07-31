package com.example.template.data.mapper

import com.example.template.data.local.db.NoteEntity
import com.example.template.domain.model.Note
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class NoteMapperTest {

    @Test
    fun entityToDomain_mapsFields() {
        val entity = NoteEntity(
            id = 3,
            userEmail = "a@b.com",
            title = "Hello",
            content = "World",
            updatedAt = 100L,
        )
        val domain = entity.toDomain()
        assertThat(domain).isEqualTo(
            Note(id = 3, userEmail = "a@b.com", title = "Hello", content = "World", updatedAt = 100L)
        )
    }

    @Test
    fun domainToEntity_mapsFields() {
        val note = Note(
            id = 3,
            userEmail = "a@b.com",
            title = "Hello",
            content = "World",
            updatedAt = 100L,
        )
        assertThat(note.toEntity()).isEqualTo(
            NoteEntity(
                id = 3,
                userEmail = "a@b.com",
                title = "Hello",
                content = "World",
                updatedAt = 100L,
            )
        )
    }
}
