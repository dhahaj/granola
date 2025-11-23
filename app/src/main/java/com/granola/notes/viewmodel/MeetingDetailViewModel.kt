package com.granola.notes.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.granola.notes.data.ai.MeetingSummary
import com.granola.notes.data.ai.TranscriptionService
import com.granola.notes.data.model.MeetingWithNotes
import com.granola.notes.data.model.Note
import com.granola.notes.data.repository.MeetingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MeetingDetailViewModel(
    private val repository: MeetingRepository,
    private val transcriptionService: TranscriptionService,
    private val meetingId: Long
) : ViewModel() {

    val meetingWithNotes: StateFlow<MeetingWithNotes?> = repository.getMeetingWithNotes(meetingId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _isGeneratingSummary = MutableStateFlow(false)
    val isGeneratingSummary: StateFlow<Boolean> = _isGeneratingSummary.asStateFlow()

    private val _isTranscribing = MutableStateFlow(false)
    val isTranscribing: StateFlow<Boolean> = _isTranscribing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun generateSummary() {
        viewModelScope.launch {
            try {
                val meeting = meetingWithNotes.value?.meeting ?: return@launch
                val audioPath = meeting.audioFilePath ?: return@launch

                // First transcribe if not already done
                if (meeting.transcription == null) {
                    _isTranscribing.value = true
                    val transcription = transcriptionService.transcribeAudio(audioPath)
                    _isTranscribing.value = false

                    if (transcription != null) {
                        repository.updateMeetingSummary(
                            meetingId = meetingId,
                            transcription = transcription,
                            summary = null,
                            actionItems = null,
                            keyPoints = null
                        )
                    } else {
                        _error.value = "Transcription failed"
                        return@launch
                    }
                }

                // Generate summary from transcription
                _isGeneratingSummary.value = true
                val transcription = meetingWithNotes.value?.meeting?.transcription ?: return@launch
                val summary = transcriptionService.generateSummary(transcription)

                repository.updateMeetingSummary(
                    meetingId = meetingId,
                    transcription = null,
                    summary = summary.summary,
                    actionItems = summary.actionItems,
                    keyPoints = summary.keyPoints
                )

                _isGeneratingSummary.value = false

            } catch (e: Exception) {
                _error.value = e.message
                _isGeneratingSummary.value = false
                _isTranscribing.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }
}
