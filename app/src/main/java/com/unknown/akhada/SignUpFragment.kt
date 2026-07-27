package com.unknown.akhada

import android.os.Bundle
import android.util.Patterns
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
import com.google.android.material.textfield.TextInputLayout
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.RetrofitClient
import com.unknown.akhada.network.UserRegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SignUpFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_signup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etName = view.findViewById<TextInputEditText>(R.id.etName)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val etPhone = view.findViewById<TextInputEditText>(R.id.etPhone)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val etAge = view.findViewById<TextInputEditText>(R.id.etAge)
        val actvGender = view.findViewById<AutoCompleteTextView>(R.id.actvGender)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitSignup)
        val progressBar = view.findViewById<ProgressBar>(R.id.signupProgress)

        val tilPassword = view.findViewById<TextInputLayout>(R.id.tilPassword)
        val tilPhone = view.findViewById<TextInputLayout>(R.id.tilPhone)
        val tilEmail = view.findViewById<TextInputLayout>(R.id.tilEmail)

        // Seed Gender Selection Dropdown
        val genders = arrayOf("Male", "Female", "Others")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, genders)
        actvGender.setAdapter(adapter)

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val ageStr = etAge.text.toString().trim()
            val genderRaw = actvGender.text.toString().trim()

            // Step 1: Input Boundary Validation

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty() || ageStr.isEmpty() || genderRaw.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_fill_all_fields), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Email Format Check
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = getString(R.string.error_invalid_email)
                return@setOnClickListener
            } else tilEmail.error = null

            // Strict Fix: 10-digit Phone Validation
            if (phone.length != 10 || !phone.all { it.isDigit() }) {
                tilPhone.error = getString(R.string.error_phone_digits)
                return@setOnClickListener
            } else tilPhone.error = null

            // Strict Fix: 8-character Password Constraint
            if (password.length < 8) {
                tilPassword.error = getString(R.string.error_password_length)
                etPassword.requestFocus()
                return@setOnClickListener
            } else tilPassword.error = null

            // Age Validation (10 - 100)
            val age = ageStr.toIntOrNull() ?: 0
            if (age < 10 || age > 100) {
                Toast.makeText(requireContext(), getString(R.string.error_age_range), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Strict Fix: Lowercase Gender Normalization
            val genderNormalized = when(genderRaw.lowercase()) {
                "male" -> "male"
                "female" -> "female"
                else -> "other"
            }

            val role = sessionManager.getUserRole() ?: "client"

            val payload = UserRegisterRequest(
                fullName = name,
                email = email,
                phoneNumber = phone, // Mapped to 'phone_number'
                password = password,
                age = age,
                gender = genderNormalized,
                role = role
            )

            performRegistrationFlow(payload, btnSubmit, progressBar)
        }
    }

    private fun performRegistrationFlow(payload: UserRegisterRequest, btn: Button, progress: ProgressBar) {
        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                btn.isEnabled = false
                btn.alpha = 0.5f
                progress.visibility = View.VISIBLE
            }

            try {
                val response = RetrofitClient.apiService.registerUser(payload)

                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true
                    btn.alpha = 1.0f

                    if (response.isSuccessful) {
                        initializeFreshAccountState(payload)
                        Toast.makeText(requireContext(), getString(R.string.msg_registration_success), Toast.LENGTH_LONG).show()
                        
                        if (payload.role == SessionManager.ROLE_OWNER) {
                            parentFragmentManager.beginTransaction()
                                .replace(R.id.auth_fragment_container, OwnerOnboardingFragment())
                                .commit()
                        } else {
                            parentFragmentManager.popBackStack()
                        }
                    } else {
                        // Surface the ACTUAL status code + server message instead of a hardcoded "422" guess
                        val rawBody = response.errorBody()?.string()
                        val serverMessage = extractErrorMessage(rawBody)
                        val prefix = when (response.code()) {
                            400 -> getString(R.string.label_reg_failed, 400)
                            422 -> getString(R.string.label_validation_err, 422)
                            in 500..599 -> getString(R.string.label_server_err, response.code())
                            else -> getString(R.string.label_reg_failed, response.code())
                        }
                        Toast.makeText(requireContext(), getString(R.string.error_server_msg, prefix, serverMessage), Toast.LENGTH_LONG).show()
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true
                    btn.alpha = 1.0f
                    Toast.makeText(requireContext(), getString(R.string.error_network_link_failure), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    /**
     * FastAPI error bodies come in two shapes:
     *  - HTTPException (400, 401, 404...): {"detail": "Email already registered"}
     *  - Pydantic validation (422): {"detail": [{"loc": [...], "msg": "...", "type": "..."}]}
     * This pulls a human-readable message out of either.
     */
    private fun extractErrorMessage(rawBody: String?): String {
        if (rawBody.isNullOrBlank()) return getString(R.string.error_no_server_details)

        return try {
            val json = org.json.JSONObject(rawBody)
            when (val detail = json.opt("detail")) {
                is String -> detail
                is org.json.JSONArray -> {
                    (0 until detail.length()).joinToString("; ") { i ->
                        val err = detail.getJSONObject(i)
                        val field = err.optJSONArray("loc")?.let { loc ->
                            (0 until loc.length()).joinToString(".") { loc.get(it).toString() }
                        } ?: "field"
                        "$field: ${err.optString("msg", "invalid")}"
                    }
                }
                else -> rawBody
            }
        } catch (_: Exception) {
            rawBody
        }
    }

    private fun initializeFreshAccountState(payload: UserRegisterRequest) {
        sessionManager.apply {
            clearSession()
            setWorkoutsCount(0)
            setJoinedGymName(null)
            setUsername(payload.fullName)
            setEmail(payload.email)
            setPhone(payload.phoneNumber)
            setAge(payload.age.toString())
            setGender(payload.gender)
            setUserRole(payload.role)
        }
    }
}