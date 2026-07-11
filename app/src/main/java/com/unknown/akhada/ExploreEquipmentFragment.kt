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
            EquipmentItem(1, getString(R.string.equipment_power_rack), getString(R.string.category_strength), android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(2, getString(R.string.equipment_olympic_bar), getString(R.string.category_strength), android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(3, getString(R.string.equipment_kettlebells), getString(R.string.category_functional), android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
        )
        
        recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
        recyclerView.adapter = EquipmentCardAdapter(localItems)
    }

    private fun setupGeneralDirectory(recyclerView: RecyclerView) {
        val chestItems = listOf(
            EquipmentItem(4, getString(R.string.equipment_bench_press), getString(R.string.category_chest), android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(5, getString(R.string.equipment_incline_bench), getString(R.string.category_chest), android.R.drawable.ic_menu_gallery, isAvailableLocally = false),
            EquipmentItem(6, getString(R.string.equipment_pec_deck), getString(R.string.category_chest), android.R.drawable.ic_menu_gallery, isAvailableLocally = true)
        )

        val backItems = listOf(
            EquipmentItem(7, getString(R.string.equipment_lat_pulldown), getString(R.string.category_back), android.R.drawable.ic_menu_gallery, isAvailableLocally = true),
            EquipmentItem(8, getString(R.string.equipment_seated_row), getString(R.string.category_back), android.R.drawable.ic_menu_gallery, isAvailableLocally = false),
            EquipmentItem(9, getString(R.string.equipment_t_bar_row), getString(R.string.category_back), android.R.drawable.ic_menu_gallery, isAvailableLocally = true)
        )

        val categories = listOf(
            EquipmentCategory(getString(R.string.category_chest), chestItems),
            EquipmentCategory(getString(R.string.category_back), backItems)
        )

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = EquipmentCategoryAdapter(categories)
        recyclerView.isNestedScrollingEnabled = false
    }
}
