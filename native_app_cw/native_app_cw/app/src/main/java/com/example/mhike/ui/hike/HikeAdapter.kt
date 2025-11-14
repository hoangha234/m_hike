package com.example.mhike.ui.hike

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mhike.R
import com.example.mhike.data.model.Hike

class HikeAdapter(
    private var hikes: List<Hike>,
    private val onItemClick: (Hike) -> Unit
) : RecyclerView.Adapter<HikeAdapter.HikeViewHolder>() {

    class HikeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.hike_name)
        val locationTextView: TextView = itemView.findViewById(R.id.hike_location)
        val dateTextView: TextView = itemView.findViewById(R.id.hike_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HikeViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.hike_item, parent, false)
        return HikeViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: HikeViewHolder, position: Int) {
        val currentItem = hikes[position]
        holder.nameTextView.text = currentItem.name
        holder.locationTextView.text = currentItem.location
        holder.dateTextView.text = currentItem.date

        holder.itemView.setOnClickListener {
            onItemClick(currentItem)
        }
    }

    override fun getItemCount() = hikes.size

    fun updateHikes(newHikes: List<Hike>) {
        hikes = newHikes
        notifyDataSetChanged()
    }
}