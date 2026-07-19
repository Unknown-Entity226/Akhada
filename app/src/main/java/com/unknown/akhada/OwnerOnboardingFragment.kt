package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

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
        
        val etOwnerName = view.findViewById<EditText>(R.id.etOwnerName)
        val etGymName = view.findViewById<EditText>(R.id.etGymName)
        val etUpi = view.findViewById<EditText>(R.id.etUpi)
        
        view.findViewById<Button>(R.id.btnSubmitOwner).setOnClickListener {
            sessionManager.setUsername(etOwnerName.text.toString())
            sessionManager.setOwnerGymName(etGymName.text.toString())
            sessionManager.setOwnerMerchantUpi(etUpi.text.toString())
            
            (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_OWNER)
        }
    }
}
