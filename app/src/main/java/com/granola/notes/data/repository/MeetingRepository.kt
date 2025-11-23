package com.granola.notes.data.repository

import com.granola.notes.data.dao.MeetingDao
import com.granola.notes.data.dao.NoteDao
import com.granola.notes.data.model.Meeting
import com.granola.notes.data.model.MeetingWithNotes
import com.granola.notes.data.model.Note
import kotlinx.coroutines.flow.Flow
import java.util.Date

class MeetingRepository(
    private val meetingDao: MeetingDao,
    private val noteDao: NoteDao
) {
    // Meeting operations
    fun getAllMeetings(): Flow<List<Meeting>> = meetingDao.getAllMeetings()

    fun getMeetingById(meetingId: Long): Flow<Meeting?> = meetingDao.getMeetingById(meetingId)

    fun getMeetingWithNotes(meetingId: Long): Flow<MeetingWithNotes?> =
        meetingDao.getMeetingWithNotes(meetingId)

    fun getAllMeetingsWithNotes(): Flow<List<MeetingWithNotes>> =
        meetingDao.getAllMeetingsWithNotes()

    suspend fun getActiveMeeting(): Meeting? = meetingDao.getActiveMeeting()

    suspend fun insertMeeting(meeting: Meeting): Long = meetingDao.insertMeeting(meeting)

    suspend fun updateMeeting(meeting: Meeting) = meetingDao.updateMeeting(meeting)

    suspend fun deleteMeeting(meeting: Meeting) = meetingDao.deleteMeeting(meeting)

    suspend fun deleteMeetingById(meetingId: Long) = meetingDao.deleteMeetingById(meetingId)

    fun searchMeetings(query: String): Flow<List<Meeting>> = meetingDao.searchMeetings(query)

    // Note operations
    fun getNotesForMeeting(meetingId: Long): Flow<List<Note>> =
        noteDao.getNotesForMeeting(meetingId)

    suspend fun getNoteById(noteId: Long): Note? = noteDao.getNoteById(noteId)

    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)

    suspend fun updateNote(note: Note) = noteDao.updateNote(note)

    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)

    suspend fun deleteNotesForMeeting(meetingId: Long) = noteDao.deleteNotesForMeeting(meetingId)

    // Combined operations
    suspend fun createMeeting(title: String): Long {
        val meeting = Meeting(
            title = title,
            date = Date(),
            isRecording = true
        )
        return insertMeeting(meeting)
    }

    suspend fun finishRecording(
        meetingId: Long,
        audioFilePath: String,
        durationMillis: Long
    ) {
        val meeting = meetingDao.getMeetingById(meetingId).let { flow ->
            var result: Meeting? = null
            flow.collect { result = it }
            result
        }
        meeting?.let {
            updateMeeting(
                it.copy(
                    audioFilePath = audioFilePath,
                    durationMillis = durationMillis,
                    isRecording = false,
                    updatedAt = Date()
                )
            )
        }
    }

    suspend fun addNoteToMeeting(meetingId: Long, content: String, timestampMillis: Long): Long {
        val note = Note(
            meetingId = meetingId,
            content = content,
            timestampMillis = timestampMillis
        )
        return insertNote(note)
    }

    suspend fun updateMeetingSummary(
        meetingId: Long,
        transcription: String?,
        summary: String?,
        actionItems: List<String>?,
        keyPoints: List<String>?
    ) {
        val meeting = meetingDao.getMeetingById(meetingId).let { flow ->
            var result: Meeting? = null
            flow.collect { result = it }
            result
        }
        meeting?.let {
            updateMeeting(
                it.copy(
                    transcription = transcription ?: it.transcription,
                    summary = summary ?: it.summary,
                    actionItems = actionItems ?: it.actionItems,
                    keyPoints = keyPoints ?: it.keyPoints,
                    updatedAt = Date()
                )
            )
        }
    }
}
