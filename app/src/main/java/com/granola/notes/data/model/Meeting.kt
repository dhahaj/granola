package com.granola.notes.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "meetings")
data class Meeting(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val date: Date,
    val durationMillis: Long = 0,
    val audioFilePath: String? = null,
    val transcription: String? = null,
    val summary: String? = null,
    val actionItems: List<String> = emptyList(),
    val keyPoints: List<String> = emptyList(),
    val isRecording: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)
