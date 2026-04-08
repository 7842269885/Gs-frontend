package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.data.repo.MockRepository

class PlantSearchActivity : AppCompatActivity() {

    private lateinit var adapter: PlantSearchAdapter
    private var guideMode: String = "CULTIVATION" // Default

    companion object {
        const val EXTRA_GUIDE_MODE = "EXTRA_GUIDE_MODE"
        const val MODE_CULTIVATION = "CULTIVATION"
        const val MODE_CARE = "CARE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_search)

        guideMode = intent.getStringExtra(EXTRA_GUIDE_MODE) ?: MODE_CULTIVATION

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        val title = if (guideMode == MODE_CULTIVATION) "Cultivation Guide Search" else "Plant Care Search"
        supportActionBar?.title = title

        toolbar.setNavigationOnClickListener {
            finish()
        }

        val rvPlants = findViewById<RecyclerView>(R.id.rvPlants)
        val searchView = findViewById<SearchView>(R.id.searchView)

        val plantGuides = MockRepository.getInstance().getPlantGuides()
        
        adapter = PlantSearchAdapter(plantGuides) { plant ->
            val intent = Intent(this, PlantCultivationDetailActivity::class.java)
            intent.putExtra("CROP_NAME", plant.name)
            intent.putExtra(EXTRA_GUIDE_MODE, guideMode)
            startActivity(intent)
        }

        rvPlants.layoutManager = LinearLayoutManager(this)
        rvPlants.adapter = adapter

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter(newText ?: "")
                return true
            }
        })
    }
}
