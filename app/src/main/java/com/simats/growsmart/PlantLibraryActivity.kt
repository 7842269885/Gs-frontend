package com.simats.growsmart

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.data.remote.PlantSpecies
import com.simats.growsmart.data.repo.ApiRepository
import kotlinx.coroutines.launch

class PlantLibraryActivity : AppCompatActivity() {

    private lateinit var rvSpecies: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var etSearch: EditText
    private val apiRepo = ApiRepository()
    private var allSpecies = listOf<PlantSpecies>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_plant_library)

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }

        rvSpecies = findViewById(R.id.rv_species)
        progressBar = findViewById(R.id.progress_bar)
        etSearch = findViewById(R.id.et_search_species)

        rvSpecies.layoutManager = LinearLayoutManager(this)

        loadSpecies()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterSpecies(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadSpecies() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            val result = apiRepo.getAllSpecies()
            progressBar.visibility = View.GONE
            if (result.isSuccess) {
                allSpecies = result.getOrNull() ?: emptyList()
                updateList(allSpecies)
            } else {
                Toast.makeText(this@PlantLibraryActivity, "Failed to load library", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun filterSpecies(query: String) {
        val filtered = allSpecies.filter { 
            it.commonName.contains(query, ignoreCase = true) || 
            it.scientificName.contains(query, ignoreCase = true) 
        }
        updateList(filtered)
    }

    private fun updateList(list: List<PlantSpecies>) {
        rvSpecies.adapter = SpeciesAdapter(list) { species ->
            // Show details or go to Add Plant with this species
            Toast.makeText(this, "Selected: ${species.commonName}", Toast.LENGTH_SHORT).show()
        }
    }
}
