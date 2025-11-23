package com.granola.notes

import android.app.Application
import com.granola.notes.data.database.AppDatabase

class GranolaApplication : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
        // Initialize any services or configurations here

        // For AI integration, replace PlaceholderTranscriptionService with your implementation:
        // 1. Add your AI service SDK to build.gradle.kts
        // 2. Create a new class implementing TranscriptionService
        // 3. Initialize it here with your API key
        // Example:
        // val apiKey = BuildConfig.OPENAI_API_KEY
        // transcriptionService = OpenAITranscriptionService(apiKey)
    }
}
