package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class MemberOnboardingFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_member_onboarding, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val etAge = view.findViewById<EditText>(R.id.etAge)
        val etGender = view.findViewById<AutoCompleteTextView>(R.id.etGender)

        // Seed Gender Selection
        val genders = arrayOf("Male", "Female", "Others")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, genders)
        etGender.setAdapter(adapter)
        
        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            sessionManager.setAge(etAge.text.toString())
            sessionManager.setGender(etGender.text.toString())
            
            // Correction 3: Initialize Fresh Account States
            sessionManager.setWorkoutsCount(0)
            sessionManager.setJoinedGymName(null)

            // Skip MemberExperienceFragment as per Correction 1: Eliminate Redundant Form Checks
            (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_MEMBER)
        }
    }
}
