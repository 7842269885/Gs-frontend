package com.simats.growsmart

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.simats.growsmart.data.repo.MockRepository

class PlantCareDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_care_detail)

        val plantName = intent.getStringExtra("PLANT_NAME") ?: "Tomato"
        val careInfo = MockRepository.getInstance().getPlantCareInfo(plantName)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "" // Using custom layout title

        toolbar.setNavigationOnClickListener { finish() }

        // Bind data
        findViewById<TextView>(R.id.tvDetailName).text = careInfo.plantName
        findViewById<TextView>(R.id.tvScientificName).text = careInfo.scientificName
        findViewById<TextView>(R.id.tvPlantType).text = careInfo.plantType
        findViewById<TextView>(R.id.tvWateringInfo).text = careInfo.watering
        findViewById<TextView>(R.id.tvSunlightInfo).text = careInfo.sunlight
        findViewById<TextView>(R.id.tvSoilInfo).text = careInfo.soil
        findViewById<TextView>(R.id.tvTempInfo).text = careInfo.temperature
        findViewById<TextView>(R.id.tvFertilizerInfo).text = careInfo.fertilizer
        findViewById<TextView>(R.id.tvProblemsInfo).text = careInfo.commonProblems
        findViewById<TextView>(R.id.tvPestsInfo).text = careInfo.pests
        findViewById<TextView>(R.id.tvBenefitsInfo).text = careInfo.benefits
        findViewById<TextView>(R.id.tvCareTipsInfo).text = careInfo.careTips
    }
}
