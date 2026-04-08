package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.simats.growsmart.data.repo.ApiRepository
import com.simats.growsmart.data.repo.SessionManager
import kotlinx.coroutines.launch

class CropRecommendationActivity : AppCompatActivity() {
    private val apiRepo = ApiRepository()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crop_recommendation)

        sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId()
        val container = findViewById<LinearLayout>(R.id.recommendationsContainer)
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        
        toolbar.setNavigationOnClickListener {
            finish()
        }
        
        val soilType = intent.getStringExtra("SOIL_TYPE") ?: "Generic"
        val landSize = intent.getStringExtra("LAND_SIZE") ?: "Unknown"

        // Add tailored summary
        val summaryTv = TextView(this).apply {
            val formattedSoil = if (soilType.lowercase() == "generic") "any" else "$soilType"
            val formattedSpace = if (landSize.lowercase() == "unknown") "available" else landSize
            text = "Best for your garden: Tailored for $formattedSoil soil in $formattedSpace space."
            setTextColor(getColor(R.color.blue_primary))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            setPadding(0, 0, 0, 32)
            setTypeface(null, android.graphics.Typeface.ITALIC)
        }
        container.addView(summaryTv)

        if (userId != -1) {
            lifecycleScope.launch {
                val result = apiRepo.getRecommendations(userId)
                if (result.isSuccess) {
                    val recommendations = result.getOrNull() ?: emptyList()
                    if (recommendations.isEmpty()) {
                        showEmptyState(container, soilType)
                    } else {
                        displayRecommendations(container, recommendations)
                    }
                } else {
                    showErrorState(container)
                }
            }
        } else {
            showErrorState(container, "Please login to see tailored recommendations.")
        }
    }

    private fun displayRecommendations(container: LinearLayout, recommendations: List<com.simats.growsmart.data.remote.RecommendationDto>) {
        recommendations.forEach { rec ->
            val item = LayoutInflater.from(this).inflate(R.layout.item_crop_recommendation, container, false)
            
            item.findViewById<TextView>(R.id.tvCropName).text = rec.name
            item.findViewById<TextView>(R.id.tvDifficulty).text = "Tags: ${rec.tags.joinToString(", ")}"
            item.findViewById<TextView>(R.id.tvDuration).text = rec.description
            
            // Hide specific details not provided by simple API
            item.findViewById<TextView>(R.id.tvWaterReq).visibility = android.view.View.GONE
            item.findViewById<TextView>(R.id.tvSpaceReq).visibility = android.view.View.GONE

            item.setOnClickListener {
                val intent = Intent(this, CultivationGuideActivity::class.java)
                intent.putExtra("CROP_NAME", rec.name)
                startActivity(intent)
            }

            container.addView(item)
        }
    }

    private fun showEmptyState(container: LinearLayout, soilType: String) {
        val emptyTv = TextView(this).apply {
            text = "No specific matches found for '$soilType'. Showing general suggestions."
            setPadding(0, 32, 0, 0)
        }
        container.addView(emptyTv)
    }

    private fun showErrorState(container: LinearLayout, message: String = "Failed to load recommendations. Please try again later.") {
        val errorTv = TextView(this).apply {
            text = message
            setTextColor(android.graphics.Color.RED)
            setPadding(0, 32, 0, 0)
        }
        container.addView(errorTv)
    }
}
