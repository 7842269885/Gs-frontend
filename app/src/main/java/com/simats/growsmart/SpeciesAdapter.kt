package com.simats.growsmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.data.remote.PlantSpecies

class SpeciesAdapter(private val speciesList: List<PlantSpecies>, private val onItemClick: (PlantSpecies) -> Unit) :
    RecyclerView.Adapter<SpeciesAdapter.SpeciesViewHolder>() {

    class SpeciesViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_species_name)
        val tvScientificName: TextView = view.findViewById(R.id.tv_scientific_name)
        val tvDescription: TextView = view.findViewById(R.id.tv_species_description)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpeciesViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_species, parent, false)
        return SpeciesViewHolder(view)
    }

    override fun onBindViewHolder(holder: SpeciesViewHolder, position: Int) {
        val species = speciesList[position]
        holder.tvName.text = species.commonName
        holder.tvScientificName.text = species.scientificName
        holder.tvDescription.text = species.description
        holder.itemView.setOnClickListener { onItemClick(species) }
    }

    override fun getItemCount(): Int = speciesList.size
}
