package com.granola.notes.viewmodel

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.granola.notes.data.ai.TranscriptionService
import com.granola.notes.data.repository.MeetingRepository
import com.granola.notes.service.RecordingService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecordingViewModel(
    private val repository: MeetingRepository,
    private val transcriptionService: TranscriptionService
) : ViewModel() {

    private var recordingService: RecordingService? = null
    private var currentMeetingId: Long? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _recordingDuration = MutableStateFlow(0L)
    val recordingDuration: StateFlow<Long> = _recordingDuration.asStateFlow()

    private val _meetingTitle = MutableStateFlow("")
    val meetingTitle: StateFlow<String> = _meetingTitle.asStateFlow()

    private val _currentNote = MutableStateFlow("")
    val currentNote: StateFlow<String> = _currentNote.asStateFlow()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RecordingService.RecordingBinder
            recordingService = binder.getService()
            updateRecordingState()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            recordingService = null
        }
    }

    fun bindService(context: Context) {
        val intent = Intent(context, RecordingService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun unbindService(context: Context) {
        try {
            context.unbindService(serviceConnection)
        } catch (e: Exception) {
            // Service was not bound
        }
    }

    fun setMeetingTitle(title: String) {
        _meetingTitle.value = title
    }

    fun setCurrentNote(note: String) {
        _currentNote.value = note
    }

    fun startRecording(context: Context) {
        viewModelScope.launch {
            val title = _meetingTitle.value.ifBlank { "Meeting ${System.currentTimeMillis()}" }
            val meetingId = repository.createMeeting(title)
            currentMeetingId = meetingId

            val intent = Intent(context, RecordingService::class.java).apply {
                action = RecordingService.ACTION_START_RECORDING
                putExtra(RecordingService.EXTRA_MEETING_ID, meetingId.toString())
            }
            context.startForegroundService(intent)

            _isRecording.value = true
            startDurationTimer()
        }
    }

    fun pauseRecording(context: Context) {
        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_PAUSE_RECORDING
        }
        context.startService(intent)
        _isPaused.value = true
    }

    fun resumeRecording(context: Context) {
        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_RESUME_RECORDING
        }
        context.startService(intent)
        _isPaused.value = false
    }

    fun stopRecording(context: Context) {
        viewModelScope.launch {
            val intent = Intent(context, RecordingService::class.java).apply {
                action = RecordingService.ACTION_STOP_RECORDING
            }
            context.startService(intent)

            val duration = _recordingDuration.value
            currentMeetingId?.let { id ->
                recordingService?.stopRecording()?.let { filePath ->
                    repository.finishRecording(id, filePath, duration)
                }
            }

            _isRecording.value = false
            _isPaused.value = false
            _recordingDuration.value = 0
            _meetingTitle.value = ""
            currentMeetingId = null
        }
    }

    fun addNote() {
        viewModelScope.launch {
            val note = _currentNote.value
            if (note.isNotBlank() && currentMeetingId != null) {
                repository.addNoteToMeeting(
                    currentMeetingId!!,
                    note,
                    _recordingDuration.value
                )
                _currentNote.value = ""
            }
        }
    }

    private fun updateRecordingState() {
        viewModelScope.launch {
            while (recordingService != null) {
                _isRecording.value = recordingService?.isCurrentlyRecording() ?: false
                _isPaused.value = recordingService?.isCurrentlyPaused() ?: false
                if (_isRecording.value) {
                    _recordingDuration.value = recordingService?.getRecordingDuration() ?: 0
                }
                delay(100)
            }
        }
    }

    private fun startDurationTimer() {
        viewModelScope.launch {
            while (_isRecording.value) {
                if (!_isPaused.value) {
                    _recordingDuration.value = recordingService?.getRecordingDuration() ?: 0
                }
                delay(100)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        recordingService = null
    }
}
