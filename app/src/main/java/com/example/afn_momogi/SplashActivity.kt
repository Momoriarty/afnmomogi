package com.example.afn_momogi

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val sharedPref = getSharedPreferences("GmsPrefs", Context.MODE_PRIVATE)
            val isLoggedIn = sharedPref.getBoolean("isLoggedIn", false)
            val hasSeenOnboarding = sharedPref.getBoolean("hasSeenOnboarding", false)

            val role = sharedPref.getString("role", "Peserta")
            val targetIntent = when {
                isLoggedIn && role == "Admin Panitia" -> Intent(this, AdminActivity::class.java)
                isLoggedIn -> Intent(this, MainActivity::class.java)
                !hasSeenOnboarding -> Intent(this, OnboardingActivity::class.java)
                else -> Intent(this, LoginActivity::class.java)
            }
            startActivity(targetIntent)
            finish()
        }, 1800)
    }
}