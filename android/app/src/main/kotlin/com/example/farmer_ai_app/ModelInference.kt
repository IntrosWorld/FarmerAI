package com.example.farmer_ai_app

import android.content.Context
import org.pytorch.IValue
import org.pytorch.Module
import org.pytorch.Tensor
import kotlin.random.Random

class ModelInference(context: Context) {
    private val module: Module
    private val tokenizer: BPETokenizer
    private val blockSize = 128
    private val vocabSize = 50257

    init {
        val modelPath = assetFilePath(context, "flutter_assets/assets/farmer_model_torchscript.pt")
        module = Module.load(modelPath)  // Use Module.load instead of LiteModuleLoader
        tokenizer = BPETokenizer(context)
    }

    private fun assetFilePath(context: Context, assetName: String): String {
        // Extract just the filename from the asset path
        val fileName = assetName.substringAfterLast("/")
        val file = java.io.File(context.filesDir, fileName)

        if (file.exists() && file.length() > 0) {
            return file.absolutePath
        }

        context.assets.open(assetName).use { inputStream ->
            java.io.FileOutputStream(file).use { outputStream ->
                val buffer = ByteArray(4 * 1024)
                var read: Int
                while (inputStream.read(buffer).also { read = it } != -1) {
                    outputStream.write(buffer, 0, read)
                }
                outputStream.flush()
            }
        }
        return file.absolutePath
    }

    fun generateAnswer(
        question: String,
        maxTokens: Int = 250,  // Increased for more complete answers
        temperature: Float = 0.4f,  // Lower for more focused answers
        topK: Int = 40,
        topP: Float = 0.9f,  // Nucleus sampling
        repetitionPenalty: Float = 1.2f  // Reduce repetition
    ): String {
        // Simple prompt matching training format
        val prompt = "Question: $question\nAnswer:"

        // Encode the prompt
        val encoded = tokenizer.encode(prompt)
        var currentTokens = encoded.toMutableList()
        val generatedTokens = mutableSetOf<Long>()  // Track generated tokens for repetition penalty

        // Generate tokens
        for (i in 0 until maxTokens) {
            // Take the last blockSize tokens
            val contextTokens = if (currentTokens.size > blockSize) {
                currentTokens.takeLast(blockSize).toLongArray()
            } else {
                currentTokens.toLongArray()
            }

            // Create input tensor [1, T]
            val inputTensor = Tensor.fromBlob(
                contextTokens,
                longArrayOf(1, contextTokens.size.toLong())
            )

            // Forward pass - model returns [1, vocab_size] for last token
            val outputTensor = module.forward(IValue.from(inputTensor)).toTensor()
            var logits = outputTensor.dataAsFloatArray

            // Apply repetition penalty
            logits = applyRepetitionPenalty(logits, generatedTokens, repetitionPenalty)

            // Apply temperature
            val scaledLogits = logits.map { it / temperature }.toFloatArray()

            // Apply top-k filtering
            var filteredLogits = applyTopK(scaledLogits, topK)

            // Apply top-p (nucleus) sampling
            filteredLogits = applyTopP(filteredLogits, topP)

            // Convert to probabilities (softmax)
            val probs = softmax(filteredLogits)

            // Sample from the distribution
            val nextToken = sample(probs)

            // Add to current tokens and track for repetition penalty
            currentTokens.add(nextToken.toLong())
            generatedTokens.add(nextToken.toLong())

            // Early stopping conditions
            val decoded = tokenizer.decode(currentTokens.toLongArray())

            // Stop if we hit another question
            if (decoded.contains("Question:", ignoreCase = false) &&
                decoded.indexOf("Question:") > prompt.length) {
                break
            }

            // Stop at natural sentence endings (period, question mark, exclamation)
            if (i > 20) {  // Only check after generating some tokens
                val answer = extractAnswer(decoded)
                if (answer.endsWith(".") || answer.endsWith("!") || answer.endsWith("?")) {
                    // Check if it's a complete sentence (has some minimum length)
                    if (answer.split(" ").size > 10) {
                        break
                    }
                }
            }
        }

        // Decode the full sequence
        val fullResponse = tokenizer.decode(currentTokens.toLongArray())

        // Extract and clean up the answer
        return cleanupAnswer(extractAnswer(fullResponse))
    }

    private fun applyRepetitionPenalty(
        logits: FloatArray,
        generatedTokens: Set<Long>,
        penalty: Float
    ): FloatArray {
        val result = logits.clone()
        for (token in generatedTokens) {
            if (token.toInt() < result.size) {
                result[token.toInt()] /= penalty
            }
        }
        return result
    }

    private fun applyTopK(logits: FloatArray, k: Int): FloatArray {
        val result = logits.clone()
        val sorted = logits.sorted()
        val threshold = sorted[maxOf(0, sorted.size - k)]

        for (i in result.indices) {
            if (result[i] < threshold) {
                result[i] = Float.NEGATIVE_INFINITY
            }
        }

        return result
    }

    private fun applyTopP(logits: FloatArray, p: Float): FloatArray {
        // Sort logits in descending order with indices
        val indexedLogits = logits.mapIndexed { index, value -> index to value }
            .sortedByDescending { it.second }

        // Calculate cumulative probabilities
        val probs = softmax(logits)
        var cumulativeProb = 0f
        val result = FloatArray(logits.size) { Float.NEGATIVE_INFINITY }

        for ((index, _) in indexedLogits) {
            result[index] = logits[index]
            cumulativeProb += probs[index]

            if (cumulativeProb >= p) {
                break
            }
        }

        return result
    }

    private fun softmax(logits: FloatArray): FloatArray {
        val maxLogit = logits.maxOrNull() ?: 0f
        val exps = logits.map { kotlin.math.exp((it - maxLogit).toDouble()).toFloat() }
        val sumExps = exps.sum()
        return exps.map { it / sumExps }.toFloatArray()
    }

    private fun sample(probs: FloatArray): Int {
        val random = Random.nextFloat()
        var cumulative = 0f

        for (i in probs.indices) {
            cumulative += probs[i]
            if (random < cumulative) {
                return i
            }
        }

        return probs.size - 1
    }

    private fun extractAnswer(fullResponse: String): String {
        // Split by "Answer:" and take the second part
        val parts = fullResponse.split("Answer:", limit = 2)
        if (parts.size < 2) return fullResponse.trim()

        // Get the answer part and remove any subsequent questions
        var answer = parts[1]
        val nextQuestionIndex = answer.indexOf("Question:")
        if (nextQuestionIndex > 0) {
            answer = answer.substring(0, nextQuestionIndex)
        }

        return answer.trim()
    }

    private fun cleanupAnswer(answer: String): String {
        var cleaned = answer.trim()

        // Remove incomplete sentences at the end
        val sentences = cleaned.split(Regex("[.!?]"))
        if (sentences.size > 1 && sentences.last().trim().length < 10) {
            // Last sentence is too short, probably incomplete
            cleaned = sentences.dropLast(1).joinToString(". ") + "."
        }

        // Remove excessive newlines
        cleaned = cleaned.replace(Regex("\n{3,}"), "\n\n")

        // Remove leading/trailing whitespace
        cleaned = cleaned.trim()

        return cleaned
    }
}
