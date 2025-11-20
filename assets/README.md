# Assets Directory

This directory contains the model files required for offline inference.

## Files

### 1. farmer_model_torchscript.pt (104 MB)
- **Type:** TorchScript model (scripted)
- **Format:** PyTorch JIT module
- **Quantization:** INT8 dynamic quantization
- **Architecture:** GPT-style transformer (6 layers, 6 heads, 384 dim)
- **Parameters:** ~50-60 million
- **Input:** `[batch, sequence_length]` int64 tensor
- **Output:** `[batch, vocab_size]` float32 logits

### 2. vocab.json (1 MB)
- **Type:** GPT-2 BPE vocabulary
- **Format:** JSON dictionary
- **Entries:** 50,257 token → ID mappings
- **Encoding:** UTF-8
- **Purpose:** Convert tokens to IDs during encoding

### 3. merges.txt (446 KB)
- **Type:** GPT-2 BPE merge rules
- **Format:** Text file (space-separated pairs)
- **Lines:** ~50,000 merge operations
- **Purpose:** Define BPE merge priority during tokenization

## Usage

These files are automatically loaded by the Android app:

```kotlin
// In ModelInference.kt
val modelPath = assetFilePath(context, "farmer_model_torchscript.pt")
module = LiteModuleLoader.load(modelPath)

// In BPETokenizer.kt
val vocabJson = context.assets.open("vocab.json").bufferedReader().use { it.readText() }
val mergesText = context.assets.open("merges.txt").bufferedReader().readLines()
```

## File Integrity

Verify files are copied correctly:

```bash
ls -lh
```

Expected output:
```
-rw-r--r-- 1 user user 104M farmer_model_torchscript.pt
-rw-r--r-- 1 user user 446K merges.txt
-rw-r--r-- 1 user user 1.0M vocab.json
```

## DO NOT MODIFY

These files must remain unchanged for the app to work correctly.

If you need to update the model:
1. Replace `farmer_model_torchscript.pt` with your new TorchScript model
2. Ensure it follows the same input/output format
3. Update `config.json` if architecture changes
4. Rebuild the app: `flutter clean && flutter build apk`
