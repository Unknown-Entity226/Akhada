package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText

class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val etName = view.findViewById<TextInputEditText>(R.id.etName)
        val etEmail = view.findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val etOtp = view.findViewById<TextInputEditText>(R.id.etOtp)
        val layoutOtp = view.findViewById<LinearLayout>(R.id.layoutOtp)
        val btnSendOtp = view.findViewById<Button>(R.id.btnSendOtp)
        val btnSubmitOtp = view.findViewById<Button>(R.id.btnSubmitOtp)

        btnSendOtp.setOnClickListener {
            try {
                val name = etName.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val pass = etPassword.text.toString().trim()
                
                // Overhaul: Login requires Name, Email, and Password to match UserLogin Pydantic schema
                if (name.isNotEmpty() && email.isNotEmpty() && pass.isNotEmpty()) {
                    layoutOtp.visibility = View.VISIBLE
                    btnSendOtp.visibility = View.GONE
                    Toast.makeText(requireContext(), getString(R.string.msg_otp_sent), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), getString(R.string.error_fill_login), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), getString(R.string.error_init_auth), Toast.LENGTH_SHORT).show()
            }
        }
        
        view.findViewById<Button>(R.id.btnSwitchToSignup).setOnClickListener {
            try {
                (activity as? LoginActivity)?.replaceFragment(SignUpFragment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        btnSubmitOtp.setOnClickListener {
            try {
                if (etOtp.text.toString() == "1234") {
                    val name = etName.text.toString().trim()
                    val email = etEmail.text.toString().trim()
                    val pass = etPassword.text.toString().trim()
                    
                    // Dispatch to Activity Controller for Network Execution
                    (activity as? LoginActivity)?.performLogin(name, email, pass)
                } else {
                    Toast.makeText(requireContext(), getString(R.string.error_invalid_otp), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), getString(R.string.error_session_cache), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
