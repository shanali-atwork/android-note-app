package com.example.template.data.mapper

import com.example.template.data.local.db.HistoryEntity
import com.example.template.domain.model.HistoryAction
import com.example.template.domain.model.HistoryItem
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class HistoryMapperTest {

    @Test
    fun entityToDomain_mapsFields() {
        val entity = HistoryEntity(
            id = 9,
            userEmail = "a@b.com",
            action = "ADDED",
            noteTitle = "Hello",
            noteId = 3,
            timestamp = 100L,
        )
        assertThat(entity.toDomain()).isEqualTo(
            HistoryItem(
                id = 9,
                userEmail = "a@b.com",
                action = HistoryAction.ADDED,
                noteTitle = "Hello",
                noteId = 3,
                timestamp = 100L,
            )
        )
    }

    @Test
    fun entityToDomain_unknownAction_defaultsToEdited() {
        val entity = HistoryEntity(
            id = 1,
            userEmail = "a@b.com",
            action = "WEIRD",
            noteTitle = "X",
            noteId = null,
            timestamp = 1L,
        )
        assertThat(entity.toDomain().action).isEqualTo(HistoryAction.EDITED)
    }

    @Test
    fun domainToEntity_mapsFields() {
        val item = HistoryItem(
            id = 9,
            userEmail = "a@b.com",
            action = HistoryAction.DELETED,
            noteTitle = "Bye",
            noteId = 4,
            timestamp = 50L,
        )
        assertThat(item.toEntity()).isEqualTo(
            HistoryEntity(
                id = 9,
                userEmail = "a@b.com",
                action = "DELETED",
                noteTitle = "Bye",
                noteId = 4,
                timestamp = 50L,
            )
        )
    }
}
