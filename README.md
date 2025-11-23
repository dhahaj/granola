# Granola Notes - Meeting Recorder & Summarizer

A modern Android app for recording meetings, taking notes, and generating AI-powered summaries.

## Features

- **Audio Recording**: Record meetings with pause/resume functionality
- **Background Recording**: Continue recording in the background with foreground service
- **Note Taking**: Add timestamped notes during meetings
- **AI Transcription**: Automatic speech-to-text transcription (integration required)
- **AI Summaries**: Generate meeting summaries with key points and action items
- **Meeting Management**: View, search, and manage all your meeting recordings

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Clean Architecture
- **Database**: Room (SQLite)
- **Audio**: MediaRecorder API
- **Permissions**: Accompanist Permissions
- **Navigation**: Jetpack Navigation Compose
- **Async**: Kotlin Coroutines & Flow

## Requirements

- Android Studio Hedgehog | 2023.1.1 or newer
- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 34 (Android 14)
- Kotlin 1.9.20
- Gradle 8.4

## Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd granola
```

### 2. Open in Android Studio

- Open Android Studio
- Select "Open an Existing Project"
- Navigate to the cloned repository
- Wait for Gradle sync to complete

### 3. Build and Run

- Connect an Android device or start an emulator
- Click the "Run" button or press Shift+F10
- Grant required permissions when prompted

## Integrating AI Services

The app currently uses a placeholder transcription service. To enable real AI-powered transcription and summarization:

### Option 1: OpenAI Whisper + GPT

1. Add OpenAI SDK to `app/build.gradle.kts`:
```kotlin
implementation("com.aallam.openai:openai-client:3.5.0")
```

2. Create `local.properties` (never commit this!):
```properties
OPENAI_API_KEY=your_api_key_here
```

3. Create `OpenAITranscriptionService.kt`:
```kotlin
class OpenAITranscriptionService(apiKey: String) : TranscriptionService {
    private val client = OpenAI(apiKey)

    override suspend fun transcribeAudio(audioFilePath: String): String? {
        // Implement Whisper API call
    }

    override suspend fun generateSummary(transcription: String): MeetingSummary {
        // Implement GPT-4 API call
    }
}
```

4. Update `GranolaApplication.kt` to use your service

### Option 2: Google Cloud Speech-to-Text

1. Add Google Cloud SDK dependencies
2. Set up Google Cloud credentials
3. Implement TranscriptionService interface
4. Update GranolaApplication.kt

### Option 3: Assembly AI

1. Add Assembly AI SDK
2. Implement TranscriptionService interface with Assembly AI
3. Update GranolaApplication.kt

## Permissions

The app requires the following permissions:

- **RECORD_AUDIO**: Record meeting audio
- **FOREGROUND_SERVICE**: Continue recording in background
- **FOREGROUND_SERVICE_MICROPHONE**: Android 14+ microphone foreground service
- **POST_NOTIFICATIONS**: Show recording notifications (Android 13+)
- **INTERNET**: Connect to AI services (optional)

## Project Structure

```
com.granola.notes/
├── data/
│   ├── ai/                  # AI service interfaces and implementations
│   ├── dao/                 # Room DAOs
│   ├── database/            # Database and type converters
│   ├── model/               # Data models and entities
│   └── repository/          # Repository layer
├── service/
│   └── RecordingService.kt  # Foreground recording service
├── ui/
│   ├── navigation/          # Navigation setup
│   ├── screens/             # Compose screens
│   ├── components/          # Reusable UI components
│   └── theme/               # Material theme configuration
├── util/                    # Utility classes
├── viewmodel/               # ViewModels
├── GranolaApplication.kt    # Application class
└── MainActivity.kt          # Main activity

```

## Key Components

### RecordingService
Handles audio recording with MediaRecorder in a foreground service, supporting pause/resume.

### MeetingRepository
Manages all database operations for meetings and notes.

### TranscriptionService
Interface for AI transcription and summarization - implement with your preferred provider.

### Room Database
Stores meetings, notes, and AI-generated summaries locally.

## Building for Release

1. Create a keystore for signing
2. Update `app/build.gradle.kts` with signing configuration
3. Build release APK:
```bash
./gradlew assembleRelease
```

## Contributing

This is a personal project. Feel free to fork and customize for your needs.

## License

[Specify your license here]

## Troubleshooting

### Gradle Sync Failed
- Ensure you have JDK 17 installed
- Check your internet connection
- Invalidate caches and restart Android Studio

### Recording Not Working
- Ensure RECORD_AUDIO permission is granted
- Check microphone access in device settings
- Verify foreground service permission for Android 14+

### AI Services Not Working
- Verify your API key is correct
- Check internet connectivity
- Review API quota and billing

## Future Enhancements

- [ ] Speaker diarization (identify different speakers)
- [ ] Export meetings as PDF or text
- [ ] Cloud sync and backup
- [ ] Meeting categories and tags
- [ ] Advanced search with filters
- [ ] Share recordings and summaries
- [ ] Integration with calendar apps
- [ ] Real-time collaboration

## Support

For issues and questions, please create an issue in the repository.
