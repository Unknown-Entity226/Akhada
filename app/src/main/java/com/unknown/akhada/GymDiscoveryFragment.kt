package com.unknown.akhada

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import android.util.Log
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.GymDiscoveryFilters
import com.unknown.akhada.network.GymDiscoveryRequest
import com.unknown.akhada.network.GymDiscoveryResult
import com.unknown.akhada.network.RetrofitClient
import com.unknown.akhada.network.UserMembershipPurchaseRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Enhanced Gym Discovery Fragment with Search, Chips, and BottomSheet.
 */
class GymDiscoveryFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    private var mMap: GoogleMap? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var loadingOverlay: View
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>
    private lateinit var etGymSearch: EditText
    private lateinit var mapErrorState: View
    private lateinit var btnRetryMap: View
    private lateinit var sessionManager: SessionManager
    private var selectedGym: GymDiscoveryResult? = null
    
    // BottomSheet Views
    private lateinit var tvBsGymName: TextView
    private lateinit var tvBsGymAddress: TextView
    private lateinit var tvBsRating: TextView
    private lateinit var tvBsPrice: TextView
    private lateinit var chipBsLoad: Chip
    private lateinit var tvNotEnrolled: TextView

    private val fallbackLatLng = LatLng(28.6139, 77.2090)
    private var lastUserLatLng: LatLng? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted: Boolean ->
        if (isGranted) startMapProcess()
        else Toast.makeText(requireContext(), "Location access is required.", Toast.LENGTH_LONG).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_gym_discovery, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        loadingOverlay = view.findViewById(R.id.discoveryLoading)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        
        etGymSearch = view.findViewById(R.id.etGymSearch)
        mapErrorState = view.findViewById(R.id.mapErrorState)
        btnRetryMap = view.findViewById(R.id.btnRetryMap)
        tvBsGymName = view.findViewById(R.id.tvBsGymName)
        tvBsGymAddress = view.findViewById(R.id.tvBsGymAddress)
        tvBsRating = view.findViewById(R.id.tvBsRating)
        tvBsPrice = view.findViewById(R.id.tvBsPrice)
        chipBsLoad = view.findViewById(R.id.chipBsLoad)
        tvNotEnrolled = view.findViewById(R.id.tvNotEnrolled)

        val bottomSheet = view.findViewById<View>(R.id.bottomSheetGymDetails)
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        view.findViewById<View>(R.id.btnViewGym).setOnClickListener {
            enrollInGym()
        }

        setupSearchAndFilters(view)

        view.findViewById<View>(R.id.btnRefreshGyms).setOnClickListener {
            triggerSearch()
        }

        btnRetryMap.setOnClickListener {
            checkPermissionsAndStart()
        }

        checkPermissionsAndStart()
    }

    private fun setupSearchAndFilters(view: View) {
        etGymSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                triggerSearch()
                true
            } else false
        }

        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupFilters)
        chipGroup.setOnCheckedStateChangeListener { _, _ ->
            triggerSearch()
        }
    }

    private fun triggerSearch() {
        if (mMap == null) return
        
        if (lastUserLatLng != null) {
            fetchNearbyGyms(lastUserLatLng!!)
        } else {
            dispatchDiscoverySequence()
        }
    }

    private fun checkPermissionsAndStart() {
        if (!isMapsApiKeyConfigured()) {
            showMapErrorState()
            return
        }
        hideMapErrorState()

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            startMapProcess()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun isMapsApiKeyConfigured(): Boolean {
        return try {
            val info = requireContext().packageManager
                .getApplicationInfo(requireContext().packageName, PackageManager.GET_META_DATA)
            val key = info.metaData?.getString("com.google.android.geo.API_KEY")
            
            val isConfigured = !key.isNullOrBlank() && key != BuildConfig.MAPS_API_KEY_PLACEHOLDER
            if (!isConfigured) {
                Log.e("GymDiscovery", "Maps API Key is missing or set to placeholder")
            }
            isConfigured
        } catch (e: Exception) {
            Log.e("GymDiscovery", "Failed to load manifest meta-data", e)
            false
        }
    }

    private fun showMapErrorState() {
        mapErrorState.visibility = View.VISIBLE
        loadingOverlay.visibility = View.GONE
    }

    private fun hideMapErrorState() {
        mapErrorState.visibility = View.GONE
    }

    private fun startMapProcess() {
        val existing = childFragmentManager.findFragmentByTag(MAP_FRAGMENT_TAG) as? SupportMapFragment
        val mapFragment = existing ?: SupportMapFragment.newInstance().also {
            childFragmentManager.beginTransaction()
                .replace(R.id.mapContainer, it, MAP_FRAGMENT_TAG)
                .commitAllowingStateLoss()
        }
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        if (!isAdded) return
        mMap = googleMap
        mMap?.setOnMarkerClickListener(this)
        
        // Visual Detailing: Controls and UI settings
        mMap?.uiSettings?.isZoomControlsEnabled = true
        mMap?.uiSettings?.isCompassEnabled = true
        mMap?.uiSettings?.isMapToolbarEnabled = false

        try {
            mMap?.setMapStyle(MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style_dark))
        } catch (_: Exception) {}

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            mMap?.isMyLocationEnabled = true
        }

        dispatchDiscoverySequence()
    }

    private fun dispatchDiscoverySequence() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            // Check for saved location if GPS permission denied or lastLocation null
            trySavedLocation()
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val userPos = LatLng(location.latitude, location.longitude)
                lastUserLatLng = userPos
                fetchNearbyGyms(userPos)
            } else {
                trySavedLocation()
            }
        }.addOnFailureListener {
            trySavedLocation()
        }
    }

    private fun trySavedLocation() {
        val saved = sessionManager.getLocation()
        if (saved != null) {
            val parts = saved.split(",")
            if (parts.size == 2) {
                val lat = parts[0].toDoubleOrNull()
                val lng = parts[1].toDoubleOrNull()
                if (lat != null && lng != null) {
                    val userPos = LatLng(lat, lng)
                    lastUserLatLng = userPos
                    fetchNearbyGyms(userPos)
                    return
                }
            }
        }
        fetchNearbyGyms(fallbackLatLng)
    }

    private fun fetchNearbyGyms(coords: LatLng) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { 
                loadingOverlay.visibility = View.VISIBLE 
                bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            }

            try {
                // Section 2: Assemble updated GymDiscoveryFilters
                val filters = assembleFilters()
                val searchQuery = etGymSearch.text.toString().trim().ifEmpty { null }
                
                val request = GymDiscoveryRequest(
                    latitude = coords.latitude,
                    longitude = coords.longitude,
                    radius_km = 5.0,
                    query = searchQuery,
                    filters = filters
                )
                
                val response = RetrofitClient.discoveryApiService.searchNearbyGyms(request)

                withContext(Dispatchers.Main) {
                    loadingOverlay.visibility = View.GONE
                    if ((response.isSuccessful) && (response.body() != null)) {
                        renderMarkers(response.body()!!.results, coords)
                    } else {
                        Toast.makeText(requireContext(), "Search Failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    loadingOverlay.visibility = View.GONE
                    Toast.makeText(requireContext(), "Backend Unreachable", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun assembleFilters(): GymDiscoveryFilters {
        val priceTiers = mutableListOf<String>()
        if (view?.findViewById<Chip>(R.id.chipBudget)?.isChecked == true) priceTiers.add("budget")
        if (view?.findViewById<Chip>(R.id.chipStandard)?.isChecked == true) priceTiers.add("standard")
        if (view?.findViewById<Chip>(R.id.chipPremium)?.isChecked == true) priceTiers.add("premium")

        val loads = mutableListOf<String>()
        if (view?.findViewById<Chip>(R.id.chipLightLoad)?.isChecked == true) loads.add("light")
        if (view?.findViewById<Chip>(R.id.chipBalancedLoad)?.isChecked == true) loads.add("balanced")

        val openNow = view?.findViewById<Chip>(R.id.chipOpenNow)?.isChecked == true
        
        var gender: String? = null
        if (view?.findViewById<Chip>(R.id.chipMenOnly)?.isChecked == true) gender = "men"
        if (view?.findViewById<Chip>(R.id.chipWomenOnly)?.isChecked == true) gender = "women"

        return GymDiscoveryFilters(
            price_tiers = if (priceTiers.isEmpty()) null else priceTiers,
            trainer_loads = if (loads.isEmpty()) null else loads,
            open_now = if (openNow) true else null,
            gender = gender
        )
    }

    private fun renderMarkers(results: List<GymDiscoveryResult>, userPos: LatLng) {
        mMap?.clear()
        
        results.forEach { gym ->
            val pos = LatLng(gym.latitude, gym.longitude)
            val options = MarkerOptions().position(pos).title(gym.gymName)

            when (gym.source) {
                "merged", "postgresql" -> {
                    options.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE))
                }
                else -> {
                    options.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET))
                }
            }
            val marker = mMap?.addMarker(options)
            marker?.tag = gym
        }

        mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(userPos, 13f))
    }

    private fun enrollInGym() {
        val gym = selectedGym ?: return
        val userId = sessionManager.getUserId()
        if (userId == -1) {
            Toast.makeText(requireContext(), "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { loadingOverlay.visibility = View.VISIBLE }
            try {
                // Step 1: Fetch plans for this gym (or all plans and filter)
                val responsePlans = RetrofitClient.apiService.getMembershipPlans()
                withContext(Dispatchers.Main) {
                    if (responsePlans.isSuccessful) {
                        val allPlans = responsePlans.body() ?: emptyList()
                        // Since there's no gym_id filter on backend yet, we pick a relevant plan
                        // or just show a picker. For MVP, we'll pick the first one available.
                        if (allPlans.isNotEmpty()) {
                            performPurchase(allPlans[0].id, gym)
                        } else {
                            loadingOverlay.visibility = View.GONE
                            Toast.makeText(requireContext(), "No membership plans found", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        loadingOverlay.visibility = View.GONE
                        Toast.makeText(requireContext(), "Error fetching plans", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    loadingOverlay.visibility = View.GONE
                    Toast.makeText(requireContext(), "Connection failure", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun performPurchase(planId: Int, gym: GymDiscoveryResult) {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val request = UserMembershipPurchaseRequest(membershipPlanId = planId)
                val response = RetrofitClient.apiService.purchaseMembership(request)
                
                withContext(Dispatchers.Main) {
                    loadingOverlay.visibility = View.GONE
                    if (response.isSuccessful) {
                        sessionManager.setGymId(gym.gymId)
                        sessionManager.setJoinedGymName(gym.gymName)
                        Toast.makeText(requireContext(), "Purchased membership for ${gym.gymName}!", Toast.LENGTH_SHORT).show()
                        
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, HomeFragment())
                            .commit()
                    } else {
                        Toast.makeText(requireContext(), "Purchase failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    loadingOverlay.visibility = View.GONE
                    Toast.makeText(requireContext(), "Error connecting to server", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onMarkerClick(marker: Marker): Boolean {
        // Step 2: Crash-Proof Click Listener Logic
        val gym = marker.tag as? GymDiscoveryResult ?: return false
        selectedGym = gym
        
        try {
            // Safe UI Binding with Null Fallbacks
            tvBsGymName.text = gym.gymName
            tvBsGymAddress.text = gym.address ?: getString(R.string.label_gym_address_placeholder)
            tvBsRating.text = getString(R.string.rating_format, gym.googleRating?.toString() ?: "N/A")
            tvBsPrice.text = getString(R.string.price_monthly_format, gym.monthlyFee?.toString() ?: "N/A")
            chipBsLoad.text = getString(R.string.load_format, gym.trainerLoad ?: "Balanced")
            
            // Only partnered gyms (present in our PostgreSQL database) can be enrolled in.
            // Unpartnered gyms are Google Places results with no local gym_id.
            if (gym.gymId != null) {
                val btnEnroll = view?.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnViewGym)
                btnEnroll?.visibility = View.VISIBLE
                tvNotEnrolled.visibility = View.GONE
            } else {
                val btnEnroll = view?.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnViewGym)
                btnEnroll?.visibility = View.GONE
                tvNotEnrolled.visibility = View.VISIBLE
            }

            // Expand BottomSheet safely
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
            
            // Move camera slightly above the clicked marker for better visibility
            mMap?.animateCamera(CameraUpdateFactory.newLatLng(marker.position))
            
        } catch (e: Exception) {
            Log.e("GymMapCrash", "Error expanding gym details", e)
            Toast.makeText(requireContext(), gym.gymName, Toast.LENGTH_SHORT).show()
        }
        
        return true // Return true to indicate we consumed the marker click event
    }

    companion object {
        private const val MAP_FRAGMENT_TAG = "gym_discovery_map_fragment"
    }
}
