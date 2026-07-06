package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.models.EquipmentItem

class ExploreEquipmentFragment : Fragment() {

    // Mock enrollment flag for demonstration
    private val isUserEnrolledInPartnerGym = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.fragment_explore_equipment, container, false)

        val sectionLocal = view.findViewById<View>(R.id.sectionLocalGym)
        val rvLocal = view.findViewById<RecyclerView>(R.id.rvLocalEquipments)
        val rvGeneral = view.findViewById<RecyclerView>(R.id.rvGeneralDirectory)

        // Rule: Section 1 visible only if flag indicates user is enrolled
        if (isUserEnrolledInPartnerGym) {
            sectionLocal.visibility = View.VISIBLE
            setupLocalSection(rvLocal)
        } else {
            sectionLocal.visibility = View.GONE
        }

        setupGeneralDirectory(rvGeneral)

        return view
    }

    private fun setupLocalSection(recyclerView: RecyclerView) {
        val localItems = listOf(
            EquipmentItem(1, "Power Rack", "Strength", android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(2, "Olympic Bar", "Strength", android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(3, "Kettlebells", "Functional", android.R.drawable.ic_menu_gallery, isAvailableLocally = true)
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = EquipmentCardAdapter(localItems)
    }

    private fun setupGeneralDirectory(recyclerView: RecyclerView) {
        val chestItems = listOf(
            EquipmentItem(4, "Bench Press", "Chest", android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(5, "Incline Bench", "Chest", android.R.drawable.ic_menu_gallery, isAvailableLocally = false),
            EquipmentItem(6, "Pec Deck", "Chest", android.R.drawable.ic_menu_gallery, isAvailableLocally = true)
        )

        val backItems = listOf(
            EquipmentItem(7, "Lat Pulldown", "Back", android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(8, "Seated Row", "Back", android.R.drawable.ic_menu_gallery, isAvailableLocally = false),
            EquipmentItem(9, "T-Bar Row", "Back", android.R.drawable.ic_menu_gallery, isAvailableLocally = true)
        )

        val categories = listOf(
            EquipmentCategory("Chest", chestItems),
            EquipmentCategory("Back", backItems)
        )

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = EquipmentCategoryAdapter(categories)
        recyclerView.isNestedScrollingEnabled = false
    }
}
