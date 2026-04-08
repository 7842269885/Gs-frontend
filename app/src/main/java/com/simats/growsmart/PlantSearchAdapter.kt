package com.simats.growsmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.data.models.PlantGuide

class PlantSearchAdapter(
    private var plants: List<PlantGuide>,
    private val onItemClick: (PlantGuide) -> Unit
) : RecyclerView.Adapter<PlantSearchAdapter.PlantViewHolder>() {

    private var filteredPlants = plants

    class PlantViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvPlantName)
        val tvType: TextView = view.findViewById(R.id.tvPlantType)
        val imgPlant: ImageView = view.findViewById(R.id.imgPlant)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plant_search, parent, false)
        return PlantViewHolder(view)
    }

    override fun onBindViewHolder(holder: PlantViewHolder, position: Int) {
        val plant = filteredPlants[position]
        holder.tvName.text = plant.name
        holder.tvType.text = plant.category
        
        // Use default icons for now as we don't have individual plant images in drawable
        holder.imgPlant.setImageResource(R.drawable.ic_plant_sprout)

        holder.itemView.setOnClickListener {
            onItemClick(plant)
        }
    }

    override fun getItemCount() = filteredPlants.size

    fun filter(query: String) {
        filteredPlants = if (query.isEmpty()) {
            plants
        } else {
            plants.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.category.contains(query, ignoreCase = true) 
            }
        }
        notifyDataSetChanged()
    }
}
