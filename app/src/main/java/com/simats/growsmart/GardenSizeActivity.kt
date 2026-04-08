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

class GardenSizeActivity : AppCompatActivity() {

    private var selectedSize: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_garden_size)

        val cardSmall = findViewById<MaterialCardView>(R.id.cardSmall)
        val cardMedium = findViewById<MaterialCardView>(R.id.cardMedium)
        val cardLarge = findViewById<MaterialCardView>(R.id.cardLarge)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        val cards = listOf(cardSmall, cardMedium, cardLarge)

        cardSmall.setOnClickListener { selectCard(cardSmall, "Small", cards) }
        cardMedium.setOnClickListener { selectCard(cardMedium, "Medium", cards) }
        cardLarge.setOnClickListener { selectCard(cardLarge, "Large", cards) }

        btnContinue.setOnClickListener {
            if (selectedSize != null) {
                val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
                val userId = sessionManager.getUserId()
                val apiRepo = com.simats.growsmart.data.repo.ApiRepository()

                btnContinue.isEnabled = false
                btnContinue.text = "Saving..."

                lifecycleScope.launch {
                    MockRepository.getInstance().updateUser(spaceSize = selectedSize)

                    val profileResult = apiRepo.getProfile(userId)
                    if (profileResult.isSuccess) {
                        val currentProfile = profileResult.getOrNull()
                        if (currentProfile != null) {
                            val updatedProfile = currentProfile.copy(gardenSize = selectedSize!!)
                            apiRepo.updateProfile(userId, updatedProfile)
                        }
                    }
                    startActivity(Intent(this@GardenSizeActivity, CropInterestActivity::class.java))
                    finish()
                }
            } else {
                Toast.makeText(this, "Please select a size", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun selectCard(selectedCard: MaterialCardView, size: String, allCards: List<MaterialCardView>) {
        selectedSize = size
        for (card in allCards) {
            if (card == selectedCard) {
                card.strokeWidth = 4
                card.cardElevation = 8f
            } else {
                card.strokeWidth = 0
                card.cardElevation = 2f
            }
        }
    }
}
