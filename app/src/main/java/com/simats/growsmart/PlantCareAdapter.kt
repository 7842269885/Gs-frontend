package com.simats.growsmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.growsmart.data.models.PlantGuide

class PlantCareAdapter(
    private var plants: List<PlantGuide>,
    private val onItemClick: (PlantGuide) -> Unit
) : RecyclerView.Adapter<PlantCareAdapter.ViewHolder>() {

    private var filteredList: List<PlantGuide> = plants
    private var currentQuery: String = ""
    private var currentCategory: String = "All"

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivImage: ImageView = view.findViewById(R.id.ivPlantImage)
        val tvName: TextView = view.findViewById(R.id.tvPlantName)
        val tvLabel: TextView = view.findViewById(R.id.tvPlantLabel)
        val tvWater: TextView = view.findViewById(R.id.tvWaterInfo)
        val tvSun: TextView = view.findViewById(R.id.tvSunInfo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_plant_care_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val plant = filteredList[position]
        holder.tvName.text = plant.name
        holder.tvLabel.text = plant.category
        holder.tvWater.text = "${plant.wateringLevel} Water"
        holder.tvSun.text = plant.sunlightLevel
        
        if (plant.imageResId != 0) {
            holder.ivImage.setImageResource(plant.imageResId)
        } else {
            holder.ivImage.setImageResource(R.drawable.ic_plant_placeholder)
        }
        
        holder.itemView.setOnClickListener { onItemClick(plant) }
    }

    override fun getItemCount() = filteredList.size

    fun filter(query: String = currentQuery, category: String = currentCategory) {
        currentQuery = query
        currentCategory = category
        
        filteredList = plants.filter { plant ->
            val matchQuery = plant.name.contains(query, ignoreCase = true)
            val matchCategory = category == "All" || plant.category.equals(category, ignoreCase = true)
            matchQuery && matchCategory
        }
        notifyDataSetChanged()
    }
}
