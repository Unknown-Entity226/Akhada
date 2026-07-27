package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class MemberExperienceFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private var selectedLevel: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_member_experience, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val cards = mapOf(
            R.id.cardBeginner to "Beginner",
            R.id.cardIntermediate to "Intermediate",
            R.id.cardExpert to "Expert",
            R.id.cardPro to "Bodybuilder"
        )

        cards.forEach { (id, level) ->
            view.findViewById<View>(id).setOnClickListener {
                selectedLevel = level
                // Reset backgrounds to default dark card, highlight selected one
                cards.keys.forEach { cardId ->
                    view.findViewById<View>(cardId).setBackgroundResource(R.drawable.bg_card_dark)
                }
                view.findViewById<View>(id).setBackgroundResource(R.drawable.bg_card_selected) // Assume this exists or will be added
                Toast.makeText(requireContext(), getString(R.string.msg_selected, level), Toast.LENGTH_SHORT).show()
            }
        }
        
        view.findViewById<Button>(R.id.btnCompleteOnboarding).setOnClickListener {
            selectedLevel?.let { level ->
                sessionManager.setFitnessLevel(level)
                (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_MEMBER)
            } ?: run {
                Toast.makeText(requireContext(), getString(R.string.error_select_experience), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
