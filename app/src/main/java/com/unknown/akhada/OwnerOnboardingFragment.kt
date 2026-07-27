package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.GymCreate
import com.unknown.akhada.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OwnerOnboardingFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_owner_onboarding, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etGymName = view.findViewById<TextInputEditText>(R.id.etGymName)
        val etDescription = view.findViewById<TextInputEditText>(R.id.etDescription)
        val etAddress = view.findViewById<TextInputEditText>(R.id.etAddress)
        val etCity = view.findViewById<TextInputEditText>(R.id.etCity)
        val etContact = view.findViewById<TextInputEditText>(R.id.etContact)
        val etFee = view.findViewById<TextInputEditText>(R.id.etFee)
        val actvPricingTier = view.findViewById<AutoCompleteTextView>(R.id.actvPricingTier)
        val etOpeningTime = view.findViewById<TextInputEditText>(R.id.etOpeningTime)
        val etClosingTime = view.findViewById<TextInputEditText>(R.id.etClosingTime)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitOwner)
        val progress = view.findViewById<ProgressBar>(R.id.onboardingProgress)

        // Set up Pricing Tier Dropdown
        val tiers = arrayOf("budget", "mid-tier", "elite")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, tiers)
        actvPricingTier.setAdapter(adapter)

        btnSubmit.setOnClickListener {
            val gymName = etGymName.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val city = etCity.text.toString().trim()
            val contact = etContact.text.toString().trim()
            val feeStr = etFee.text.toString().trim()
            val pricingTier = actvPricingTier.text.toString().trim()
            val opening = etOpeningTime.text.toString().trim()
            val closing = etClosingTime.text.toString().trim()

            if (gymName.isEmpty() || description.isEmpty() || address.isEmpty() || city.isEmpty() ||
                contact.isEmpty() || feeStr.isEmpty() || pricingTier.isEmpty() || opening.isEmpty() || closing.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val fee = feeStr.toIntOrNull() ?: 0
            
            val gymCreateRequest = GymCreate(
                gymName = gymName,
                description = description,
                address = address,
                city = city,
                contactNumber = contact,
                monthlyFee = fee,
                openingTime = opening,
                closingTime = closing,
                latitude = 0.0, // Default for now
                longitude = 0.0, // Default for now
                pricingTier = pricingTier,
                currentTrainerLoad = "low"
            )

            performGymCreation(gymCreateRequest, btnSubmit, progress)
        }
    }

    private fun performGymCreation(request: GymCreate, btn: Button, progress: ProgressBar) {
        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                btn.isEnabled = false
                progress.visibility = View.VISIBLE
            }

            try {
                val response = RetrofitClient.apiService.createGym(request)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true

                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null) {
                            sessionManager.setGymId(body.gymId)
                            sessionManager.setOwnerGymName(request.gymName)
                            sessionManager.setOnboardingComplete(true)
                            
                            Toast.makeText(requireContext(), "Gym Established Successfully!", Toast.LENGTH_SHORT).show()
                            (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_OWNER)
                        }
                    } else {
                        Toast.makeText(requireContext(), "Failed to create gym: ${response.code()}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true
                    Toast.makeText(requireContext(), "Network error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
