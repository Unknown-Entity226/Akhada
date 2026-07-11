package com.unknown.akhada

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.models.EquipmentItem

data class EquipmentCategory(val name: String, val items: List<EquipmentItem>)

class EquipmentCategoryAdapter(private val categories: List<EquipmentCategory>) :
    RecyclerView.Adapter<EquipmentCategoryAdapter.CategoryViewHolder>() {

    class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategoryName: TextView = view.findViewById(R.id.tvCategoryName)
        val rvItems: RecyclerView = view.findViewById(R.id.rvCategoryItems)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_equipment_category_row, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.tvCategoryName.text = category.name
        
        // Setup horizontal nested RecyclerView
        holder.rvItems.layoutManager = LinearLayoutManager(
            holder.itemView.context, 
            LinearLayoutManager.HORIZONTAL, 
            false,
        )
        holder.rvItems.adapter = EquipmentCardAdapter(category.items)
        
        // Performance optimization for nested scrolls
        holder.rvItems.setHasFixedSize(true)
        holder.rvItems.isNestedScrollingEnabled = false
    }

    override fun getItemCount() = categories.size
}
