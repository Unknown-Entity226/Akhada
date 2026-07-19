package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class RoleSelectionFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_role_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<View>(R.id.cardMember).setOnClickListener {
            try {
                sessionManager.setUserRole(SessionManager.ROLE_MEMBER)
                (activity as? LoginActivity)?.replaceFragment(MemberOnboardingFragment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        view.findViewById<View>(R.id.cardTrainer).setOnClickListener {
            try {
                sessionManager.setUserRole(SessionManager.ROLE_TRAINER)
                (activity as? LoginActivity)?.replaceFragment(TrainerVerificationFragment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        view.findViewById<View>(R.id.cardOwner).setOnClickListener {
            try {
                sessionManager.setUserRole(SessionManager.ROLE_OWNER)
                (activity as? LoginActivity)?.replaceFragment(OwnerOnboardingFragment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
