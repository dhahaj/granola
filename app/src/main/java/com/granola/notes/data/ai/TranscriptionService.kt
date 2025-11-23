package com.granola.notes.data.ai

/**
 * Interface for AI transcription and summarization services.
 * Implement this interface to integrate with your preferred AI service:
 * - OpenAI Whisper API
 * - Google Cloud Speech-to-Text
 * - Azure Cognitive Services
 * - Local ML models
 */
interface TranscriptionService {
    /**
     * Transcribe audio file to text
     * @param audioFilePath Path to the audio file
     * @return Transcribed text or null if failed
     */
    suspend fun transcribeAudio(audioFilePath: String): String?

    /**
     * Generate meeting summary from transcription
     * @param transcription The meeting transcription text
     * @return MeetingSummary with summary, action items, and key points
     */
    suspend fun generateSummary(transcription: String): MeetingSummary
}

data class MeetingSummary(
    val summary: String,
    val actionItems: List<String>,
    val keyPoints: List<String>
)
