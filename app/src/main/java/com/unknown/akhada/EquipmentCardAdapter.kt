package com.unknown.akhada

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.models.EquipmentItem

class EquipmentCardAdapter(private val items: List<EquipmentItem>) :
    RecyclerView.Adapter<EquipmentCardAdapter.CardViewHolder>() {

    class CardViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivThumbnail: ImageView = view.findViewById(R.id.ivThumbnail)
        val tvBadge: TextView = view.findViewById(R.id.tvAvailableBadge)
        val tvName: TextView = view.findViewById(R.id.tvEquipmentName)
        val tvTag: TextView = view.findViewById(R.id.tvEquipmentTag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_equipment_card, parent, false)
        return CardViewHolder(view)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvTag.text = item.category
        holder.ivThumbnail.setImageResource(item.thumbnailResId)
        
        // Dynamic evaluation against user's active gym inventory
        holder.tvBadge.visibility = if (item.isAvailableLocally) View.VISIBLE else View.GONE
    }

    override fun getItemCount() = items.size
}
