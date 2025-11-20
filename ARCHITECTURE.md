# 🏗️ Architecture Overview

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Flutter App                          │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              UI Layer (Dart)                          │  │
│  │  - Chat interface (main.dart)                         │  │
│  │  - Message display                                    │  │
│  │  - User input handling                                │  │
│  └──────────────────┬────────────────────────────────────┘  │
│                     │ MethodChannel                         │
│                     ↓                                         │
│  ┌───────────────────────────────────────────────────────┐  │
│  │         Native Android Layer (Kotlin)                 │  │
│  │  ┌─────────────────────────────────────────────────┐  │  │
│  │  │ MainActivity.kt                                  │  │  │
│  │  │  - Method channel handler                        │  │  │
│  │  │  - Thread management                             │  │  │
│  │  └────────────┬─────────────────────────────────────┘  │  │
│  │               ↓                                         │  │
│  │  ┌─────────────────────────────────────────────────┐  │  │
│  │  │ ModelInference.kt                                │  │  │
│  │  │  - Model loading                                 │  │  │
│  │  │  - Inference execution                           │  │  │
│  │  │  - Sampling (temperature, top-k)                 │  │  │
│  │  │  - Answer extraction                             │  │  │
│  │  └────────┬──────────────────────┬──────────────────┘  │  │
│  │           ↓                      ↓                      │  │
│  │  ┌────────────────┐    ┌──────────────────────────┐   │  │
│  │  │ BPETokenizer   │    │  PyTorch Mobile Lite     │   │  │
│  │  │  - encode()    │    │  - TorchScript model     │   │  │
│  │  │  - decode()    │    │  - INT8 quantized        │   │  │
│  │  │  - BPE merges  │    │  - Forward pass          │   │  │
│  │  └────────────────┘    └──────────────────────────┘   │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ↓
                    ┌──────────────────────┐
                    │   Assets (On-device) │
                    │  - model.pt (104 MB) │
                    │  - vocab.json        │
                    │  - merges.txt        │
                    └──────────────────────┘
```

## Data Flow

### Query Processing Flow

```
User types question
        ↓
Flutter UI (main.dart)
        ↓
MethodChannel.invokeMethod('generateAnswer')
        ↓
MainActivity.kt receives call
        ↓
Launches coroutine on IO thread
        ↓
ModelInference.generateAnswer()
        ↓
┌───────────────────────────────────┐
│ 1. Format Prompt                  │
│    "Question: {q}\nAnswer:"       │
└───────────────────────────────────┘
        ↓
┌───────────────────────────────────┐
│ 2. Tokenize                       │
│    BPETokenizer.encode()          │
│    Text → LongArray of token IDs  │
└───────────────────────────────────┘
        ↓
┌───────────────────────────────────┐
│ 3. Autoregressive Generation      │
│    FOR i in 0..maxTokens:         │
│      - Take last 128 tokens       │
│      - Create tensor [1, T]       │
│      - Forward pass → logits      │
│      - Apply temperature          │
│      - Apply top-k                │
│      - Softmax → probabilities    │
│      - Sample next token          │
│      - Append to sequence         │
│      - Check stopping condition   │
└───────────────────────────────────┘
        ↓
┌───────────────────────────────────┐
│ 4. Decode                         │
│    BPETokenizer.decode()          │
│    Token IDs → Text               │
└───────────────────────────────────┘
        ↓
┌───────────────────────────────────┐
│ 5. Extract Answer                 │
│    Split on "Answer:"             │
│    Remove subsequent "Question:"  │
└───────────────────────────────────┘
        ↓
Return to MainActivity
        ↓
MethodChannel result.success()
        ↓
Flutter UI displays answer
```

## Component Details

### 1. Flutter UI Layer (main.dart)

**Responsibilities:**
- Display chat interface
- Handle user input
- Manage message history
- Show loading states
- Scroll management

**Key Classes:**
- `ChatScreen` - Main screen widget
- `ChatMessage` - Message data model
- `ChatBubble` - Message display widget

**State Management:**
- Local state with `setState()`
- Message list: `List<ChatMessage>`
- Loading flag: `bool _isLoading`

### 2. Method Channel Bridge (MainActivity.kt)

**Responsibilities:**
- Bridge between Flutter and Kotlin
- Thread management (UI vs IO)
- Error handling
- Model lifecycle management

**Channel Configuration:**
```kotlin
CHANNEL = "com.example.farmer_ai_app/model"
Method = "generateAnswer"
```

**Parameters:**
- `question: String` - User's question
- `maxTokens: Int` - Max generation length
- `temperature: Float` - Sampling temperature
- `topK: Int` - Top-k filtering

### 3. Model Inference Engine (ModelInference.kt)

**Responsibilities:**
- Load TorchScript model
- Manage tokenizer
- Execute inference
- Apply sampling strategies
- Extract clean answers

**Key Methods:**

```kotlin
fun generateAnswer(
    question: String,
    maxTokens: Int = 150,
    temperature: Float = 0.8f,
    topK: Int = 40
): String
```

**Sampling Strategy:**
1. Temperature scaling: `logits / temperature`
2. Top-K filtering: Keep top K highest logits
3. Softmax: Convert to probabilities
4. Multinomial sampling: Sample from distribution

### 4. BPE Tokenizer (BPETokenizer.kt)

**Responsibilities:**
- Load vocab.json and merges.txt
- Byte-level encoding/decoding
- BPE algorithm implementation
- Token ID conversion

**Key Methods:**

```kotlin
fun encode(text: String): LongArray
fun decode(tokens: LongArray): String
```

**Process:**
1. Regex split text into tokens
2. Convert to bytes
3. Apply byte encoder
4. Run BPE merge algorithm
5. Map to vocab IDs

### 5. PyTorch Mobile

**Model Format:**
- TorchScript (scripted, not traced)
- INT8 dynamically quantized
- Wrapper returns `[B, V]` logits

**Input:**
- `Tensor` of shape `[1, T]` (batch=1, sequence length T)
- Data type: `int64` (Long)
- Range: 0 to 50256 (vocab indices)

**Output:**
- `Tensor` of shape `[1, 50257]`
- Data type: `float32`
- Values: Logits (unnormalized scores)

## Memory Management

### Model Loading
```
Initial load:
├─ Model file read: ~104 MB
├─ PyTorch overhead: ~20-30 MB
├─ Tokenizer: ~5-10 MB
└─ Total: ~130-150 MB
```

### Per-Query
```
Each inference:
├─ Input tensor: ~1 KB
├─ Intermediate activations: ~20-30 MB
├─ Output logits: ~200 KB
└─ Total additional: ~20-30 MB
```

### Optimization Strategies
1. **INT8 Quantization** - Reduces model size by ~4x
2. **Lite Module** - Smaller runtime than full PyTorch
3. **Context Truncation** - Only last 128 tokens
4. **Garbage Collection** - Kotlin coroutines with scoped execution

## Performance Characteristics

### Latency Breakdown
```
Total: 3-10 seconds
├─ Tokenization: 50-100ms
├─ Model inference: 2-9s (depends on output length)
│   ├─ Per-token forward: 20-60ms
│   └─ Total tokens: 50-150
├─ Sampling: 5-10ms per token
└─ Decoding: 50-100ms
```

### Optimization Opportunities

**Current:**
- INT8 quantization ✅
- Lite interpreter ✅
- Context window optimization ✅

**Potential:**
- [ ] Quantization-aware training (QAT)
- [ ] Model pruning
- [ ] Knowledge distillation (smaller model)
- [ ] NNAPI backend (hardware acceleration)
- [ ] Speculative decoding
- [ ] KV-cache optimization

## File Structure

```
farmer_ai_app/
├── lib/
│   └── main.dart                    (1 file, ~180 lines)
├── android/
│   ├── app/
│   │   ├── build.gradle            (dependencies)
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       └── kotlin/
│   │           ├── MainActivity.kt      (~50 lines)
│   │           ├── ModelInference.kt    (~140 lines)
│   │           └── BPETokenizer.kt      (~100 lines)
│   ├── build.gradle
│   ├── settings.gradle
│   └── gradle.properties
├── assets/
│   ├── farmer_model_torchscript.pt  (104 MB)
│   ├── vocab.json                   (1 MB)
│   └── merges.txt                   (446 KB)
├── pubspec.yaml
├── README.md
├── SETUP.md
└── ARCHITECTURE.md (this file)
```

## Dependencies

### Flutter (Dart)
```yaml
dependencies:
  flutter:
    sdk: flutter
  cupertino_icons: ^1.0.2
```

### Android (Gradle)
```gradle
implementation 'org.pytorch:pytorch_android_lite:1.13.1'
implementation 'org.pytorch:pytorch_android_torchvision_lite:1.13.1'
implementation 'com.google.code.gson:gson:2.10.1'
```

### Native
- Kotlin 1.7.10
- Android SDK 24+
- NDK r25

## Build Configuration

### Android Build Variants
```gradle
buildTypes {
  debug {
    - Debuggable: true
    - Minification: false
    - Size: ~115-120 MB
  }

  release {
    - Debuggable: false
    - Minification: true (R8)
    - Size: ~110-115 MB
    - Performance: 20-30% faster
  }
}
```

### Supported ABIs
- armeabi-v7a (32-bit ARM)
- arm64-v8a (64-bit ARM) ← Most modern devices
- x86 (32-bit Intel)
- x86_64 (64-bit Intel) ← Emulators

## Security Considerations

### Data Privacy
- ✅ All processing on-device
- ✅ No network requests
- ✅ No data collection
- ✅ No telemetry

### Model Security
- Model is embedded in assets (accessible)
- No encryption (adds overhead)
- Could add ProGuard obfuscation for release

### Permissions
```xml
<!-- NO special permissions required! -->
```

## Testing Strategy

### Unit Tests (Recommended)
```kotlin
// BPETokenizerTest.kt
@Test
fun testEncodeDecode() {
    val tokenizer = BPETokenizer(context)
    val text = "What is crop rotation?"
    val encoded = tokenizer.encode(text)
    val decoded = tokenizer.decode(encoded)
    assertEquals(text, decoded)
}
```

### Integration Tests
```kotlin
// ModelInferenceTest.kt
@Test
fun testInference() {
    val model = ModelInference(context)
    val answer = model.generateAnswer("What is rice?")
    assertNotNull(answer)
    assertTrue(answer.isNotEmpty())
}
```

### UI Tests
```dart
// main_test.dart
testWidgets('Chat interface test', (WidgetTester tester) async {
  await tester.pumpWidget(FarmerAIApp());
  expect(find.byType(TextField), findsOneWidget);
  expect(find.byType(FloatingActionButton), findsOneWidget);
});
```

## Debugging

### Enable Logging
```kotlin
// Add to ModelInference.kt
private val TAG = "ModelInference"
Log.d(TAG, "Generated tokens: ${currentTokens.size}")
Log.d(TAG, "Inference time: ${System.currentTimeMillis() - start}ms")
```

### Flutter DevTools
```bash
flutter run --verbose
# Open DevTools in browser
```

### Common Issues

**1. Model not loading:**
```
Error: "Module load failed"
Solution: Check assets copied correctly
```

**2. Out of memory:**
```
Error: "OutOfMemoryError"
Solution: Close other apps, use release build
```

**3. Slow inference:**
```
Issue: Taking >15 seconds
Solution: Use release build, reduce maxTokens
```

## Future Enhancements

### Potential Features
- [ ] Multi-language support (Hindi, Spanish, etc.)
- [ ] Voice input/output
- [ ] Conversation history persistence
- [ ] Favorite/bookmark answers
- [ ] Offline knowledge base search
- [ ] Image recognition (crop diseases)

### Technical Improvements
- [ ] Model caching strategies
- [ ] Streaming token generation
- [ ] Background prefetch
- [ ] Model updates over-the-air
- [ ] iOS support

## References

- [PyTorch Mobile Documentation](https://pytorch.org/mobile)
- [Flutter Platform Channels](https://docs.flutter.dev/platform-integration/platform-channels)
- [GPT-2 BPE Paper](https://arxiv.org/abs/1508.07909)
- [TorchScript Reference](https://pytorch.org/docs/stable/jit.html)
