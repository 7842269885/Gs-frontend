package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity

class CultivationGuideActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cultivation_guide)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Section 1: Soil Prep
        findViewById<View>(R.id.cardSoilPrep).setOnClickListener {
            openTopicDetail("Soil Preparation", "Good soil is the foundation of a healthy garden. For terrace gardens, use a mix of 30% Cocopeat, 30% Compost, and 40% Garden Soil. Ensure it is well-draining and rich in organic matter.")
        }

        // Section 2: Plant Selection - Opens Searchable Library
        findViewById<View>(R.id.cardPlantSelection).setOnClickListener {
            val intent = Intent(this, PlantSearchActivity::class.java)
            intent.putExtra(PlantSearchActivity.EXTRA_GUIDE_MODE, PlantSearchActivity.MODE_CULTIVATION)
            startActivity(intent)
        }

        // Section 3: Sowing Method
        findViewById<View>(R.id.cardSowing).setOnClickListener {
            openTopicDetail("Sowing Method", "A general rule: sow seeds at a depth twice their size. Small seeds can be scattered on top and covered lightly. Keep the soil moist until germination occurs.")
        }

        // Section 4: Irrigation Planning
        findViewById<View>(R.id.cardIrrigation).setOnClickListener {
            openTopicDetail("Irrigation Planning", "Water your plants early in the morning or late in the evening to minimize evaporation. Avoid watering the leaves directly to prevent fungal diseases. Consistency is key!")
        }

        // Section 5: Fertilizer Management
        findViewById<View>(R.id.cardFertilizer).setOnClickListener {
            openTopicDetail("Fertilizer Management", "Organic fertilizers like Vermicompost or Neem Cake are best for home gardens. Apply every 15-20 days during the growing season for optimal results.")
        }

        // Section 6: Pest Control
        findViewById<View>(R.id.cardPestControl).setOnClickListener {
            openTopicDetail("Pest & Disease Prevention", "Prevention is better than cure. Use Neem Oil spray weekly as a preventive measure. If you see pests like Aphids, wash them off with a gentle spray of water or soapy water.")
        }

        // Section 7: Growth Timeline
        findViewById<View>(R.id.cardTimeline).setOnClickListener {
            openTopicDetail("Growth Timeline", "Plants go through Germination, Vegetative growth, Flowering, and Fruiting. Understanding these stages helps you provide the right care at the right time.")
        }

        // Section 8: Harvesting Guide
        findViewById<View>(R.id.cardHarvesting).setOnClickListener {
            openTopicDetail("Harvesting Guide", "Harvest in the morning when the temperature is cool. Use sharp tools to avoid damaging the plant. Pick vegetables like Okra or Chillies frequently to encourage more growth.")
        }
    }

    private fun openTopicDetail(title: String, content: String) {
        val intent = Intent(this, GuideTopicDetailActivity::class.java)
        intent.putExtra("TOPIC_TITLE", title)
        intent.putExtra("TOPIC_CONTENT", content)
        startActivity(intent)
    }
}
