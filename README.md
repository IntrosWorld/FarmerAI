# 🌾 Farmer AI Assistant - Offline Android App

An offline AI-powered farming assistant that runs entirely on Android devices using your trained PyTorch model.

## ✨ Features

- 🚀 **100% Offline** - No internet required after installation
- 💬 **Chat Interface** - Natural conversation with the AI
- ⚡ **Fast Inference** - 3-10 seconds per response
- 📦 **Small Size** - ~104 MB quantized model
- 🧠 **Smart** - Trained on 22,615+ agriculture Q&A pairs
- 🔒 **Private** - All processing happens on-device

## 📸 What It Does

Ask questions about:
- Crop management and planting times
- Pest control and disease prevention
- Soil health and fertilization
- Weather-related farming advice
- General agricultural practices

## 🚀 Quick Start

### 1. Install Flutter
If you don't have Flutter installed:
```bash
# Download from: https://docs.flutter.dev/get-started/install
```

### 2. Run the App
```bash
cd farmer_ai_app
flutter pub get
flutter run
```

### 3. Build APK (for distribution)
```bash
flutter build apk --release
```

The APK will be at: `build/app/outputs/flutter-apk/app-release.apk`

## 📁 Project Structure

```
farmer_ai_app/
├── lib/
│   └── main.dart                 # Flutter UI (chat interface)
│
├── android/app/src/main/kotlin/
│   ├── MainActivity.kt           # Flutter-Kotlin bridge
│   ├── ModelInference.kt         # PyTorch inference engine
│   └── BPETokenizer.kt           # GPT-2 tokenizer implementation
│
├── assets/                       # ✅ Model files (already copied)
│   ├── farmer_model_torchscript.pt  (104 MB)
│   ├── vocab.json                    (1 MB)
│   └── merges.txt                    (446 KB)
│
└── android/app/build.gradle      # PyTorch Mobile dependencies
```

## 🔧 Technical Details

### Model Architecture
- **Type**: GPT-style transformer (6 layers, 6 heads, 384 embedding)
- **Parameters**: ~50-60 million (quantized to INT8)
- **Context Window**: 128 tokens
- **Vocabulary**: 50,257 tokens (GPT-2 BPE)

### Platform Requirements
- **Android**: API 24+ (Android 7.0+)
- **RAM**: 100-200 MB during inference
- **Storage**: ~110 MB for model + app

### Dependencies
- **PyTorch Mobile**: 1.13.1 (lite version)
- **Flutter**: 3.0.0+
- **Kotlin**: 1.7.10

## 🧪 Example Questions

Try asking:
- "What is the best time to plant rice?"
- "How do I control pests in my crops?"
- "What causes yellowing of leaves?"
- "How can I improve soil fertility?"
- "What is crop rotation and why is it important?"
- "When should I water my crops?"

## ⚙️ Configuration

You can adjust the generation parameters in [lib/main.dart](lib/main.dart:58-62):

```dart
final String answer = await platform.invokeMethod('generateAnswer', {
  'question': question,
  'maxTokens': 150,      // Response length (50-200)
  'temperature': 0.8,    // Creativity (0.5-1.0)
  'topK': 40,           // Diversity (20-50)
});
```

**Tips:**
- Lower `temperature` (0.5-0.7) = more focused/factual
- Higher `temperature` (0.8-1.0) = more creative
- Lower `topK` (20-30) = more deterministic
- Higher `topK` (40-50) = more diverse

## 🎯 How It Works

1. **User Input** → Flutter UI captures question
2. **Method Channel** → Passes to Kotlin/Android
3. **Tokenization** → BPE tokenizer converts text → tokens
4. **Model Inference** → PyTorch runs the model
5. **Sampling** → Top-K sampling generates response
6. **Decoding** → Tokens → readable text
7. **Display** → Shows answer in chat UI

## 📊 Performance

| Metric | Value |
|--------|-------|
| First load time | 2-5 seconds |
| Per-query inference | 3-10 seconds |
| Memory usage | 100-200 MB |
| Model size | 104 MB |
| App size (total) | ~110-115 MB |

## 🛠️ Troubleshooting

### App crashes on launch
- Ensure Android API 24+ (check device)
- Try `flutter clean && flutter pub get`

### Model not loading
- Verify assets exist: `ls -lh assets/`
- Check file sizes match above
- Rebuild: `flutter build apk`

### Slow responses
- Use release build (not debug)
- Close background apps
- First query is slower (model loading)

### Out of memory
- Device needs 200+ MB free RAM
- Close other apps
- The model is already quantized (INT8)

## 🔄 Updating the Model

To use a different model:

1. Train your model and export to TorchScript
2. Replace `assets/farmer_model_torchscript.pt`
3. Update config if needed (in Kotlin files)
4. Rebuild: `flutter clean && flutter build apk`

## 📚 Documentation

- [SETUP.md](SETUP.md) - Detailed setup instructions
- [lib/main.dart](lib/main.dart) - Flutter UI code
- [ModelInference.kt](android/app/src/main/kotlin/com/example/farmer_ai_app/ModelInference.kt) - Inference engine
- [BPETokenizer.kt](android/app/src/main/kotlin/com/example/farmer_ai_app/BPETokenizer.kt) - Tokenizer implementation

## 🤝 Contributing

This is a demo/educational project showing how to:
- Run PyTorch models on Android
- Build offline AI apps with Flutter
- Implement BPE tokenization in Kotlin
- Create method channels for native integration

## 📄 License

- App code: MIT License
- PyTorch Mobile: BSD License
- Model: Based on your training (your license)

## 🎓 Learning Resources

- [PyTorch Mobile Docs](https://pytorch.org/mobile)
- [Flutter Platform Channels](https://docs.flutter.dev/platform-integration/platform-channels)
- [GPT-2 BPE Tokenizer](https://huggingface.co/docs/transformers/tokenizer_summary)

## ❓ FAQ

**Q: Does this need internet?**
A: No! Everything runs on-device after installation.

**Q: How accurate is it?**
A: Trained on 22,615 agriculture Q&As. Quality depends on your training.

**Q: Can I use this on iOS?**
A: Not yet, but PyTorch Mobile supports iOS. Would need Swift implementation.

**Q: Why is it slow?**
A: Running a 50M+ parameter model on mobile is computationally intensive. We've optimized with INT8 quantization.

**Q: Can I make it faster?**
A: Yes! Reduce model size, use smaller context window, or use a more powerful device.

---

**Built with:** Flutter + PyTorch Mobile + Kotlin + GPT Architecture

**Model trained on:** KisanVaani agriculture-qa-english-only dataset
