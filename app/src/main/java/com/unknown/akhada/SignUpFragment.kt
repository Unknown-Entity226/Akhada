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

            // Step 2: Navigate to Role Selection with Payload
            val bundle = Bundle().apply {
                putString("name", name)
                putString("email", email)
                putString("phone", phone)
                putString("password", password)
                putInt("age", age)
                putString("gender", genderNormalized)
            }

            val roleFragment = RoleSelectionFragment().apply { arguments = bundle }
            parentFragmentManager.beginTransaction()
                .replace(R.id.auth_fragment_container, roleFragment)
                .addToBackStack(null)
                .commit()
        }
    }
}
