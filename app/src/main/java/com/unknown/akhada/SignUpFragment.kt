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

class SignUpFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_signup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val etOtp = view.findViewById<TextInputEditText>(R.id.etOtp)
        val layoutOtp = view.findViewById<LinearLayout>(R.id.layoutOtp)
        val btnSendOtp = view.findViewById<Button>(R.id.btnSendOtp)
        val btnSubmitOtp = view.findViewById<Button>(R.id.btnSubmitOtp)

        btnSendOtp.setOnClickListener {
            layoutOtp.visibility = View.VISIBLE
            btnSendOtp.visibility = View.GONE
            Toast.makeText(requireContext(), "OTP Sent: 1234", Toast.LENGTH_SHORT).show()
        }
        
        btnSubmitOtp.setOnClickListener {
            if (etOtp.text.toString() == "1234") {
                (activity as? LoginActivity)?.replaceFragment(ProfileParametersFragment())
            } else {
                Toast.makeText(requireContext(), "Invalid OTP", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
