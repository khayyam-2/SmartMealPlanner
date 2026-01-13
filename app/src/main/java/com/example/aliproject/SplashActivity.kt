package com.example.aliproject

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private val splashDuration: Long = 3000 // 3 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Initialize views
        val logo: ImageView = findViewById(R.id.splashLogo)
        val appName: TextView = findViewById(R.id.splashAppName)
        val tagline: TextView = findViewById(R.id.splashTagline)

        // Load animations
        val fadeInAnimation = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        val slideUpAnimation = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)

        // Apply animations
        logo.startAnimation(fadeInAnimation)
        appName.startAnimation(slideUpAnimation)
        tagline.startAnimation(fadeInAnimation)

        // Navigate to next screen after splash duration
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, splashDuration)
    }

    private fun navigateToNextScreen() {
        val sharedPreferences = getSharedPreferences("HealthyMealPrefs", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)

        val intent = if (isLoggedIn) {
            Intent(this, DashboardActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }

        startActivity(intent)
        finish()
        
        // Add smooth transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}

