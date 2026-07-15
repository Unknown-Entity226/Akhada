package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.unknown.akhada.network.GymResponseItem
import com.unknown.akhada.network.GymSearchRequest
import com.unknown.akhada.network.RetrofitClient
import kotlinx.coroutines.launch

/**
 * Fragment responsible for gym discovery using Google Maps and FastAPI backend.
 */
class GymDiscoveryFragment : Fragment(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private lateinit var loadingOverlay: View
    private val currentFilters = mutableMapOf<String, String>()
    
    // Default location (e.g., Delhi)
    private val defaultLatLng = LatLng(28.6139, 77.2090)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_gym_discovery, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        loadingOverlay = view.findViewById(R.id.loading_overlay)
        
        // Initialize Map safely
        try {
            val mapFragment = childFragmentManager.findFragmentById(R.id.map_container) as? SupportMapFragment
                ?: SupportMapFragment.newInstance().also {
                    childFragmentManager.beginTransaction()
                        .replace(R.id.map_container, it)
                        .commitAllowingStateLoss()
                }
            mapFragment.getMapAsync(this)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), getString(R.string.error_map_init), Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
        
        setupFilterSpinners(view)
        
        view.findViewById<View>(R.id.btnRefreshGyms).setOnClickListener {
            loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 12f))
        
        // Initial load once map is ready
        loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
    }

    private fun setupFilterSpinners(view: View) {
        val trainerSpinner: Spinner = view.findViewById(R.id.spinnerTrainerLoad)
        val priceSpinner: Spinner = view.findViewById(R.id.spinnerPriceTier)

        val trainerOptions = arrayOf("All Loads", "Low", "Moderate", "Active")
        val priceOptions = arrayOf("All Prices", "Budget", "Mid-Tier", "Elite")

        val trainerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, trainerOptions)
        val priceAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priceOptions)

        trainerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        priceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        trainerSpinner.adapter = trainerAdapter
        priceSpinner.adapter = priceAdapter

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selected = parent?.getItemAtPosition(position).toString()
                val key = if (parent?.id == R.id.spinnerTrainerLoad) "trainer_load" else "price_tier"
                
                if (selected.contains("All")) {
                    currentFilters.remove(key)
                } else {
                    currentFilters[key] = selected.lowercase()
                }
                
                // Reactive refresh
                loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        trainerSpinner.onItemSelectedListener = listener
        priceSpinner.onItemSelectedListener = listener
    }

    /**
     * Triggers the network request to fetch gyms based on filters and location.
     */
    private fun loadFilteredGyms(lat: Double, lng: Double) {
        viewLifecycleOwner.lifecycleScope.launch {
            loadingOverlay.visibility = View.VISIBLE
            
            try {
                val request = GymSearchRequest(lat, lng, currentFilters)
                val response = RetrofitClient.apiService.searchGyms(request)

                if (response.isSuccessful && response.body() != null) {
                    val gyms = response.body()!!
                    handleGymResults(gyms)
                } else {
                    Toast.makeText(requireContext(), "Discovery Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Backend Unreachable: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                loadingOverlay.visibility = View.GONE
            }
        }
    }

    /**
     * Parses the response and updates map markers.
     */
    private fun handleGymResults(gyms: List<GymResponseItem>) {
        googleMap?.clear()
        
        gyms.forEach { gym ->
            val position = LatLng(gym.latitude, gym.longitude)
            googleMap?.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(gym.name)
                    .snippet("Rating: ${gym.rating} | Load: ${gym.trainerLoad}")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
            )
        }
        
        if (gyms.isEmpty()) {
            Toast.makeText(requireContext(), "No gyms found matching filters", Toast.LENGTH_SHORT).show()
        }
    }
}
