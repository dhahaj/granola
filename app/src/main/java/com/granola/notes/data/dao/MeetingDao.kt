package com.granola.notes.data.dao

import androidx.room.*
import com.granola.notes.data.model.Meeting
import com.granola.notes.data.model.MeetingWithNotes
import kotlinx.coroutines.flow.Flow

@Dao
interface MeetingDao {
    @Query("SELECT * FROM meetings ORDER BY date DESC")
    fun getAllMeetings(): Flow<List<Meeting>>

    @Query("SELECT * FROM meetings WHERE id = :meetingId")
    fun getMeetingById(meetingId: Long): Flow<Meeting?>

    @Transaction
    @Query("SELECT * FROM meetings WHERE id = :meetingId")
    fun getMeetingWithNotes(meetingId: Long): Flow<MeetingWithNotes?>

    @Transaction
    @Query("SELECT * FROM meetings ORDER BY date DESC")
    fun getAllMeetingsWithNotes(): Flow<List<MeetingWithNotes>>

    @Query("SELECT * FROM meetings WHERE isRecording = 1 LIMIT 1")
    suspend fun getActiveMeeting(): Meeting?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeeting(meeting: Meeting): Long

    @Update
    suspend fun updateMeeting(meeting: Meeting)

    @Delete
    suspend fun deleteMeeting(meeting: Meeting)

    @Query("DELETE FROM meetings WHERE id = :meetingId")
    suspend fun deleteMeetingById(meetingId: Long)

    @Query("SELECT * FROM meetings WHERE title LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%'")
    fun searchMeetings(query: String): Flow<List<Meeting>>
}
