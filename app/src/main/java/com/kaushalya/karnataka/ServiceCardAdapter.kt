package com.kaushalya.karnataka

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ServiceCardAdapter(
    private var services: MutableList<ServiceCard>,
    private val isOwner: Boolean = false,
    private val onEdit: (ServiceCard, Int) -> Unit = { _, _ -> },
    private val onDelete: (Int) -> Unit = {}
) : RecyclerView.Adapter<ServiceCardAdapter.ServiceViewHolder>() {

    inner class ServiceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvServiceName  : TextView     = itemView.findViewById(R.id.tvServiceName)
        val tvServicePrice : TextView     = itemView.findViewById(R.id.tvServicePrice)
        val btnEdit        : ImageButton  = itemView.findViewById(R.id.btnEditService)
        val btnDelete      : ImageButton  = itemView.findViewById(R.id.btnDeleteService)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service_card, parent, false)
        return ServiceViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        val service = services[position]
        holder.tvServiceName.text  = service.serviceName
        holder.tvServicePrice.text = "${service.priceType}: ₹${service.price}"

        if (isOwner) {
            holder.btnEdit.visibility   = View.VISIBLE
            holder.btnDelete.visibility = View.VISIBLE
            holder.btnEdit.setOnClickListener   { onEdit(service, position) }
            holder.btnDelete.setOnClickListener { onDelete(position) }
        }
    }

    override fun getItemCount() = services.size

    fun updateList(newList: MutableList<ServiceCard>) {
        services = newList
        notifyDataSetChanged()
    }
}