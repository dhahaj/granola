package com.granola.notes.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class MeetingWithNotes(
    @Embedded val meeting: Meeting,
    @Relation(
        parentColumn = "id",
        entityColumn = "meetingId"
    )
    val notes: List<Note> = emptyList()
)
