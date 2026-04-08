package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.simats.growsmart.data.repo.MockRepository

class PlantCareGuideActivity : AppCompatActivity() {

    private lateinit var adapter: PlantCareAdapter
    private lateinit var tvEmptyState: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_care_guide)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        val rvPlants = findViewById<RecyclerView>(R.id.rvPlantLibrary)
        val searchView = findViewById<SearchView>(R.id.searchView)
        val filterChipGroup = findViewById<ChipGroup>(R.id.filterChipGroup)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        val plants = MockRepository.getInstance().getPlantGuides()
        adapter = PlantCareAdapter(plants) { plant ->
            val intent = Intent(this, PlantCareDetailActivity::class.java)
            intent.putExtra("PLANT_NAME", plant.name)
            startActivity(intent)
        }

        rvPlants.layoutManager = GridLayoutManager(this, 2)
        rvPlants.adapter = adapter

        // Register adapter data observer to handle empty state
        adapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onChanged() {
                super.onChanged()
                updateEmptyState()
            }
        })

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                val selectedChipId = filterChipGroup.checkedChipId
                val category = if (selectedChipId != View.NO_ID) {
                    findViewById<Chip>(selectedChipId).text.toString()
                } else "All"
                adapter.filter(newText ?: "", category)
                return true
            }
        })

        filterChipGroup.setOnCheckedChangeListener { group, checkedId ->
            val category = if (checkedId != View.NO_ID) {
                findViewById<Chip>(checkedId).text.toString()
            } else "All"
            val query = searchView.query.toString()
            adapter.filter(query, category)
        }
    }

    private fun updateEmptyState() {
        if (adapter.itemCount == 0) {
            tvEmptyState.visibility = View.VISIBLE
        } else {
            tvEmptyState.visibility = View.GONE
        }
    }
}
