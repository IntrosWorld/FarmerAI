# Farmer AI App Setup Instructions

## 📋 Overview
This Flutter app runs your trained PyTorch model offline on Android devices for farmer Q&A.

## 🔧 Prerequisites
- Flutter SDK (3.0.0 or higher)
- Android Studio
- Android device/emulator (API 24+)

## 📦 Setup Steps

### 1. Copy Model Files to Assets

Create the assets directory and copy your model files:

```bash
# Create assets directory
mkdir -p farmer_ai_app/assets

# Copy the model files from the files directory
copy files\farmer_model_torchscript.pt farmer_ai_app\assets\
copy files\vocab.json farmer_ai_app\assets\
copy files\merges.txt farmer_ai_app\assets\
```

**Important**: The assets directory should contain these 3 files:
- `farmer_model_torchscript.pt` (~40-60 MB)
- `vocab.json` (~1 MB)
- `merges.txt` (~456 KB)

### 2. Install Flutter Dependencies

```bash
cd farmer_ai_app
flutter pub get
```

### 3. Build and Run

```bash
# For debug build
flutter run

# For release build
flutter build apk --release
```

The release APK will be at: `build/app/outputs/flutter-apk/app-release.apk`

## 🏗️ Project Structure

```
farmer_ai_app/
├── lib/
│   └── main.dart                 # Flutter UI (chat interface)
├── android/
│   └── app/
│       ├── build.gradle          # PyTorch Mobile dependencies
│       └── src/main/kotlin/
│           ├── MainActivity.kt   # Method channel bridge
│           ├── ModelInference.kt # PyTorch inference engine
│           └── BPETokenizer.kt   # GPT-2 tokenizer
├── assets/                       # Model files (YOU NEED TO COPY HERE)
│   ├── farmer_model_torchscript.pt
│   ├── vocab.json
│   └── merges.txt
└── pubspec.yaml                  # Flutter config
```

## 🧪 Testing

Sample questions to test:
- "What is the best time to plant rice?"
- "How do I control pests in my crops?"
- "What causes yellowing of leaves in plants?"
- "How can I improve soil fertility?"
- "What is crop rotation?"

## 🔍 Troubleshooting

### Model file not found
- Ensure files are in `farmer_ai_app/assets/`
- Run `flutter clean` and rebuild

### Out of memory
- The model uses ~40-60 MB of RAM
- Close other apps on device
- Use release build (not debug)

### Slow inference
- First run loads model (~2-5 seconds)
- Subsequent queries are faster (~3-10 seconds per response)
- Use release build for better performance

## ⚙️ Customization

You can adjust inference parameters in `lib/main.dart`:

```dart
final String answer = await platform.invokeMethod('generateAnswer', {
  'question': question,
  'maxTokens': 150,      // Max response length (50-200)
  'temperature': 0.8,    // Randomness (0.7-1.0)
  'topK': 40,           // Diversity (20-50)
});
```

## 📱 App Features

- ✅ Fully offline (no internet required)
- ✅ Chat-based UI
- ✅ Fast inference (~3-10 seconds)
- ✅ Small model size (~60 MB)
- ✅ Supports all farming-related questions
- ✅ Context-aware responses

## 🚀 Performance

- **Model size**: ~40-60 MB (INT8 quantized)
- **RAM usage**: ~60-100 MB
- **Inference time**: 3-10 seconds per response
- **Min Android**: API 24 (Android 7.0)
- **Recommended**: API 28+ for better performance

## 📄 License

This project uses:
- PyTorch Mobile (BSD License)
- Flutter (BSD License)
- Your trained model (your license)
