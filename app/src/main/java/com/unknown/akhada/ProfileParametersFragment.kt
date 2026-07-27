package com.unknown.akhada

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.textfield.TextInputEditText
import com.unknown.akhada.data.SessionManager

class ProfileParametersFragment : Fragment() {

    private lateinit var etLocation: TextInputEditText
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var sessionManager: SessionManager

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            fetchRealLocation()
        } else {
            Toast.makeText(requireContext(), getString(R.string.error_location_denied), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_profile_parameters, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        
        etLocation = view.findViewById(R.id.etLocation)
        val btnFetch = view.findViewById<Button>(R.id.btnFetchLocation)
        val btnNext = view.findViewById<Button>(R.id.btnNext)
        
        btnFetch.setOnClickListener {
            try {
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) 
                    == PackageManager.PERMISSION_GRANTED) {
                    fetchRealLocation()
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        btnNext.setOnClickListener {
            try {
                sessionManager.setLocation(etLocation.text.toString())
                (activity as? LoginActivity)?.replaceFragment(RoleSelectionFragment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun fetchRealLocation() {
        try {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) return

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    val locStr = "${location.latitude}, ${location.longitude}"
                    etLocation.setText(locStr)
                    Toast.makeText(requireContext(), getString(R.string.status_location_synced), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.error_fetch_location), Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), getString(R.string.error_location_failure), Toast.LENGTH_SHORT).show()
        }
    }
}
