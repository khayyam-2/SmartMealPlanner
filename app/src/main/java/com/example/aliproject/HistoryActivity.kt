package com.example.aliproject

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: LinearLayout
    private lateinit var statsCard: CardView
    private lateinit var totalPredictionsTextView: TextView
    private lateinit var healthyCountTextView: TextView
    private lateinit var unhealthyCountTextView: TextView
    private lateinit var deleteAllButton: Button
    private lateinit var backButton: Button

    private val historyItems = mutableListOf<HistoryItem>()

    data class HistoryItem(
        val id: Int,
        val mealName: String,
        val isHealthy: Boolean,
        val confidence: Float,
        val calories: Float,
        val protein: Float,
        val fat: Float,
        val carbs: Float,
        val timestamp: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        initializeViews()
        loadHistory()
        setupButtons()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.historyRecyclerView)
        emptyView = findViewById(R.id.emptyView)
        statsCard = findViewById(R.id.statsCard)
        totalPredictionsTextView = findViewById(R.id.totalPredictionsTextView)
        healthyCountTextView = findViewById(R.id.healthyCountTextView)
        unhealthyCountTextView = findViewById(R.id.unhealthyCountTextView)
        deleteAllButton = findViewById(R.id.deleteAllButton)
        backButton = findViewById(R.id.backButton)

        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun loadHistory() {
        historyItems.clear()
        
        val sharedPreferences = getSharedPreferences("PredictionHistory", MODE_PRIVATE)
        val count = sharedPreferences.getInt("count", 0)

        for (i in 1..count) {
            val mealName = sharedPreferences.getString("meal_$i", "") ?: ""
            if (mealName.isNotEmpty()) {
                historyItems.add(
                    HistoryItem(
                        id = i,
                        mealName = mealName,
                        isHealthy = sharedPreferences.getBoolean("isHealthy_$i", false),
                        confidence = sharedPreferences.getFloat("confidence_$i", 0f),
                        calories = sharedPreferences.getFloat("calories_$i", 0f),
                        protein = sharedPreferences.getFloat("protein_$i", 0f),
                        fat = sharedPreferences.getFloat("fat_$i", 0f),
                        carbs = sharedPreferences.getFloat("carbs_$i", 0f),
                        timestamp = sharedPreferences.getString("timestamp_$i", "") ?: ""
                    )
                )
            }
        }

        // Reverse to show newest first
        historyItems.reverse()

        if (historyItems.isEmpty()) {
            showEmptyView()
        } else {
            showHistoryView()
            updateStats()
        }
    }

    private fun showEmptyView() {
        emptyView.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        statsCard.visibility = View.GONE
        deleteAllButton.visibility = View.GONE
    }

    private fun showHistoryView() {
        emptyView.visibility = View.GONE
        recyclerView.visibility = View.VISIBLE
        statsCard.visibility = View.VISIBLE
        deleteAllButton.visibility = View.VISIBLE

        recyclerView.adapter = HistoryAdapter(this, historyItems) { item ->
            showDeleteDialog(item)
        }
    }

    private fun updateStats() {
        val healthyCount = historyItems.count { it.isHealthy }
        val unhealthyCount = historyItems.count { !it.isHealthy }
        val total = historyItems.size

        totalPredictionsTextView.text = String.format(getString(R.string.total_predictions), total)
        healthyCountTextView.text = String.format(getString(R.string.healthy_count), healthyCount)
        unhealthyCountTextView.text = String.format(getString(R.string.unhealthy_count), unhealthyCount)
    }

    private fun setupButtons() {
        deleteAllButton.setOnClickListener {
            showDeleteAllDialog()
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun showDeleteDialog(item: HistoryItem) {
        AlertDialog.Builder(this)
            .setTitle("Delete Prediction")
            .setMessage("Delete prediction for \"${item.mealName}\"?")
            .setPositiveButton("Delete") { _, _ ->
                deleteItem(item)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteItem(item: HistoryItem) {
        val sharedPreferences = getSharedPreferences("PredictionHistory", MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        editor.remove("meal_${item.id}")
        editor.remove("isHealthy_${item.id}")
        editor.remove("confidence_${item.id}")
        editor.remove("calories_${item.id}")
        editor.remove("protein_${item.id}")
        editor.remove("fat_${item.id}")
        editor.remove("carbs_${item.id}")
        editor.remove("timestamp_${item.id}")
        editor.apply()

        loadHistory()
    }

    private fun showDeleteAllDialog() {
        AlertDialog.Builder(this)
            .setTitle("Delete All History")
            .setMessage("Are you sure you want to delete all prediction history?")
            .setPositiveButton("Delete All") { _, _ ->
                deleteAllHistory()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteAllHistory() {
        val sharedPreferences = getSharedPreferences("PredictionHistory", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()

        loadHistory()
    }

    // RecyclerView Adapter
    class HistoryAdapter(
        private val context: Context,
        private val items: List<HistoryItem>,
        private val onDeleteClick: (HistoryItem) -> Unit
    ) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val card: CardView = view.findViewById(R.id.historyItemCard)
            val mealNameTextView: TextView = view.findViewById(R.id.historyMealName)
            val statusTextView: TextView = view.findViewById(R.id.historyStatus)
            val confidenceTextView: TextView = view.findViewById(R.id.historyConfidence)
            val caloriesTextView: TextView = view.findViewById(R.id.historyCalories)
            val proteinTextView: TextView = view.findViewById(R.id.historyProtein)
            val fatTextView: TextView = view.findViewById(R.id.historyFat)
            val carbsTextView: TextView = view.findViewById(R.id.historyCarbs)
            val timestampTextView: TextView = view.findViewById(R.id.historyTimestamp)
            val deleteButton: Button = view.findViewById(R.id.historyDeleteButton)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_history, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]

            holder.mealNameTextView.text = item.mealName
            
            if (item.isHealthy) {
                holder.statusTextView.text = "✅ Healthy"
                holder.statusTextView.setTextColor(
                    ContextCompat.getColor(context, R.color.healthy_green)
                )
                holder.card.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.primary_light_green).apply {
                        Color.argb(30, Color.red(this), Color.green(this), Color.blue(this))
                    }
                )
            } else {
                holder.statusTextView.text = "❌ Unhealthy"
                holder.statusTextView.setTextColor(
                    ContextCompat.getColor(context, R.color.unhealthy_red)
                )
            }

            val confidencePercent = (item.confidence * 100).toInt()
            holder.confidenceTextView.text = "Confidence: $confidencePercent%"
            holder.caloriesTextView.text = "Cal: ${item.calories.toInt()}"
            holder.proteinTextView.text = "Protein: ${item.protein.toInt()}g"
            holder.fatTextView.text = "Fat: ${item.fat.toInt()}g"
            holder.carbsTextView.text = "Carbs: ${item.carbs.toInt()}g"
            holder.timestampTextView.text = item.timestamp

            holder.deleteButton.setOnClickListener {
                onDeleteClick(item)
            }
        }

        override fun getItemCount() = items.size
    }
}

