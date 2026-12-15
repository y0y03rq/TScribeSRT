# Subtitle Manager - Handoff Documentation

## Architecture Overview

This application is a clean, SubtitleX-inspired Android subtitle manager built with:
- **Kotlin** + **Jetpack Compose (Material 3)**
- **Room Database** for local persistence
- **Sherpa-ONNX** for offline ASR (SenseVoice integration)
- **Qwen OpenAI-compatible API** for translation
- **Foreground Service** for background transcription/translation

### Package Structure

```
com.subtitle.manager/
├── di/                    # Dependency injection (Hilt)
├── model/                 # Data models (Project, SubtitleItem)
├── database/              # Room database entities & DAOs
├── format/                # Subtitle parsers (SrtParser, VttParser)
├── client/                # ASR (SenseVoiceClient) & Translation (QwenClient)
├── repository/            # Repository layer bridging data & UI
├── service/               # Foreground service (TranscriptionTranslationService)
├── ui/                    # Jetpack Compose UI
│   ├── home/              # HomeScreen with import FAB
│   ├── editor/            # SubtitleEditorScreen with card list
│   ├── translation/       # TranslationBottomSheet
│   ├── settings/          # SettingsScreen with AI & Display sections
│   └── main/              # MainActivity
├── util/                  # Utility functions
└── theme/                 # Appearance theming (SubtitleX-inspired)
```

### Model Placement Paths

- **Assets**: `app/src/main/assets/sensevoice/` - SenseVoice ONNX model files
  - `Vad.onnx` - Voice activity detection model
  - `sensevoice.onnx` - Main SenseVoice model
- **Database**: `subtitle.db` - Room-generated SQLite database (auto-placed in app dir)
- **Qwen Config**: SharedPreferences or Room config table (see `SettingsViewModel.saveConfig()`)

### Qwen Configuration Steps

1. **Obtain Qwen API Key** from https://dashscope.aliyuncs.com/
2. **Set Base URL**: Typically `https://dashscope.aliyuncs.com/compatible/v1` for OpenAI-compatible endpoint
3. **Model Name**: Default is `qwen-2.5-32b-instruct`, can be changed to `qwen-max` or other variants
4. **In App**: Navigate to Settings → AI & Translation Engine
   - Enter Base URL in the "Base URL" field
   - Enter API Key in the "API Key" field
   - Select/enter Model Name
   - Set Default Target Language (e.g., "en" for English)
5. **Test Connection**: Use the "Test Connection" button to verify API credentials
6. **Restart App** after configuration changes

### Batch Translation Workflow

1. Load subtitle file (.srt or .vtt) via Home Screen → Import
2. Subtitle items appear in Editor Screen as cards
3. Open Translation Bottom Sheet
4. Select target language
5. Press "Translate" - Qwen API processes batch with timestamp preservation
6. Translated texts appear in-editor, editable if needed
7. Export as .srt or .vtt with original + translated lines

### Extension Roadmap

| Feature | Priority | Description |
|---------|----------|-------------|
| **Multi-language Support** | High | Auto-detect source language, translate to multiple target languages simultaneously |
| **Cloud Sync** | Medium | Sync projects and subtitle history across devices via Firebase/Supabase |
| **OCR Integration** | Medium | Extract subtitles from video frames/images using Tesseract + SenseVoice |
| **Advanced Styling** | Low | Per-subtitle styling, animated positioning, export to MP4 burn-in |
| **Voice Commands** | Low | Hands-free import, start/stop transcription via voice |
| **Timeline Editor** | Low | Fine-tune timestamps manually with drag-to-adjust interface |

### Building & Running

1. **Prerequisites**:
   - Android Studio Flamingo (2022.2.1) or newer
   - JDK 17
   - Android SDK 35 (Target) / 24 (Min)
   - ~500MB disk space for native libs

2. **First Build**:
   - Connect Android device or start emulator (API 24+)
   - Sync Gradle (`File → Sync Project with Gradle Files`)
   - Accept any native library downloads (sherpa-onnx, etc.)

3. **Running the App**:
   - Press "Run" ▶ in Android Studio
   - App launches on Home Screen
   - Grant storage permissions when prompted
   - Import .srt/.vtt files to test parsing

4. **Testing**:
   - Unit tests: `./gradlew test`
   - UI tests: `./gradlew connectedAndroidTest`
   - Debug transcription: Check Logcat for SenseVoice client output

### Known Limitations

- Qwen translation requires internet connection
- SenseVoice ASR is offline but requires ~200MB model storage
- No video playback surface (subtitle-only focus)
- Foreground notification visible during transcription (cannot be fully disabled)
- Large .srt files (>10,000 entries) may have parsing latency
