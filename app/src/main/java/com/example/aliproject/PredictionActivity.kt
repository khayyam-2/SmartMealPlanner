package com.example.aliproject

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class PredictionActivity : AppCompatActivity() {

    private lateinit var mealNameTextView: TextView
    private lateinit var resultCard: CardView
    private lateinit var resultTitleTextView: TextView
    private lateinit var resultIconTextView: TextView
    private lateinit var confidenceTextView: TextView
    private lateinit var confidenceProgressBar: ProgressBar
    private lateinit var nutritionalInfoLayout: LinearLayout
    private lateinit var dietaryPropertiesLayout: LinearLayout
    private lateinit var pieChart: PieChart
    private lateinit var saveButton: Button
    private lateinit var analyzeAnotherButton: Button
    private lateinit var viewHistoryButton: Button
    private lateinit var loadingLayout: LinearLayout

    private lateinit var classifier: MealHealthClassifier
    private var predictionResult: MealHealthClassifier.PredictionResult? = null
    private var mealData: MealData? = null

    data class MealData(
        val name: String,
        val numIngredients: Float,
        val calories: Float,
        val prepTime: Float,
        val protein: Float,
        val fat: Float,
        val carbs: Float,
        val vegan: Float,
        val vegetarian: Float,
        val keto: Float,
        val paleo: Float,
        val glutenFree: Float,
        val mediterranean: Float
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prediction)

        initializeViews()
        getMealDataFromIntent()
        
        // Initialize classifier
        classifier = MealHealthClassifier(this)
        
        // Perform prediction
        performPrediction()
    }

    private fun initializeViews() {
        mealNameTextView = findViewById(R.id.mealNameTextView)
        resultCard = findViewById(R.id.resultCard)
        resultTitleTextView = findViewById(R.id.resultTitleTextView)
        resultIconTextView = findViewById(R.id.resultIconTextView)
        confidenceTextView = findViewById(R.id.confidenceTextView)
        confidenceProgressBar = findViewById(R.id.confidenceProgressBar)
        nutritionalInfoLayout = findViewById(R.id.nutritionalInfoLayout)
        dietaryPropertiesLayout = findViewById(R.id.dietaryPropertiesLayout)
        pieChart = findViewById(R.id.pieChart)
        saveButton = findViewById(R.id.saveButton)
        analyzeAnotherButton = findViewById(R.id.analyzeAnotherButton)
        viewHistoryButton = findViewById(R.id.viewHistoryButton)
        loadingLayout = findViewById(R.id.loadingLayout)
    }

    private fun getMealDataFromIntent() {
        mealData = MealData(
            name = intent.getStringExtra("meal_name") ?: "Unknown Meal",
            numIngredients = intent.getFloatExtra("num_ingredients", 0f),
            calories = intent.getFloatExtra("calories", 0f),
            prepTime = intent.getFloatExtra("prep_time", 0f),
            protein = intent.getFloatExtra("protein", 0f),
            fat = intent.getFloatExtra("fat", 0f),
            carbs = intent.getFloatExtra("carbs", 0f),
            vegan = intent.getFloatExtra("vegan", 0f),
            vegetarian = intent.getFloatExtra("vegetarian", 0f),
            keto = intent.getFloatExtra("keto", 0f),
            paleo = intent.getFloatExtra("paleo", 0f),
            glutenFree = intent.getFloatExtra("gluten_free", 0f),
            mediterranean = intent.getFloatExtra("mediterranean", 0f)
        )
        
        mealNameTextView.text = mealData?.name
    }

    private fun performPrediction() {
        CoroutineScope(Dispatchers.Main).launch {
            // Show loading
            loadingLayout.visibility = LinearLayout.VISIBLE
            resultCard.visibility = CardView.GONE

            // Perform prediction in background
            val result = withContext(Dispatchers.Default) {
                mealData?.let {
                    val features = floatArrayOf(
                        it.numIngredients, it.calories, it.prepTime,
                        it.protein, it.fat, it.carbs,
                        it.vegan, it.vegetarian, it.keto,
                        it.paleo, it.glutenFree, it.mediterranean
                    )
                    classifier.predict(features)
                }
            }

            // Hide loading
            loadingLayout.visibility = LinearLayout.GONE
            resultCard.visibility = CardView.VISIBLE

            // Display results
            result?.let {
                predictionResult = it
                displayPredictionResult(it)
                displayNutritionalInfo()
                displayDietaryProperties()
                setupButtons()
            }
        }
    }

    private fun displayPredictionResult(result: MealHealthClassifier.PredictionResult) {
        if (result.isHealthy) {
            resultTitleTextView.text = getString(R.string.healthy_meal)
            resultIconTextView.text = "🥗"
            resultCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.healthy_green))
            resultTitleTextView.setTextColor(Color.WHITE)
            confidenceTextView.setTextColor(Color.WHITE)
        } else {
            resultTitleTextView.text = getString(R.string.unhealthy_meal)
            resultIconTextView.text = "🍔"
            resultCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.unhealthy_red))
            resultTitleTextView.setTextColor(Color.WHITE)
            confidenceTextView.setTextColor(Color.WHITE)
        }

        val confidencePercent = (result.confidence * 100).toInt()
        confidenceTextView.text = "Confidence: $confidencePercent%"
        confidenceProgressBar.progress = confidencePercent

        // Setup pie chart
        setupPieChart(result)
    }

    private fun setupPieChart(result: MealHealthClassifier.PredictionResult) {
        val entries = listOf(
            PieEntry(result.healthyProbability * 100, "Healthy"),
            PieEntry(result.unhealthyProbability * 100, "Unhealthy")
        )

        val dataSet = PieDataSet(entries, "Prediction Probability")
        dataSet.colors = listOf(
            ContextCompat.getColor(this, R.color.healthy_green),
            ContextCompat.getColor(this, R.color.unhealthy_red)
        )
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 14f

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.description.isEnabled = false
        pieChart.legend.textColor = ContextCompat.getColor(this, R.color.text_primary)
        pieChart.setEntryLabelColor(Color.BLACK)
        pieChart.centerText = "Prediction\nProbability"
        pieChart.setCenterTextSize(14f)
        pieChart.animateY(1000)
        pieChart.invalidate()
    }

    private fun displayNutritionalInfo() {
        nutritionalInfoLayout.removeAllViews()
        
        mealData?.let {
            addInfoRow("Calories", "${it.calories.toInt()} kcal")
            addInfoRow("Protein", "${it.protein.toInt()}g")
            addInfoRow("Fat", "${it.fat.toInt()}g")
            addInfoRow("Carbohydrates", "${it.carbs.toInt()}g")
            addInfoRow("Prep Time", "${it.prepTime.toInt()} min")
            addInfoRow("Ingredients", it.numIngredients.toInt().toString())
        }
    }

    private fun addInfoRow(label: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 12, 0, 12)
        }

        val labelView = TextView(this).apply {
            text = label
            textSize = 16f
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val valueView = TextView(this).apply {
            text = value
            textSize = 16f
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            textAlignment = TextView.TEXT_ALIGNMENT_TEXT_END
        }

        row.addView(labelView)
        row.addView(valueView)
        nutritionalInfoLayout.addView(row)
    }

    private fun displayDietaryProperties() {
        dietaryPropertiesLayout.removeAllViews()
        
        mealData?.let {
            if (it.vegan == 1f) addPropertyChip("🌱 Vegan")
            if (it.vegetarian == 1f) addPropertyChip("🥦 Vegetarian")
            if (it.keto == 1f) addPropertyChip("🥑 Keto")
            if (it.paleo == 1f) addPropertyChip("🥩 Paleo")
            if (it.glutenFree == 1f) addPropertyChip("🌾 Gluten Free")
            if (it.mediterranean == 1f) addPropertyChip("🫒 Mediterranean")
        }
    }

    private fun addPropertyChip(text: String) {
        val chip = TextView(this).apply {
            this.text = text
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(ContextCompat.getColor(context, R.color.primary_green))
            setPadding(24, 16, 24, 16)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 8, 8, 8)
            layoutParams = params
        }
        dietaryPropertiesLayout.addView(chip)
    }

    private fun setupButtons() {
        saveButton.setOnClickListener {
            savePredictionToHistory()
        }

        analyzeAnotherButton.setOnClickListener {
            finish()
        }

        viewHistoryButton.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            finish()
        }
    }

    private fun savePredictionToHistory() {
        val sharedPreferences = getSharedPreferences("PredictionHistory", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        
        val currentCount = sharedPreferences.getInt("count", 0)
        val newCount = currentCount + 1
        
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        
        predictionResult?.let { result ->
            mealData?.let { meal ->
                editor.putString("meal_$newCount", meal.name)
                editor.putBoolean("isHealthy_$newCount", result.isHealthy)
                editor.putFloat("confidence_$newCount", result.confidence)
                editor.putFloat("calories_$newCount", meal.calories)
                editor.putFloat("protein_$newCount", meal.protein)
                editor.putFloat("fat_$newCount", meal.fat)
                editor.putFloat("carbs_$newCount", meal.carbs)
                editor.putString("timestamp_$newCount", timestamp)
                editor.putInt("count", newCount)
                editor.apply()
                
                Toast.makeText(this, getString(R.string.prediction_saved), Toast.LENGTH_SHORT).show()
                saveButton.isEnabled = false
                saveButton.text = "Saved ✓"
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        classifier.close()
    }
}

