package com.unknown.akhada

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.GymCreate
import com.unknown.akhada.network.RetrofitClient
import com.unknown.akhada.network.UserLoginRequest
import com.unknown.akhada.network.UserRegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class RoleSelectionFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private var personalDetails: Bundle? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sessionManager = SessionManager(requireContext())
        personalDetails = arguments
        return inflater.inflate(R.layout.fragment_role_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val llGymForm = view.findViewById<LinearLayout>(R.id.llGymDetailsForm)
        val progress = view.findViewById<ProgressBar>(R.id.roleProgress)
        val btnComplete = view.findViewById<Button>(R.id.btnCompleteRegistration)

        val etGymName = view.findViewById<TextInputEditText>(R.id.etGymName)
        val etDescription = view.findViewById<TextInputEditText>(R.id.etGymDescription)
        val etAddress = view.findViewById<TextInputEditText>(R.id.etGymAddress)
        val etCity = view.findViewById<TextInputEditText>(R.id.etGymCity)
        val etContact = view.findViewById<TextInputEditText>(R.id.etGymContact)
        val etFee = view.findViewById<TextInputEditText>(R.id.etGymFee)
        
        // Time Dropdowns
        val actvOpeningHour = view.findViewById<MaterialAutoCompleteTextView>(R.id.actvOpeningHour)
        val actvOpeningPeriod = view.findViewById<MaterialAutoCompleteTextView>(R.id.actvOpeningPeriod)
        val actvClosingHour = view.findViewById<MaterialAutoCompleteTextView>(R.id.actvClosingHour)
        val actvClosingPeriod = view.findViewById<MaterialAutoCompleteTextView>(R.id.actvClosingPeriod)

        setupTimeDropdowns(actvOpeningHour, actvOpeningPeriod, actvClosingHour, actvClosingPeriod)

        view.findViewById<View>(R.id.cardMember).setOnClickListener {
            performMemberRegistration(progress)
        }
        
        view.findViewById<View>(R.id.cardOwner).setOnClickListener {
            llGymForm.visibility = View.VISIBLE
        }

        btnComplete.setOnClickListener {
            val gymName = etGymName.text.toString().trim()
            if (gymName.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_gym_name_required), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val openingHour = actvOpeningHour.text.toString()
            val openingPeriod = actvOpeningPeriod.text.toString()
            val closingHour = actvClosingHour.text.toString()
            val closingPeriod = actvClosingPeriod.text.toString()

            if (openingHour.isEmpty() || openingPeriod.isEmpty() || closingHour.isEmpty() || closingPeriod.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_select_timings), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val gymRequest = GymCreate(
                gymName = gymName,
                description = etDescription.text.toString().trim().ifEmpty { null },
                address = etAddress.text.toString().trim().ifEmpty { null },
                city = etCity.text.toString().trim().ifEmpty { null },
                contactNumber = etContact.text.toString().trim().ifEmpty { null },
                monthlyFee = etFee.text.toString().trim().toIntOrNull(),
                openingTime = formatToPostgresTime(openingHour, openingPeriod),
                closingTime = formatToPostgresTime(closingHour, closingPeriod),
                latitude = null,
                longitude = null
            )
            
            performOwnerChainedRegistration(gymRequest, progress)
        }
    }

    private fun setupTimeDropdowns(oh: MaterialAutoCompleteTextView, op: MaterialAutoCompleteTextView, ch: MaterialAutoCompleteTextView, cp: MaterialAutoCompleteTextView) {
        val hours = (1..12).map { it.toString() }.toTypedArray()
        val periods = arrayOf("AM", "PM")

        val hourAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, hours)
        val periodAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, periods)

        oh.setAdapter(hourAdapter)
        ch.setAdapter(hourAdapter)
        op.setAdapter(periodAdapter)
        cp.setAdapter(periodAdapter)
    }

    private fun formatToPostgresTime(hour: String, amPm: String): String {
        var h = hour.toInt()
        if (amPm == "PM" && h < 12) h += 12
        if (amPm == "AM" && h == 12) h = 0
        return String.format("%02d:00:00", h)
    }

    private fun performMemberRegistration(progress: ProgressBar) {
        val details = personalDetails ?: return
        val payload = UserRegisterRequest(
            fullName = details.getString("name", ""),
            email = details.getString("email", ""),
            phoneNumber = details.getString("phone", ""),
            password = details.getString("password", ""),
            age = details.getInt("age", 0),
            gender = details.getString("gender", ""),
            role = SessionManager.ROLE_MEMBER
        )

        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { progress.visibility = View.VISIBLE }
            try {
                val response = RetrofitClient.apiService.registerUser(payload)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), getString(R.string.msg_registration_success_login), Toast.LENGTH_LONG).show()
                        (activity as? LoginActivity)?.replaceFragment(AuthEntryFragment())
                    } else {
                        handleError(response.errorBody()?.string(), response.code())
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    Toast.makeText(requireContext(), getString(R.string.error_network_format, e.message), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun performOwnerChainedRegistration(gymRequest: GymCreate, progress: ProgressBar) {
        val details = personalDetails ?: return
        val email = details.getString("email", "")
        val password = details.getString("password", "")
        
        val userPayload = UserRegisterRequest(
            fullName = details.getString("name", ""),
            email = email,
            phoneNumber = details.getString("phone", ""),
            password = password,
            age = details.getInt("age", 0),
            gender = details.getString("gender", ""),
            role = SessionManager.ROLE_OWNER
        )

        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { progress.visibility = View.VISIBLE }
            try {
                // Step 1: Register
                val regResponse = RetrofitClient.apiService.registerUser(userPayload)
                if (!regResponse.isSuccessful) {
                    withContext(Dispatchers.Main) {
                        progress.visibility = View.GONE
                        handleError(regResponse.errorBody()?.string(), regResponse.code())
                    }
                    return@launch
                }

                // Step 2: Login
                val loginResponse = RetrofitClient.apiService.loginUser(UserLoginRequest(fullName = userPayload.fullName, email = email, password = password))
                if (!loginResponse.isSuccessful || loginResponse.body() == null) {
                    withContext(Dispatchers.Main) {
                        progress.visibility = View.GONE
                        Toast.makeText(requireContext(), getString(R.string.error_login_after_registration), Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }
                
                val token = loginResponse.body()!!.accessToken
                sessionManager.saveUserData(email, token, SessionManager.ROLE_OWNER)
                sessionManager.setUsername(userPayload.fullName)

                // Step 3: Create Gym
                val gymResponse = RetrofitClient.apiService.createGym(gymRequest)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    if (gymResponse.isSuccessful && gymResponse.body() != null) {
                        val gymId = gymResponse.body()!!.gymId
                        sessionManager.setGymId(gymId)
                        sessionManager.setOwnerGymName(gymRequest.gymName)
                        sessionManager.setOnboardingComplete(true)
                        
                        Toast.makeText(requireContext(), getString(R.string.msg_gym_established), Toast.LENGTH_SHORT).show()
                        val intent = Intent(requireContext(), MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    } else {
                        handleError(gymResponse.errorBody()?.string(), gymResponse.code())
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    Toast.makeText(requireContext(), getString(R.string.error_critical_format, e.message), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun handleError(errorBody: String?, code: Int) {
        val serverDetail = try {
            if (errorBody?.startsWith("{") == true) JSONObject(errorBody).optString("detail", "Error") else errorBody
        } catch (e: Exception) {
            errorBody
        }
        val msg = if (code == 422) getString(R.string.error_validation_format, serverDetail) else getString(R.string.error_server_detail_format, code, serverDetail)
        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
    }
}
