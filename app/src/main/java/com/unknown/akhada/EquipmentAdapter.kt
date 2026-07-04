package com.unknown.akhada

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.models.Equipment

class EquipmentAdapter(private val equipments: List<Equipment>) :
    RecyclerView.Adapter<EquipmentAdapter.EquipmentViewHolder>() {

    class EquipmentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivEquipment: ImageView = view.findViewById(R.id.ivEquipment)
        val tvEquipmentName: TextView = view.findViewById(R.id.tvEquipmentName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EquipmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_equipment, parent, false)
        return EquipmentViewHolder(view)
    }

    override fun onBindViewHolder(holder: EquipmentViewHolder, position: Int) {
        val equipment = equipments[position]
        holder.tvEquipmentName.text = equipment.name
        holder.ivEquipment.setImageResource(equipment.imageResId)
    }

    override fun getItemCount() = equipments.size
}
