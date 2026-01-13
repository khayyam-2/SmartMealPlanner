package com.example.aliproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout

class RegisterActivity : AppCompatActivity() {

    private lateinit var fullNameInputLayout: TextInputLayout
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var confirmPasswordInputLayout: TextInputLayout
    
    private lateinit var fullNameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    
    private lateinit var registerButton: Button
    private lateinit var loginTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        fullNameInputLayout = findViewById(R.id.fullNameInputLayout)
        emailInputLayout = findViewById(R.id.emailInputLayout)
        passwordInputLayout = findViewById(R.id.passwordInputLayout)
        confirmPasswordInputLayout = findViewById(R.id.confirmPasswordInputLayout)
        
        fullNameEditText = findViewById(R.id.fullNameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)
        
        registerButton = findViewById(R.id.registerButton)
        loginTextView = findViewById(R.id.loginTextView)
    }

    private fun setupClickListeners() {
        registerButton.setOnClickListener {
            performRegistration()
        }

        loginTextView.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    private fun performRegistration() {
        val fullName = fullNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()

        // Reset errors
        fullNameInputLayout.error = null
        emailInputLayout.error = null
        passwordInputLayout.error = null
        confirmPasswordInputLayout.error = null

        // Validate inputs
        if (fullName.isEmpty()) {
            fullNameInputLayout.error = getString(R.string.required_field)
            return
        }

        if (fullName.length < 3) {
            fullNameInputLayout.error = "Name must be at least 3 characters"
            return
        }

        if (email.isEmpty()) {
            emailInputLayout.error = getString(R.string.required_field)
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.error = getString(R.string.error_invalid_email)
            return
        }

        if (password.isEmpty()) {
            passwordInputLayout.error = getString(R.string.required_field)
            return
        }

        if (password.length < 6) {
            passwordInputLayout.error = "Password must be at least 6 characters"
            return
        }

        if (confirmPassword.isEmpty()) {
            confirmPasswordInputLayout.error = getString(R.string.required_field)
            return
        }

        if (password != confirmPassword) {
            confirmPasswordInputLayout.error = getString(R.string.error_password_mismatch)
            return
        }

        // Save user data to SharedPreferences
        val sharedPreferences = getSharedPreferences("HealthyMealPrefs", MODE_PRIVATE)
        sharedPreferences.edit().apply {
            putString("user_name", fullName)
            putString("user_email", email)
            putString("user_password", password)
            putBoolean("isLoggedIn", true)
            apply()
        }

        Toast.makeText(this, getString(R.string.success_register), Toast.LENGTH_SHORT).show()

        // Navigate to Dashboard
        val intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}

