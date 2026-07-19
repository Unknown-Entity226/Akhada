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
                Toast.makeText(requireContext(), "Please fill all registration fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Email Format Check
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Invalid email format"
                return@setOnClickListener
            } else tilEmail.error = null

            // Strict Fix: 10-digit Phone Validation
            if (phone.length != 10 || !phone.all { it.isDigit() }) {
                tilPhone.error = "Phone number must be exactly 10 digits"
                return@setOnClickListener
            } else tilPhone.error = null

            // Strict Fix: 8-character Password Constraint
            if (password.length < 8) {
                tilPassword.error = "Password must be at least 8 characters long"
                etPassword.requestFocus()
                return@setOnClickListener
            } else tilPassword.error = null

            // Age Validation (10 - 100)
            val age = ageStr.toIntOrNull() ?: 0
            if (age < 10 || age > 100) {
                Toast.makeText(requireContext(), "Age must be between 10 and 100", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Strict Fix: Lowercase Gender Normalization
            val genderNormalized = when(genderRaw.lowercase()) {
                "male" -> "male"
                "female" -> "female"
                else -> "other"
            }
            
            val payload = UserRegisterRequest(
                fullName = name,
                email = email,
                phoneNumber = phone, // Mapped to 'phone_number'
                password = password, 
                age = age,
                gender = genderNormalized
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
                        Toast.makeText(requireContext(), "Registration Successful! Welcome to Akhada.", Toast.LENGTH_LONG).show()
                        parentFragmentManager.popBackStack()
                    } else {
                        // Catch HTTP 422 (Validation Rejection) or 500
                        val errorDetail = response.errorBody()?.string() ?: "Validation Error"
                        Toast.makeText(requireContext(), "Backend Rejection (422): Verify inputs matches server rules.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    btn.isEnabled = true
                    btn.alpha = 1.0f
                    Toast.makeText(requireContext(), "Network Link Failure: Check Server Connectivity", Toast.LENGTH_LONG).show()
                }
            }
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
