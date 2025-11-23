package com.granola.notes.data.ai

import kotlinx.coroutines.delay

/**
 * Placeholder implementation of TranscriptionService.
 * Replace this with your actual AI service implementation.
 *
 * To integrate a real service:
 * 1. Add the API dependency to build.gradle.kts (e.g., OpenAI, Google Cloud)
 * 2. Create a new class implementing TranscriptionService
 * 3. Add your API key to local.properties
 * 4. Update GranolaApplication to use your implementation
 *
 * Example implementations:
 * - OpenAI Whisper: https://platform.openai.com/docs/guides/speech-to-text
 * - Google Cloud: https://cloud.google.com/speech-to-text/docs
 * - Assembly AI: https://www.assemblyai.com/docs
 */
class PlaceholderTranscriptionService : TranscriptionService {

    override suspend fun transcribeAudio(audioFilePath: String): String {
        // Simulate API call delay
        delay(2000)

        return """
            [Placeholder Transcription]

            This is a placeholder transcription. To enable real transcription:

            1. Choose your AI provider (OpenAI, Google Cloud, Assembly AI, etc.)
            2. Add their SDK to build.gradle.kts
            3. Implement TranscriptionService with your provider
            4. Update the service in GranolaApplication

            Audio file: $audioFilePath
        """.trimIndent()
    }

    override suspend fun generateSummary(transcription: String): MeetingSummary {
        // Simulate API call delay
        delay(1500)

        return MeetingSummary(
            summary = """
                [Placeholder Summary]

                This meeting covered various topics and discussions.
                To enable AI-powered summaries, integrate your preferred AI service.

                Recommended services:
                • OpenAI GPT-4 for comprehensive summaries
                • Google Cloud AI for enterprise features
                • Claude API for detailed analysis

                The summary will automatically extract key points and action items
                from your meeting transcription.
            """.trimIndent(),
            actionItems = listOf(
                "[Placeholder] Integrate AI service",
                "[Placeholder] Add API credentials",
                "[Placeholder] Test transcription"
            ),
            keyPoints = listOf(
                "[Placeholder] Set up AI integration",
                "[Placeholder] Configure API keys",
                "[Placeholder] Implement custom logic"
            )
        )
    }
}
