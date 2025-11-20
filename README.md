# Farmer AI Assistant

A production-ready offline AI assistant for agriculture, running entirely on Android devices using PyTorch Mobile. Provides intelligent farming guidance without requiring internet connectivity.

## Overview

Farmer AI Assistant is an enterprise-grade mobile application that delivers agricultural expertise through an on-device language model. The system processes natural language queries and generates contextually relevant responses for farming-related questions, ensuring data privacy and accessibility in areas with limited connectivity.

## Key Features

- **Complete Offline Functionality** - All inference occurs locally on the device
- **Real-time Conversational Interface** - Natural language processing with chat-based UI
- **Optimized Performance** - 3-10 second response time with INT8 quantization
- **Resource Efficient** - 104 MB quantized model with minimal memory footprint
- **Comprehensive Knowledge Base** - Trained on 22,615+ curated agriculture Q&A pairs
- **Privacy-First Architecture** - Zero data transmission, complete on-device processing

## Use Cases

The application provides expert guidance across multiple agricultural domains:

- Crop management strategies and optimal planting schedules
- Integrated pest management and disease prevention protocols
- Soil health assessment and fertilization recommendations
- Weather-adaptive farming techniques
- Sustainable agricultural practices and crop rotation systems

## Technical Specifications

### Model Architecture

- **Framework**: GPT-style transformer decoder
- **Configuration**: 6 layers, 6 attention heads, 384-dimensional embeddings
- **Parameter Count**: Approximately 50-60 million (post-quantization)
- **Context Length**: 128 tokens
- **Tokenization**: GPT-2 Byte-Pair Encoding (50,257 vocabulary size)
- **Optimization**: INT8 dynamic quantization for mobile deployment

### System Requirements

**Android Platform**
- Minimum API Level: 24 (Android 7.0 Nougat)
- Recommended RAM: 2GB+ (100-200 MB active usage)
- Storage: 110-115 MB total installation size

**Development Dependencies**
- PyTorch Mobile: 1.13.1 (lite interpreter)
- Flutter SDK: 3.0.0 or higher
- Kotlin: 1.7.10+
- Gradle: 7.0+

## Installation

### Prerequisites

Ensure Flutter is installed on your development machine:

```bash
# Verify Flutter installation
flutter doctor

# If not installed, download from:
# https://docs.flutter.dev/get-started/install
```

### Development Setup

```bash
# Clone the repository
git clone https://github.com/IntrosWorld/FarmerAI.git
cd FarmerAI

# Install dependencies
flutter pub get

# Run on connected device/emulator
flutter run
```

### Production Build

```bash
# Generate release APK
flutter build apk --release

# Output location:
# build/app/outputs/flutter-apk/app-release.apk

# For app bundle (Google Play):
flutter build appbundle --release
```

## Project Structure

```
farmer_ai_app/
├── lib/
│   └── main.dart                          # Flutter UI layer
│
├── android/app/src/main/kotlin/com/example/farmer_ai_app/
│   ├── MainActivity.kt                    # Platform channel bridge
│   ├── ModelInference.kt                  # PyTorch inference engine
│   └── BPETokenizer.kt                    # GPT-2 tokenizer implementation
│
├── assets/                                # Model artifacts (gitignored)
│   ├── farmer_model_torchscript.pt        # TorchScript model (104 MB)
│   ├── vocab.json                         # BPE vocabulary (1 MB)
│   └── merges.txt                         # BPE merge rules (446 KB)
│
└── android/app/build.gradle               # PyTorch Mobile dependencies
```

## Architecture

### Data Flow

1. **Input Layer** - Flutter UI captures user query
2. **Platform Channel** - Bidirectional communication between Dart and Kotlin
3. **Tokenization** - BPE encoder converts text to token IDs
4. **Inference Engine** - PyTorch Mobile executes forward pass
5. **Sampling Strategy** - Top-K nucleus sampling for response generation
6. **Decoding** - Token IDs converted back to natural language
7. **Presentation** - Response displayed in chat interface

### Performance Metrics

| Metric                    | Value          |
|---------------------------|----------------|
| Cold start latency        | 2-5 seconds    |
| Inference time (per query)| 3-10 seconds   |
| Memory consumption        | 100-200 MB     |
| Model size (disk)         | 104 MB         |
| Application package size  | 110-115 MB     |

## Configuration

Generation parameters can be tuned in `lib/main.dart`:

```dart
final String answer = await platform.invokeMethod('generateAnswer', {
  'question': question,
  'maxTokens': 150,      // Output length: 50-200 recommended
  'temperature': 0.8,    // Sampling temperature: 0.5-1.0
  'topK': 40,           // Top-K filtering: 20-50 optimal
});
```

### Parameter Guidelines

**Temperature (0.5 - 1.0)**
- Lower values (0.5-0.7): More deterministic, factual responses
- Higher values (0.8-1.0): Increased creativity and diversity

**Top-K (20 - 50)**
- Lower values (20-30): More focused, conservative generation
- Higher values (40-50): Broader token selection, diverse outputs

**Max Tokens (50 - 200)**
- Shorter responses: Faster inference, concise answers
- Longer responses: More detailed explanations, higher latency

## Example Queries

```
Query: "What is the optimal planting window for rice cultivation?"
Query: "How can I implement integrated pest management for wheat?"
Query: "What are the indicators of nitrogen deficiency in crops?"
Query: "Explain the benefits of crop rotation in sustainable farming"
Query: "What irrigation schedule should I follow during monsoon season?"
Query: "How do I manage post-harvest storage to minimize losses?"
```

## Troubleshooting

### Application Crashes on Launch

**Diagnosis**: Incompatible Android version or corrupted installation

**Resolution**:
```bash
flutter clean
flutter pub get
flutter build apk --release
```

Verify device meets minimum API 24 requirement.

### Model Loading Failures

**Diagnosis**: Missing or corrupted model assets

**Resolution**:
```bash
# Verify asset integrity
ls -lh assets/
# Expected: farmer_model_torchscript.pt (104 MB)

# Ensure model file is not gitignored
git check-ignore -v assets/farmer_model_torchscript.pt
```

### Performance Degradation

**Diagnosis**: Debug build or insufficient resources

**Resolution**:
- Use release builds for production performance
- Close background applications to free RAM
- Note: First query includes model loading overhead

### Memory Constraints

**Diagnosis**: Device RAM limitations

**Resolution**:
- Ensure 200+ MB free RAM before launch
- Model is pre-optimized with INT8 quantization
- Consider smaller model variant for low-end devices

## Model Update Procedure

To deploy a different trained model:

1. **Export Model**: Convert trained PyTorch model to TorchScript format
   ```python
   traced_model = torch.jit.trace(model, example_input)
   traced_model.save("farmer_model_torchscript.pt")
   ```

2. **Replace Asset**: Update `assets/farmer_model_torchscript.pt`

3. **Update Configuration**: Modify inference parameters in `ModelInference.kt` if architecture changes

4. **Rebuild Application**:
   ```bash
   flutter clean
   flutter build apk --release
   ```

## Documentation

- [SETUP.md](SETUP.md) - Comprehensive installation guide
- [ARCHITECTURE.md](ARCHITECTURE.md) - System design documentation
- [lib/main.dart](lib/main.dart) - Flutter UI implementation
- [ModelInference.kt](android/app/src/main/kotlin/com/example/farmer_ai_app/ModelInference.kt) - Inference engine
- [BPETokenizer.kt](android/app/src/main/kotlin/com/example/farmer_ai_app/BPETokenizer.kt) - Tokenization logic

## Development

### Technical Stack

- **Frontend**: Flutter/Dart for cross-platform UI
- **Backend**: Kotlin for native Android integration
- **ML Framework**: PyTorch Mobile (lite interpreter)
- **Tokenization**: Custom BPE implementation
- **Architecture**: Platform channels for native communication

### Key Implementation Details

This project demonstrates:
- Production deployment of PyTorch models on mobile devices
- Efficient BPE tokenization in Kotlin
- Flutter-Kotlin bidirectional communication via platform channels
- Memory-efficient inference with quantized models
- Offline-first mobile AI architecture

## License

- Application Code: MIT License
- PyTorch Mobile: BSD-3-Clause License
- Model Weights: Custom license (based on training data rights)

## References

- [PyTorch Mobile Documentation](https://pytorch.org/mobile)
- [Flutter Platform Channels](https://docs.flutter.dev/platform-integration/platform-channels)
- [GPT-2 Tokenization](https://huggingface.co/docs/transformers/tokenizer_summary)
- [Model Quantization Guide](https://pytorch.org/docs/stable/quantization.html)

## Frequently Asked Questions

**Q: Does this application require internet connectivity?**

A: No. All model inference and processing occurs entirely on-device. Internet is only required for initial app installation.

**Q: What is the expected accuracy of responses?**

A: The model is trained on 22,615 curated agriculture Q&A pairs. Response quality depends on training data coverage and model architecture. Validation accuracy metrics are available in training documentation.

**Q: Can this be deployed on iOS devices?**

A: The current implementation targets Android. PyTorch Mobile supports iOS, requiring Swift implementation of the inference layer and platform channels.

**Q: How can inference speed be improved?**

A: Options include:
- Reduce model size through pruning
- Decrease context window length
- Use devices with more powerful processors
- Implement model distillation for smaller architectures

**Q: Is the model customizable for other domains?**

A: Yes. The architecture supports any text generation task. Retrain on domain-specific data and replace the TorchScript model file.

---

**Technology Stack**: Flutter | PyTorch Mobile | Kotlin | GPT Architecture

**Training Dataset**: KisanVaani agriculture-qa-english-only corpus

**Developed by**: IntrosWorld

**Repository**: https://github.com/IntrosWorld/FarmerAI
