package com.unknown.akhada

import android.os.Bundle
import android.util.Log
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
import org.json.JSONObject
import java.io.IOException

private const val TAG = "OwnerOnboarding_Debug"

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
        // actvPricingTier is kept in UI but ignored in network payload as backend handles tiers now.
        val actvPricingTier = view.findViewById<AutoCompleteTextView>(R.id.actvPricingTier)
        val etOpeningTime = view.findViewById<TextInputEditText>(R.id.etOpeningTime)
        val etClosingTime = view.findViewById<TextInputEditText>(R.id.etClosingTime)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitOwner)
        val progress = view.findViewById<ProgressBar>(R.id.onboardingProgress)

        // Set up Pricing Tier Dropdown (Optional visual UI only)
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
            val opening = etOpeningTime.text.toString().trim()
            val closing = etClosingTime.text.toString().trim()

            // Database strictly requires gymName, others are optional.
            if (gymName.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_gym_name_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val fee = feeStr.toIntOrNull()

            // Map empty strings to null for PostgreSQL compatibility
            val gymCreateRequest = GymCreate(
                gymName = gymName,
                description = description.ifEmpty { null },
                address = address.ifEmpty { null },
                city = city.ifEmpty { null },
                contactNumber = contact.ifEmpty { null },
                monthlyFee = fee,
                openingTime = opening.ifEmpty { null },
                closingTime = closing.ifEmpty { null },
                latitude = null,
                longitude = null
            )

            Log.d(TAG, "Dispatching GymCreate Payload: $gymCreateRequest")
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
                Log.d(TAG, "Server responded with HTTP Code: ${response.code()}")

                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true

                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()!!
                        Log.d(TAG, "Gym Created Successfully! ID: ${body.gymId}")

                        sessionManager.setGymId(body.gymId)
                        sessionManager.setOwnerGymName(request.gymName)
                        sessionManager.setOnboardingComplete(true)

                        Toast.makeText(requireContext(), getString(R.string.msg_gym_established), Toast.LENGTH_SHORT).show()
                        (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_OWNER)

                    } else {
                        // Advanced Error Extraction
                        val errorBodyString = response.errorBody()?.string() ?: ""
                        Log.e(TAG, "HTTP FAILED [${response.code()}]. Body: $errorBodyString")

                        var serverDetail = ""
                        try {
                            if (errorBodyString.startsWith("{")) {
                                serverDetail = JSONObject(errorBodyString).optString("detail", "")
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "Could not parse error JSON", e)
                        }

                        val errorMsg = when (response.code()) {
                            422 -> getString(R.string.error_validation_format, errorBodyString) // Prints exact missing fields
                            401, 403 -> getString(R.string.error_session_expired)
                            else -> getString(R.string.error_server_detail_format, response.code(), serverDetail)
                        }
                        Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: IOException) {
                Log.e(TAG, "Network/IOException!", e)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true
                    Toast.makeText(requireContext(), getString(R.string.error_backend_unreachable), Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Critical Exception during Gym Creation", e)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true
                    Toast.makeText(requireContext(), getString(R.string.error_app_format, e.localizedMessage), Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}