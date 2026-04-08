package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.simats.growsmart.data.repo.MockRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class CropInterestActivity : AppCompatActivity() {

    private val selectedInterests = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crop_interest)

        val cardVegetables = findViewById<MaterialCardView>(R.id.cardVegetables)
        val cardFruits = findViewById<MaterialCardView>(R.id.cardFruits)
        val cardHerbs = findViewById<MaterialCardView>(R.id.cardHerbs)
        val cardOrnamental = findViewById<MaterialCardView>(R.id.cardOrnamental)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        cardVegetables.setOnClickListener { toggleInterest(cardVegetables, "Vegetables") }
        cardFruits.setOnClickListener { toggleInterest(cardFruits, "Fruits") }
        cardHerbs.setOnClickListener { toggleInterest(cardHerbs, "Herbs") }
        cardOrnamental.setOnClickListener { toggleInterest(cardOrnamental, "Ornamental") }

        btnContinue.setOnClickListener {
            if (selectedInterests.isNotEmpty()) {
                val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
                val userId = sessionManager.getUserId()
                val apiRepo = com.simats.growsmart.data.repo.ApiRepository()

                btnContinue.isEnabled = false
                btnContinue.text = "Saving..."

                lifecycleScope.launch {
                    val interests = selectedInterests.joinToString(", ")
                    MockRepository.getInstance().updateUser(primaryInterest = interests)

                    val profileResult = apiRepo.getProfile(userId)
                    if (profileResult.isSuccess) {
                        val currentProfile = profileResult.getOrNull()
                        if (currentProfile != null) {
                            val updatedProfile = currentProfile.copy(primaryInterest = interests)
                            apiRepo.updateProfile(userId, updatedProfile)
                        }
                    }
                    startActivity(Intent(this@CropInterestActivity, NotificationPrefsActivity::class.java))
                    finish()
                }
            } else {
                Toast.makeText(this, "Please select at least one interest", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleInterest(card: MaterialCardView, interest: String) {
        if (selectedInterests.contains(interest)) {
            selectedInterests.remove(interest)
            card.setCardBackgroundColor(android.graphics.Color.WHITE)
            card.strokeWidth = resources.getDimensionPixelSize(R.dimen.card_stroke_default)
            card.cardElevation = 4f
        } else {
            selectedInterests.add(interest)
            card.setCardBackgroundColor(resources.getColor(R.color.accent_blue))
            card.strokeWidth = resources.getDimensionPixelSize(R.dimen.card_stroke_active)
            card.cardElevation = 12f
        }
    }
}
