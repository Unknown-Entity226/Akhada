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
import com.unknown.akhada.data.SessionManager

class LoginFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val etPhone = view.findViewById<TextInputEditText>(R.id.etPhone)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val etOtp = view.findViewById<TextInputEditText>(R.id.etOtp)
        val layoutOtp = view.findViewById<LinearLayout>(R.id.layoutOtp)
        val btnSendOtp = view.findViewById<Button>(R.id.btnSendOtp)
        val btnSubmitOtp = view.findViewById<Button>(R.id.btnSubmitOtp)
        
        val sessionManager = SessionManager(requireContext())

        btnSendOtp.setOnClickListener {
            val phone = etPhone.text.toString()
            val pass = etPassword.text.toString()
            
            if (phone.isNotEmpty() && pass.isNotEmpty()) {
                val role = sessionManager.validateTestCredentials(phone, pass)
                if (role != null) {
                    layoutOtp.visibility = View.VISIBLE
                    btnSendOtp.visibility = View.GONE
                    Toast.makeText(requireContext(), "OTP Sent: 1234", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Invalid Credentials", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Fill phone and password", Toast.LENGTH_SHORT).show()
            }
        }
        
        btnSubmitOtp.setOnClickListener {
            if (etOtp.text.toString() == "1234") {
                val phone = etPhone.text.toString()
                val pass = etPassword.text.toString()
                val role = sessionManager.validateTestCredentials(phone, pass)!!
                
                (activity as? LoginActivity)?.completeOnboarding(role)
            } else {
                Toast.makeText(requireContext(), "Invalid OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
