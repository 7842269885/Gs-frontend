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

class UserTypeActivity : AppCompatActivity() {

    private var selectedType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_type)

        val cardUrban = findViewById<MaterialCardView>(R.id.cardUrban)
        val cardBalcony = findViewById<MaterialCardView>(R.id.cardBalcony)
        val cardBackyard = findViewById<MaterialCardView>(R.id.cardBackyard)
        val btnContinue = findViewById<MaterialButton>(R.id.btnContinue)
        val btnBack = findViewById<android.widget.ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        val cards = listOf(cardUrban, cardBalcony, cardBackyard)

        cardUrban.setOnClickListener { selectCard(cardUrban, "Urban", cards) }
        cardBalcony.setOnClickListener { selectCard(cardBalcony, "Balcony", cards) }
        cardBackyard.setOnClickListener { selectCard(cardBackyard, "Backyard", cards) }

        btnContinue.setOnClickListener {
            if (selectedType != null) {
                val sessionManager = com.simats.growsmart.data.repo.SessionManager(this)
                val userId = sessionManager.getUserId()
                val apiRepo = com.simats.growsmart.data.repo.ApiRepository()

                btnContinue.isEnabled = false
                btnContinue.text = "Saving..."

                lifecycleScope.launch {
                    MockRepository.getInstance().updateUser(gardenType = selectedType)

                    val profileResult = apiRepo.getProfile(userId)
                    if (profileResult.isSuccess) {
                        val currentProfile = profileResult.getOrNull()
                        if (currentProfile != null) {
                            val updatedProfile = currentProfile.copy(userType = selectedType!!)
                            apiRepo.updateProfile(userId, updatedProfile)
                        }
                    }
                    startActivity(Intent(this@UserTypeActivity, LocationSetupActivity::class.java))
                    finish()
                }
            } else {
                Toast.makeText(this, "Please select a type", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun selectCard(selectedCard: MaterialCardView, type: String, allCards: List<MaterialCardView>) {
        selectedType = type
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
