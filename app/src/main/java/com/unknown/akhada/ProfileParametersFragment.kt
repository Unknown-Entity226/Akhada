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
import com.google.android.material.textfield.TextInputEditText

class ProfileParametersFragment : Fragment() {

    private lateinit var etLocation: TextInputEditText

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            fetchMockLocation()
        } else {
            Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile_parameters, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        etLocation = view.findViewById(R.id.etLocation)
        val btnFetch = view.findViewById<Button>(R.id.btnFetchLocation)
        val btnNext = view.findViewById<Button>(R.id.btnNext)
        
        btnFetch.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) 
                == PackageManager.PERMISSION_GRANTED) {
                fetchMockLocation()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
        
        btnNext.setOnClickListener {
            (activity as? LoginActivity)?.replaceFragment(RoleSelectionFragment())
        }
    }

    private fun fetchMockLocation() {
        // Mocking FusedLocationProvider callback
        etLocation.setText(getString(R.string.hint_location) + ": 28.6139° N, 77.2090° E (Delhi)")
        Toast.makeText(requireContext(), getString(R.string.status_location_synced), Toast.LENGTH_SHORT).show()
    }
}
