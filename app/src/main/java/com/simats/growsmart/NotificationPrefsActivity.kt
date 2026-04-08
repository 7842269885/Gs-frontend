package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class NotificationPrefsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_prefs)

        val btnFinish = findViewById<MaterialButton>(R.id.btnFinish)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnFinish.setOnClickListener {
            val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
            val userId = sessionManager.getUserId()
            
            if (userId != -1) {
                val repo = com.simats.growsmart.data.repo.MockRepository.getInstance()
                val apiRepo = com.simats.growsmart.data.repo.ApiRepository()
                val user = repo.getUser()
                
                btnFinish.isEnabled = false
                btnFinish.text = "Saving Profile..."

                lifecycleScope.launch {
                    val profileDto = com.simats.growsmart.data.remote.ProfileDto(
                        userId = userId,
                        userType = user.gardenType,
                        location = user.location,
                        gardenSize = user.spaceSize,
                        phone = sessionManager.getUserPhone(),
                        primaryInterest = "General", // Default for now
                        receiveReminders = true,
                        receiveWeatherAlerts = true
                    )
                    
                    val result = apiRepo.updateProfile(userId, profileDto)
                    
                    if (result.isSuccess) {
                        // Setup complete, go to Main Dashboard
                        val intent = Intent(this@NotificationPrefsActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        btnFinish.isEnabled = true
                        btnFinish.text = "Finish"
                        android.widget.Toast.makeText(this@NotificationPrefsActivity, "Failed to save profile: ${result.exceptionOrNull()?.message}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            } else {
                // Should not happen if logged in
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
