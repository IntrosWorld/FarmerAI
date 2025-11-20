package com.example.farmer_ai_app

import android.os.Bundle
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.facebook.soloader.SoLoader

class MainActivity: FlutterActivity() {
    private val CHANNEL = "com.example.farmer_ai_app/model"
    private lateinit var modelInference: ModelInference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize SoLoader for PyTorch native libraries
        SoLoader.init(this, false)
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        // Initialize model
        modelInference = ModelInference(this)

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "generateAnswer" -> {
                    val question = call.argument<String>("question") ?: ""
                    val maxTokens = call.argument<Int>("maxTokens") ?: 150
                    val temperature = call.argument<Double>("temperature")?.toFloat() ?: 0.8f
                    val topK = call.argument<Int>("topK") ?: 40

                    // Run inference on background thread
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val answer = modelInference.generateAnswer(
                                question = question,
                                maxTokens = maxTokens,
                                temperature = temperature,
                                topK = topK
                            )

                            withContext(Dispatchers.Main) {
                                result.success(answer)
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                result.error("INFERENCE_ERROR", e.message, null)
                            }
                        }
                    }
                }
                else -> result.notImplemented()
            }
        }
    }
}
