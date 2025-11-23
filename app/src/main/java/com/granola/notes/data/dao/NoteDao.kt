package com.granola.notes.data.dao

import androidx.room.*
import com.granola.notes.data.model.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE meetingId = :meetingId ORDER BY timestampMillis ASC")
    fun getNotesForMeeting(meetingId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :noteId")
    suspend fun getNoteById(noteId: Long): Note?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("DELETE FROM notes WHERE meetingId = :meetingId")
    suspend fun deleteNotesForMeeting(meetingId: Long)
}
