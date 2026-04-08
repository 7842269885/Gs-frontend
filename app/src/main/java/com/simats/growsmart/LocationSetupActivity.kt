package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.simats.growsmart.data.repo.MockRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class LocationSetupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location_setup)

        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val btnDetectLocation = findViewById<MaterialButton>(R.id.btnDetectLocation)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        btnDetectLocation.setOnClickListener {
            // Placeholder for location detection
            etLocation.setText("Chennai, India")
            Toast.makeText(this, "Location detected", Toast.LENGTH_SHORT).show()
        }

        btnContinue.setOnClickListener {
            val location = etLocation.text.toString()
            if (location.isNotEmpty()) {
                val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
                val userId = sessionManager.getUserId()
                val apiRepo = com.simats.growsmart.data.repo.ApiRepository()
                
                btnContinue.isEnabled = false
                btnContinue.text = "Saving..."

                lifecycleScope.launch {
                    // Update MockRepository (as a temporary cache for other screens)
                    MockRepository.getInstance().updateUser(location = location)

                    val profileResult = apiRepo.getProfile(userId)
                    if (profileResult.isSuccess) {
                        val currentProfile = profileResult.getOrNull()
                        if (currentProfile != null) {
                            val updatedProfile = currentProfile.copy(location = location)
                            apiRepo.updateProfile(userId, updatedProfile)
                        }
                    }
                    startActivity(Intent(this@LocationSetupActivity, GardenSizeActivity::class.java))
                    finish()
                }
            } else {
                Toast.makeText(this, "Please enter your city", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
