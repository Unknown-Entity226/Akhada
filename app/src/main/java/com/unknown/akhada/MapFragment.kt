package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.unknown.akhada.models.GymFilters

class MapFragment : Fragment() {

    private var currentFilters = GymFilters()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.activity_gym_discovery, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupFilterLogic(view)
        
        view.findViewById<View>(R.id.btnRefreshGyms).setOnClickListener {
            fetchGymsFromBackend(12.9716, 77.5946, currentFilters.toMap())
        }
    }

    private fun setupFilterLogic(rootView: View) {
        val filterAnchor = rootView.findViewById<View>(R.id.btnFilterDropdown)
        
        filterAnchor.setOnClickListener { view ->
            val popup = PopupMenu(requireContext(), view)
            
            // Cluster 1: Trainer Load
            val loadMenu = popup.menu.addSubMenu("Trainer Load")
            loadMenu.add("Low (1-on-1 Focus)").setOnMenuItemClickListener { 
                currentFilters.trainerLoad = "low"; updateFilterLabel(rootView); true 
            }
            loadMenu.add("Moderate Capacity").setOnMenuItemClickListener { 
                currentFilters.trainerLoad = "moderate"; updateFilterLabel(rootView); true 
            }
            loadMenu.add("Active").setOnMenuItemClickListener { 
                currentFilters.trainerLoad = "active"; updateFilterLabel(rootView); true 
            }

            // Cluster 2: Financial Tier
            val priceMenu = popup.menu.addSubMenu("Price Tier")
            priceMenu.add("Budget (< ₹1500/mo)").setOnMenuItemClickListener { 
                currentFilters.maxPrice = 1500; updateFilterLabel(rootView); true 
            }
            priceMenu.add("Mid-Tier (₹1500 - ₹3500)").setOnMenuItemClickListener { 
                currentFilters.maxPrice = 3500; updateFilterLabel(rootView); true 
            }
            priceMenu.add("Elite (> ₹3500)").setOnMenuItemClickListener { 
                currentFilters.maxPrice = 10000; updateFilterLabel(rootView); true 
            }

            // Cluster 3: Facility Type
            val facilityMenu = popup.menu.addSubMenu("Facility Type")
            facilityMenu.add("Unisex").setOnMenuItemClickListener { 
                currentFilters.facilityType = "unisex"; updateFilterLabel(rootView); true 
            }
            facilityMenu.add("Exclusive Ladies Hours").setOnMenuItemClickListener { 
                currentFilters.facilityType = "ladies_only"; updateFilterLabel(rootView); true 
            }

            // Cluster 4: Equipment Toggles
            val equipMenu = popup.menu.addSubMenu("Equipment Required")
            val items = mapOf(
                "Squat Racks" to "squat_rack",
                "Cable Cross" to "cable_cross",
                "Dumbbells 40kg+" to "heavy_dumbbells",
                "Olympic Barbell" to "olympic_bar"
            )
            
            items.forEach { (label, value) ->
                equipMenu.add(label).setCheckable(true).apply {
                    isChecked = currentFilters.equipment.contains(value)
                }.setOnMenuItemClickListener { item ->
                    item.isChecked = !item.isChecked
                    if (item.isChecked) currentFilters.equipment.add(value) 
                    else currentFilters.equipment.remove(value)
                    updateFilterLabel(rootView)
                    true
                }
            }
            
            popup.show()
        }
    }

    private fun updateFilterLabel(@Suppress("UNUSED_PARAMETER") view: View) {
        // Optional: Update the UI to show filters are active
    }

    private fun fetchGymsFromBackend(lat: Double, lng: Double, filters: Map<String, String>) {
        val queryString = filters.entries.joinToString("&") { "${it.key}=${it.value}" }
        Toast.makeText(requireContext(), "Fetching: /gyms?lat=$lat&lng=$lng&$queryString", Toast.LENGTH_SHORT).show()
    }
}
