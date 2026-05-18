package com.kaushalya.karnataka

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkerAdapter(
    private var workers: List<Worker>,
    private val onItemClick: (Worker) -> Unit
) : RecyclerView.Adapter<WorkerAdapter.WorkerViewHolder>() {

    inner class WorkerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView       = itemView.findViewById(R.id.tvWorkerName)
        val tvSkill: TextView      = itemView.findViewById(R.id.tvWorkerSkill)
        val tvLocation: TextView   = itemView.findViewById(R.id.tvWorkerLocation)
        val tvExperience: TextView = itemView.findViewById(R.id.tvWorkerExperience)
        val ratingBar: RatingBar   = itemView.findViewById(R.id.ratingBarWorker)
        val tvRatingCount: TextView = itemView.findViewById(R.id.tvRatingCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_worker, parent, false)
        return WorkerViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorkerViewHolder, position: Int) {
        val worker = workers[position]
        holder.tvName.text        = worker.name
        holder.tvSkill.text       = worker.skill
        holder.tvLocation.text    = "📍 ${worker.location}"
        holder.tvExperience.text  = "${worker.experience} exp"
        holder.ratingBar.rating   = worker.rating.toFloat()
        holder.tvRatingCount.text = "(${worker.ratingCount})"
        holder.itemView.setOnClickListener { onItemClick(worker) }
    }

    override fun getItemCount() = workers.size

    fun updateList(newList: List<Worker>) {
        workers = newList
        notifyDataSetChanged()
    }
}