package com.unknown.akhada

import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.unknown.akhada.models.GymFilters

class GymDiscoveryActivity : AppCompatActivity() {

    // Local state object to hold selected filters
    private var currentFilters = GymFilters()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gym_discovery)

        setupFilterLogic()
        
        findViewById<View>(R.id.btnRefreshGyms).setOnClickListener {
            // Trigger fetch with current state
            fetchGymsFromBackend(12.9716, 77.5946, currentFilters.toMap())
        }
    }

    private fun setupFilterLogic() {
        val filterAnchor = findViewById<View>(R.id.btnFilterDropdown)
        
        filterAnchor.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            
            // Cluster 1: Trainer Load
            val loadMenu = popup.menu.addSubMenu("Trainer Load")
            loadMenu.add("Low (1-on-1 Focus)").setOnMenuItemClickListener { 
                currentFilters.trainerLoad = "low"; true 
            }
            loadMenu.add("Moderate Capacity").setOnMenuItemClickListener { 
                currentFilters.trainerLoad = "moderate"; true 
            }
            loadMenu.add("Active").setOnMenuItemClickListener { 
                currentFilters.trainerLoad = "active"; true 
            }

            // Cluster 2: Financial Tier
            val priceMenu = popup.menu.addSubMenu("Price Tier")
            priceMenu.add("Budget (< ₹1500/mo)").setOnMenuItemClickListener { 
                currentFilters.maxPrice = 1500; true 
            }
            priceMenu.add("Mid-Tier (₹1500 - ₹3500)").setOnMenuItemClickListener { 
                currentFilters.maxPrice = 3500; true 
            }
            priceMenu.add("Elite (> ₹3500)").setOnMenuItemClickListener { 
                currentFilters.maxPrice = 10000; true 
            }

            // Cluster 3: Facility Type
            val facilityMenu = popup.menu.addSubMenu("Facility Type")
            facilityMenu.add("Unisex").setOnMenuItemClickListener { 
                currentFilters.facilityType = "unisex"; true 
            }
            facilityMenu.add("Exclusive Ladies Hours").setOnMenuItemClickListener { 
                currentFilters.facilityType = "ladies_only"; true 
            }

            // Cluster 4: Equipment (Toggles simulation)
            val equipMenu = popup.menu.addSubMenu("Equipment Required")
            equipMenu.add("Squat Racks").setCheckable(true).setOnMenuItemClickListener { item ->
                item.isChecked = !item.isChecked
                if (item.isChecked) currentFilters.equipment.add("squat_rack") 
                else currentFilters.equipment.remove("squat_rack")
                true
            }
            
            popup.show()
        }
    }

    /**
     * Placeholder for the Python FastAPI network call
     */
    private fun fetchGymsFromBackend(lat: Double, lng: Double, filters: Map<String, String>) {
        // Constructing final query log for validation
        val queryString = filters.entries.joinToString("&") { "${it.key}=${it.value}" }
        Toast.makeText(this, "Query: /gyms?lat=$lat&lng=$lng&$queryString", Toast.LENGTH_LONG).show()
        
        // Network logic with Retrofit/Ktor would go here
    }
}
