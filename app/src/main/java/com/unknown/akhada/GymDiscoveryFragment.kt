package com.unknown.akhada

import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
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
import com.google.gson.Gson
import com.unknown.akhada.network.GymDiscoveryFilters
import com.unknown.akhada.network.GymDiscoveryRequest
import com.unknown.akhada.network.GymDiscoveryResult
import com.unknown.akhada.network.RateLimitResponse
import com.unknown.akhada.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * Fragment responsible for gym discovery using Google Maps and FastAPI backend.
 * Implements strict type-safe network contracts, custom HTTP 429 cooldown loops,
 * and source-based dynamic marker rendering.
 */
class GymDiscoveryFragment : Fragment(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null
    private lateinit var loadingOverlay: View
    private lateinit var tvLoadingStatus: TextView
    private lateinit var mapContainer: View
    private lateinit var mapErrorState: View
    private lateinit var btnRefresh: View
    private lateinit var etGymSearch: EditText
    private lateinit var trainerSpinner: Spinner
    private lateinit var priceSpinner: Spinner
    private lateinit var equipmentSpinner: Spinner
    
    private val currentFilters = mutableMapOf<String, String>()
    private var mapTimeoutJob: Job? = null
    private var isCooldownActive = false
    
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
        tvLoadingStatus = view.findViewById(R.id.tvLoadingStatus)
        mapContainer = view.findViewById(R.id.map_container)
        mapErrorState = view.findViewById(R.id.map_error_state)
        btnRefresh = view.findViewById(R.id.btnRefreshGyms)
        etGymSearch = view.findViewById(R.id.etGymSearch)
        trainerSpinner = view.findViewById(R.id.spinnerTrainerLoad)
        priceSpinner = view.findViewById(R.id.spinnerPriceTier)
        equipmentSpinner = view.findViewById(R.id.spinnerEquipment)
        
        setupFilterSpinners()
        
        btnRefresh.setOnClickListener {
            loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
        }
        
        view.findViewById<View>(R.id.btnRetryMap).setOnClickListener {
            initializeMap()
        }
        
        initializeMap()
    }

    private fun initializeMap() {
        mapErrorState.visibility = View.GONE
        mapContainer.visibility = View.VISIBLE
        setControlsEnabled(true)
        
        val apiKey = try {
            val appInfo = requireContext().packageManager
                .getApplicationInfo(requireContext().packageName, PackageManager.GET_META_DATA)
            appInfo.metaData?.getString("com.google.android.geo.API_KEY")
        } catch (@Suppress("unused") e: Exception) {
            null
        }

        if (apiKey.isNullOrEmpty() || apiKey == "your_google_maps_api_key_here") {
            showMapError()
            return
        }

        try {
            val mapFragment = childFragmentManager.findFragmentById(R.id.map_container) as? SupportMapFragment
                ?: SupportMapFragment.newInstance().also {
                    childFragmentManager.beginTransaction()
                        .replace(R.id.map_container, it)
                        .commitAllowingStateLoss()
                }
            
            mapTimeoutJob?.cancel()
            mapTimeoutJob = viewLifecycleOwner.lifecycleScope.launch {
                delay(10.seconds)
                if (googleMap == null) showMapError()
            }
            
            mapFragment.getMapAsync(this)
        } catch (@Suppress("unused") e: Exception) {
            showMapError()
        }
    }

    private fun showMapError() {
        mapContainer.visibility = View.GONE
        mapErrorState.visibility = View.VISIBLE
        setControlsEnabled(false)
        loadingOverlay.visibility = View.GONE
    }

    private fun setControlsEnabled(enabled: Boolean) {
        btnRefresh.isEnabled = enabled
        trainerSpinner.isEnabled = enabled
        priceSpinner.isEnabled = enabled
        equipmentSpinner.isEnabled = enabled
        etGymSearch.isEnabled = enabled
    }

    override fun onMapReady(map: GoogleMap) {
        mapTimeoutJob?.cancel()
        googleMap = map
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLatLng, 12f))
        loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
    }

    private fun setupFilterSpinners() {
        val trainerOptions = arrayOf("All Loads", "Low", "Moderate", "Active")
        val priceOptions = arrayOf("All Prices", "Budget", "Mid-Tier", "Elite")
        val equipmentOptions = arrayOf("All Equip", "Strength", "Cardio", "Functional")

        val trainerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, trainerOptions)
        val priceAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priceOptions)
        val equipmentAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, equipmentOptions)

        trainerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        priceAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        equipmentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        trainerSpinner.adapter = trainerAdapter
        priceSpinner.adapter = priceAdapter
        equipmentSpinner.adapter = equipmentAdapter

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, position: Int, id: Long) {
                val selected = parent?.getItemAtPosition(position).toString()
                val key = when (parent?.id) {
                    R.id.spinnerTrainerLoad -> "trainer_load"
                    R.id.spinnerPriceTier -> "price_tier"
                    R.id.spinnerEquipment -> "equipment"
                    else -> ""
                }
                
                if (selected.contains("All")) currentFilters.remove(key) 
                else currentFilters[key] = selected.lowercase()
                
                loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        trainerSpinner.onItemSelectedListener = listener
        priceSpinner.onItemSelectedListener = listener
        equipmentSpinner.onItemSelectedListener = listener
    }

    /**
     * Triggers the network request to fetch gyms.
     * Implements the Step 3 custom HTTP 429 Rate Limit Cooldown loop.
     */
    private fun loadFilteredGyms(lat: Double, lng: Double) {
        if (googleMap == null || isCooldownActive) return

        viewLifecycleOwner.lifecycleScope.launch {
            loadingOverlay.visibility = View.VISIBLE
            tvLoadingStatus.text = "Optimizing Discovery Route..."
            
            try {
                val filters = GymDiscoveryFilters(
                    price_tiers = currentFilters["price_tier"]?.let { listOf(it) },
                    trainer_loads = currentFilters["trainer_load"]?.let { listOf(it) },
                    equipment = currentFilters["equipment"]?.let { listOf(it) }
                )
                val request = GymDiscoveryRequest(lat, lng, filters = filters)
                
                val response = RetrofitClient.apiService.discoverGyms(request)

                if (response.isSuccessful && response.body() != null) {
                    handleGymResults(response.body()!!.results)
                } else if (response.code() == 429) {
                    // Step 3: Parse 429 and Enter Cooldown Loop
                    handleRateLimit(response.errorBody()?.string())
                } else {
                    Toast.makeText(requireContext(), "Discovery Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Backend Unreachable: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                if (!isCooldownActive) {
                    loadingOverlay.visibility = View.GONE
                }
            }
        }
    }

    private suspend fun handleRateLimit(errorJson: String?) {
        isCooldownActive = true
        setControlsEnabled(false)
        
        val cooldownSeconds = try {
            val limit = Gson().fromJson(errorJson, RateLimitResponse::class.java)
            limit.cooldown_seconds
        } catch (@Suppress("unused") e: Exception) {
            3 // Default as per requirements
        }

        // Overlay Cooldown Screen State
        for (i in cooldownSeconds downTo 1) {
            tvLoadingStatus.text = "Rate Limited: Cooling down ($i s)"
            delay(1.seconds)
        }
        
        isCooldownActive = false
        setControlsEnabled(true)
        loadingOverlay.visibility = View.GONE
        
        // Step 3: Automatic Re-fire
        loadFilteredGyms(defaultLatLng.latitude, defaultLatLng.longitude)
    }

    /**
     * Step 4: Dynamic Marker Rendering and Custom Badges.
     */
    private fun handleGymResults(gyms: List<GymDiscoveryResult>) {
        googleMap?.clear()
        
        gyms.forEach { gym ->
            val position = LatLng(gym.latitude, gym.longitude)
            val markerOptions = MarkerOptions().position(position).title(gym.gym_name)

            when (gym.source) {
                "merged", "postgresql" -> {
                    // Verified Database Gyms: Athletic Blue Marker
                    markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
                    markerOptions.snippet("Price: ₹${gym.monthly_fee ?: "N/A"}/mo | Load: ${gym.trainer_load ?: "N/A"}")
                }
                "google_places" -> {
                    // Public Listings: Subtle Gray Marker
                    markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN)) // Gray default not natively vivid, Cyan as proxy or custom color
                    markerOptions.snippet("Google Rating: ★ ${gym.google_rating ?: "N/A"}")
                }
            }
            
            googleMap?.addMarker(markerOptions)
        }
        
        if (gyms.isEmpty()) {
            Toast.makeText(requireContext(), "No gyms found matching filters", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        mapTimeoutJob?.cancel()
        super.onDestroyView()
    }
}
