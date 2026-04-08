package com.simats.growsmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.simats.growsmart.data.repo.SessionManager
import com.simats.growsmart.data.repo.ApiRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.simats.growsmart.data.remote.PlantDto
import com.simats.growsmart.data.remote.RecommendationDto

import android.content.Intent

class GrowthTrackerActivity : AppCompatActivity() {
    private lateinit var sessionManager: SessionManager
    private val apiRepo = ApiRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_growth_tracker)
        sessionManager = SessionManager(this)

        findViewById<View>(R.id.btnAddPlant).setOnClickListener {
            startActivity(Intent(this, AddPlantActivity::class.java))
        }

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        loadGardenCrops()
    }

    override fun onResume() {
        super.onResume()
        loadGardenCrops()
    }

    private fun loadGardenCrops() {
        val userId = sessionManager.getUserId()
        if (userId == -1) return

        val userContainer = findViewById<LinearLayout>(R.id.userPlantsContainer)
        val recommendationsContainer = findViewById<LinearLayout>(R.id.recommendationsContainer)
        
        userContainer?.removeAllViews()
        recommendationsContainer?.removeAllViews()

        if (userContainer == null || recommendationsContainer == null) {
            android.util.Log.e("GrowthTracker", "Containers not found in layout!")
            return
        }

        lifecycleScope.launch {
            // 1. Load User Added Plants
            val plantsResult = apiRepo.getUserPlants(userId)
            if (plantsResult.isSuccess) {
                val plants = plantsResult.getOrNull() ?: emptyList()
                if (plants.isEmpty()) {
                    val emptyTv = TextView(this@GrowthTrackerActivity).apply {
                        text = "No plants added yet. Click + Add Plant to start!"
                        setPadding(0, 16, 0, 16)
                        setTextColor(getColor(R.color.text_secondary))
                    }
                    userContainer.addView(emptyTv)
                } else {
                    plants.forEach { plant ->
                        val card = LayoutInflater.from(this@GrowthTrackerActivity).inflate(R.layout.item_crop_growth, userContainer, false)
                        card.findViewById<TextView>(R.id.tvCropName).text = plant.name
                        card.findViewById<TextView>(R.id.tvGrowthStage).text = "Stage: Growing"
                        card.findViewById<TextView>(R.id.tvDayCount).text = "Planted: ${plant.datePlanted}"
                        card.findViewById<TextView>(R.id.tvHealthStatus).text = "Status: ${plant.healthStatus}"
                        card.findViewById<TextView>(R.id.tvWaterReminder).text = "Frequency: Every ${plant.waterFrequencyDays} days"
                        card.findViewById<TextView>(R.id.tvWaterStatus).text = "Good"
                        
                        // Default progress for visual
                        val progressIndicator = card.findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(R.id.progressGrowth)
                        progressIndicator.progress = 30 
                        userContainer.addView(card)
                    }
                }
            }

            // 2. Load Recommendations
            val recommendationsResult = apiRepo.getRecommendations(userId)
            if (recommendationsResult.isSuccess) {
                val recommendations = recommendationsResult.getOrNull() ?: emptyList()
                recommendations.forEach { crop ->
                    val item = LayoutInflater.from(this@GrowthTrackerActivity).inflate(R.layout.item_crop_growth, recommendationsContainer, false)
                    item.findViewById<TextView>(R.id.tvCropName).text = crop.name
                    item.findViewById<TextView>(R.id.tvGrowthStage).text = crop.description
                    item.findViewById<TextView>(R.id.tvDayCount).text = "Ideal for you"
                    item.findViewById<TextView>(R.id.tvHealthStatus).text = "Tags: ${crop.tags.joinToString(", ")}"
                    item.findViewById<TextView>(R.id.tvWaterStatus).text = "Low"
                    
                    val progressIndicator = item.findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(R.id.progressGrowth)
                    progressIndicator.visibility = View.GONE
                    
                    recommendationsContainer.addView(item)
                }
            }
        }
    }
}
