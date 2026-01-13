package com.example.aliproject

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.exp

class MealHealthClassifier(context: Context) {

    private var interpreter: Interpreter? = null
    private val inputSize = 12 // Number of input features

    data class PredictionResult(
        val isHealthy: Boolean,
        val confidence: Float,
        val healthyProbability: Float,
        val unhealthyProbability: Float
    )

    init {
        try {
            // Try to load the TFLite model
            val model = loadModelFile(context)
            interpreter = if (model != null) {
                Interpreter(model)
            } else {
                null
            }
        } catch (e: Exception) {
            // Model not found - will use fallback prediction
            e.printStackTrace()
            interpreter = null
        }
    }

    private fun loadModelFile(context: Context): MappedByteBuffer? {
        return try {
            val fileDescriptor = context.assets.openFd("meal_health_model.tflite")
            val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
            val fileChannel = inputStream.channel
            val startOffset = fileDescriptor.startOffset
            val declaredLength = fileDescriptor.declaredLength
            fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
        } catch (e: Exception) {
            null
        }
    }

    fun predict(features: FloatArray): PredictionResult {
        // If model not available, use rule-based prediction
        if (interpreter == null) {
            return predictWithRules(features)
        }

        // Normalize features (0-1 range)
        val normalizedFeatures = normalizeFeatures(features)

        // Prepare input buffer
        val inputBuffer = ByteBuffer.allocateDirect(4 * inputSize)
        inputBuffer.order(ByteOrder.nativeOrder())

        for (i in 0 until minOf(inputSize, normalizedFeatures.size)) {
            inputBuffer.putFloat(normalizedFeatures[i])
        }
        inputBuffer.rewind()

        // Prepare output buffer
        val outputBuffer = ByteBuffer.allocateDirect(4 * 2) // 2 classes (healthy, unhealthy)
        outputBuffer.order(ByteOrder.nativeOrder())

        // Run inference
        try {
            interpreter?.run(inputBuffer, outputBuffer)
        } catch (e: Exception) {
            e.printStackTrace()
            return PredictionResult(
                isHealthy = false,
                confidence = 0f,
                healthyProbability = 0f,
                unhealthyProbability = 1f
            )
        }

        outputBuffer.rewind()

        // Read probabilities
        val unhealthyProb = outputBuffer.float
        val healthyProb = outputBuffer.float

        // Apply softmax
        val (softmaxUnhealthy, softmaxHealthy) = softmax(unhealthyProb, healthyProb)

        val isHealthy = softmaxHealthy > softmaxUnhealthy
        val confidence = if (isHealthy) softmaxHealthy else softmaxUnhealthy

        return PredictionResult(
            isHealthy = isHealthy,
            confidence = confidence,
            healthyProbability = softmaxHealthy,
            unhealthyProbability = softmaxUnhealthy
        )
    }

    private fun normalizeFeatures(features: FloatArray): FloatArray {
        // Normalize each feature to 0-1 range
        val normalized = FloatArray(features.size)
        
        // Feature ranges (approximate from the dataset)
        val maxValues = floatArrayOf(
            20f,    // num_ingredients
            1000f,  // calories
            120f,   // prep_time
            100f,   // protein
            100f,   // fat
            150f,   // carbs
            1f,     // vegan
            1f,     // vegetarian
            1f,     // keto
            1f,     // paleo
            1f,     // gluten_free
            1f      // mediterranean
        )

        for (i in features.indices) {
            if (i < maxValues.size) {
                normalized[i] = (features[i] / maxValues[i]).coerceIn(0f, 1f)
            } else {
                normalized[i] = features[i]
            }
        }

        return normalized
    }

    private fun softmax(vararg values: Float): List<Float> {
        val expValues = values.map { exp(it.toDouble()).toFloat() }
        val sum = expValues.sum()
        return expValues.map { it / sum }
    }

    /**
     * Rule-based prediction when TFLite model is not available
     * Uses heuristics based on the dataset patterns
     */
    private fun predictWithRules(features: FloatArray): PredictionResult {
        // Extract features
        val numIngredients = features[0]
        val calories = features[1]
        val prepTime = features[2]
        val protein = features[3]
        val fat = features[4]
        val carbs = features[5]
        val vegan = features.getOrNull(6) ?: 0f
        val vegetarian = features.getOrNull(7) ?: 0f
        val keto = features.getOrNull(8) ?: 0f
        val paleo = features.getOrNull(9) ?: 0f
        val glutenFree = features.getOrNull(10) ?: 0f
        val mediterranean = features.getOrNull(11) ?: 0f

        var healthScore = 50f // Start at neutral (0-100 scale)

        // Rule 1: Calorie analysis (lower to moderate is better)
        when {
            calories < 400 -> healthScore += 15
            calories in 400f..600f -> healthScore += 10
            calories in 600f..800f -> healthScore += 0
            else -> healthScore -= 15
        }

        // Rule 2: Protein content (higher is generally better)
        when {
            protein > 25 -> healthScore += 15
            protein in 15f..25f -> healthScore += 10
            protein in 10f..15f -> healthScore += 5
            else -> healthScore -= 5
        }

        // Rule 3: Fat content (moderate is best)
        when {
            fat < 10 -> healthScore += 5
            fat in 10f..25f -> healthScore += 10
            fat in 25f..40f -> healthScore += 0
            else -> healthScore -= 15
        }

        // Rule 4: Carbs analysis (moderate is good)
        when {
            carbs < 30 && keto == 1f -> healthScore += 10 // Keto-friendly
            carbs in 30f..60f -> healthScore += 10
            carbs in 60f..100f -> healthScore += 5
            else -> healthScore -= 10
        }

        // Rule 5: Balanced macros
        val totalMacros = protein + fat + carbs
        if (totalMacros > 0) {
            val proteinRatio = protein / totalMacros
            val fatRatio = fat / totalMacros
            val carbRatio = carbs / totalMacros

            // Balanced meal (protein 20-35%, fat 20-35%, carbs 30-60%)
            if (proteinRatio in 0.2f..0.35f && fatRatio in 0.2f..0.35f) {
                healthScore += 15
            }
        }

        // Rule 6: Dietary properties bonus
        if (vegan == 1f || vegetarian == 1f) healthScore += 10
        if (mediterranean == 1f) healthScore += 10
        if (paleo == 1f) healthScore += 5
        if (glutenFree == 1f) healthScore += 3

        // Rule 7: Complexity (more ingredients can mean more nutrients)
        when {
            numIngredients > 10 -> healthScore += 10
            numIngredients in 5f..10f -> healthScore += 5
            else -> healthScore += 0
        }

        // Rule 8: Preparation time (longer prep often means fresher)
        if (prepTime > 20) healthScore += 5

        // Normalize score to 0-100
        healthScore = healthScore.coerceIn(0f, 100f)

        // Convert to probability (0-1)
        val healthyProbability = healthScore / 100f
        val unhealthyProbability = 1f - healthyProbability

        val isHealthy = healthyProbability > 0.5f
        val confidence = if (isHealthy) healthyProbability else unhealthyProbability

        return PredictionResult(
            isHealthy = isHealthy,
            confidence = confidence,
            healthyProbability = healthyProbability,
            unhealthyProbability = unhealthyProbability
        )
    }

    fun close() {
        interpreter?.close()
        interpreter = null
    }
}

