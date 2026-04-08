package com.simats.growsmart

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.material.appbar.CollapsingToolbarLayout
import android.widget.TextView
import android.view.View
import com.simats.growsmart.data.repo.MockRepository
import com.simats.growsmart.data.models.PlantGuide

class PlantCultivationDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_cultivation_detail)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val cropName = intent.getStringExtra("CROP_NAME") ?: "Tomato"
        val mode = intent.getStringExtra(PlantSearchActivity.EXTRA_GUIDE_MODE) ?: PlantSearchActivity.MODE_CULTIVATION
        
        val guideTitle = if (mode == PlantSearchActivity.MODE_CULTIVATION) "$cropName Cultivation" else "$cropName Care Guide"
        findViewById<CollapsingToolbarLayout>(R.id.collapsingToolbar).title = guideTitle

        val tvPlacement = findViewById<TextView>(R.id.tvPlacement)
        val tvSoilPrep = findViewById<TextView>(R.id.tvSoilPrep)
        val tvPlantingGuide = findViewById<TextView>(R.id.tvPlantingGuide)
        val tvIrrigationGuide = findViewById<TextView>(R.id.tvIrrigationGuide)
        val tvHarvestGuide = findViewById<TextView>(R.id.tvHarvestGuide)
        val tvGrowthDuration = findViewById<TextView>(R.id.tvGrowthDuration)
        val tvCareTips = findViewById<TextView>(R.id.tvCareTips)

        val plant = MockRepository.getInstance().getPlantGuides().find { it.name.equals(cropName, ignoreCase = true) }
            ?: MockRepository.getInstance().getPlantGuides()[0]

        tvPlacement.text = "Sunlight: ${plant.sunlight}\nPlacement: ${plant.placement}"
        tvSoilPrep.text = plant.soilPrep
        tvPlantingGuide.text = plant.plantingGuide
        tvIrrigationGuide.text = "Recommended: ${plant.waterRequirement}\nBest Timing: ${plant.wateringTime}\n\n${plant.irrigationGuide}"
        tvHarvestGuide.text = plant.harvestGuide
        tvGrowthDuration.text = plant.growthDuration
        tvCareTips.text = plant.careTips

        if (mode == PlantSearchActivity.MODE_CARE) {
            findViewById<TextView>(R.id.tvSoilPrepLabel)?.text = "Soil Maintenance"
        }
    }
}
