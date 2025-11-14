package com.example.mhike.ui.observation

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mhike.R
import com.example.mhike.data.model.Observation

class ObservationAdapter(
    private var observations: List<Observation>,
    private val onItemClick: (Observation) -> Unit
) : RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder>() {

    class ObservationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val observationText: TextView = itemView.findViewById(R.id.tv_observation)
        val timeText: TextView = itemView.findViewById(R.id.tv_time)
        val commentsText: TextView = itemView.findViewById(R.id.tv_comments)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObservationViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_observation, parent, false)
        return ObservationViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: ObservationViewHolder, position: Int) {
        val currentItem = observations[position]
        holder.observationText.text = currentItem.observation
        holder.timeText.text = currentItem.time

        if (currentItem.comments.isNullOrEmpty()) {
            holder.commentsText.visibility = View.GONE
        } else {
            holder.commentsText.visibility = View.VISIBLE
            holder.commentsText.text = currentItem.comments
        }

        holder.itemView.setOnClickListener {
            onItemClick(currentItem)
        }
    }

    override fun getItemCount() = observations.size

    fun updateObservations(newObservations: List<Observation>) {
        observations = newObservations
        notifyDataSetChanged()
    }
}