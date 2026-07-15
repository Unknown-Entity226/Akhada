package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class MemberExperienceFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_member_experience, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Experience selection cards could have state management here, 
        // for now we just handle the final initialization.
        
        view.findViewById<Button>(R.id.btnCompleteOnboarding).setOnClickListener {
            (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_MEMBER)
        }
    }
}
