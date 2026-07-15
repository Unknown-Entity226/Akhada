package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class RoleSelectionFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_role_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<View>(R.id.cardMember).setOnClickListener {
            (activity as? LoginActivity)?.replaceFragment(MemberOnboardingFragment())
        }
        
        view.findViewById<View>(R.id.cardTrainer).setOnClickListener {
            (activity as? LoginActivity)?.replaceFragment(TrainerVerificationFragment())
        }
        
        view.findViewById<View>(R.id.cardOwner).setOnClickListener {
            (activity as? LoginActivity)?.replaceFragment(OwnerOnboardingFragment())
        }
    }
}
