package com.example.aliproject

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.textfield.TextInputLayout

class DashboardActivity : AppCompatActivity() {

    // Input fields
    private lateinit var mealNameInput: EditText
    private lateinit var numIngredientsInput: EditText
    private lateinit var caloriesInput: EditText
    private lateinit var prepTimeInput: EditText
    private lateinit var proteinInput: EditText
    private lateinit var fatInput: EditText
    private lateinit var carbsInput: EditText

    // Checkboxes
    private lateinit var veganCheckBox: CheckBox
    private lateinit var vegetarianCheckBox: CheckBox
    private lateinit var ketoCheckBox: CheckBox
    private lateinit var paleoCheckBox: CheckBox
    private lateinit var glutenFreeCheckBox: CheckBox
    private lateinit var mediterraneanCheckBox: CheckBox

    // Buttons
    private lateinit var analyzeMealButton: Button
    private lateinit var viewHistoryButton: Button
    private lateinit var logoutButton: Button

    // User info
    private lateinit var welcomeTextView: TextView
    private lateinit var historyCard: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        initializeViews()
        setupUserInfo()
        setupClickListeners()
    }

    private fun initializeViews() {
        // User info
        welcomeTextView = findViewById(R.id.welcomeTextView)
        
        // Input fields
        mealNameInput = findViewById(R.id.mealNameInput)
        numIngredientsInput = findViewById(R.id.numIngredientsInput)
        caloriesInput = findViewById(R.id.caloriesInput)
        prepTimeInput = findViewById(R.id.prepTimeInput)
        proteinInput = findViewById(R.id.proteinInput)
        fatInput = findViewById(R.id.fatInput)
        carbsInput = findViewById(R.id.carbsInput)

        // Checkboxes
        veganCheckBox = findViewById(R.id.veganCheckBox)
        vegetarianCheckBox = findViewById(R.id.vegetarianCheckBox)
        ketoCheckBox = findViewById(R.id.ketoCheckBox)
        paleoCheckBox = findViewById(R.id.paleoCheckBox)
        glutenFreeCheckBox = findViewById(R.id.glutenFreeCheckBox)
        mediterraneanCheckBox = findViewById(R.id.mediterraneanCheckBox)

        // Buttons
        analyzeMealButton = findViewById(R.id.analyzeMealButton)
        viewHistoryButton = findViewById(R.id.viewHistoryButton)
        logoutButton = findViewById(R.id.logoutButton)
        historyCard = findViewById(R.id.historyCard)
    }

    private fun setupUserInfo() {
        val sharedPreferences = getSharedPreferences("HealthyMealPrefs", MODE_PRIVATE)
        val userName = sharedPreferences.getString("user_name", "User") ?: "User"
        welcomeTextView.text = "Welcome, $userName! 👋"
    }

    private fun setupClickListeners() {
        analyzeMealButton.setOnClickListener {
            if (validateInputs()) {
                navigateToPrediction()
            }
        }

        viewHistoryButton.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        historyCard.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        logoutButton.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun validateInputs(): Boolean {
        // Check if all required fields are filled
        if (mealNameInput.text.toString().trim().isEmpty()) {
            mealNameInput.error = getString(R.string.required_field)
            mealNameInput.requestFocus()
            return false
        }

        if (numIngredientsInput.text.toString().trim().isEmpty()) {
            numIngredientsInput.error = getString(R.string.required_field)
            numIngredientsInput.requestFocus()
            return false
        }

        if (caloriesInput.text.toString().trim().isEmpty()) {
            caloriesInput.error = getString(R.string.required_field)
            caloriesInput.requestFocus()
            return false
        }

        if (prepTimeInput.text.toString().trim().isEmpty()) {
            prepTimeInput.error = getString(R.string.required_field)
            prepTimeInput.requestFocus()
            return false
        }

        if (proteinInput.text.toString().trim().isEmpty()) {
            proteinInput.error = getString(R.string.required_field)
            proteinInput.requestFocus()
            return false
        }

        if (fatInput.text.toString().trim().isEmpty()) {
            fatInput.error = getString(R.string.required_field)
            fatInput.requestFocus()
            return false
        }

        if (carbsInput.text.toString().trim().isEmpty()) {
            carbsInput.error = getString(R.string.required_field)
            carbsInput.requestFocus()
            return false
        }

        return true
    }

    private fun navigateToPrediction() {
        val intent = Intent(this, PredictionActivity::class.java).apply {
            putExtra("meal_name", mealNameInput.text.toString().trim())
            putExtra("num_ingredients", numIngredientsInput.text.toString().toFloatOrNull() ?: 0f)
            putExtra("calories", caloriesInput.text.toString().toFloatOrNull() ?: 0f)
            putExtra("prep_time", prepTimeInput.text.toString().toFloatOrNull() ?: 0f)
            putExtra("protein", proteinInput.text.toString().toFloatOrNull() ?: 0f)
            putExtra("fat", fatInput.text.toString().toFloatOrNull() ?: 0f)
            putExtra("carbs", carbsInput.text.toString().toFloatOrNull() ?: 0f)
            putExtra("vegan", if (veganCheckBox.isChecked) 1f else 0f)
            putExtra("vegetarian", if (vegetarianCheckBox.isChecked) 1f else 0f)
            putExtra("keto", if (ketoCheckBox.isChecked) 1f else 0f)
            putExtra("paleo", if (paleoCheckBox.isChecked) 1f else 0f)
            putExtra("gluten_free", if (glutenFreeCheckBox.isChecked) 1f else 0f)
            putExtra("mediterranean", if (mediterraneanCheckBox.isChecked) 1f else 0f)
        }
        startActivity(intent)
        overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage(getString(R.string.logout_confirm))
            .setPositiveButton("Yes") { _, _ ->
                performLogout()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun performLogout() {
        val sharedPreferences = getSharedPreferences("HealthyMealPrefs", MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isLoggedIn", false).apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }
}

