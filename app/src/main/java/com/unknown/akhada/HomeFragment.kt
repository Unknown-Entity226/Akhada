package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.unknown.akhada.data.SessionManager

class HomeFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    companion object {
        private var hasShownBodyMeasurementsDialog = false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        setupUI(view)
        checkBodyMeasurements()
    }

    private fun checkBodyMeasurements() {
        if (!sessionManager.hasBodyMeasurements() && !hasShownBodyMeasurementsDialog) {
            showBodyMeasurementsDialog()
        }
    }

    private fun showBodyMeasurementsDialog() {
        hasShownBodyMeasurementsDialog = true
        MaterialAlertDialogBuilder(requireContext(), R.style.ThemeOverlay_Akhada_Dialog)
            .setTitle("Complete Your Profile")
            .setMessage("Track your progress accurately by entering your starting body measurements.")
            .setPositiveButton("Enter Details") { dialog, _ ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, BodyMeasurementsFragment())
                    .addToBackStack(null)
                    .commit()
                dialog.dismiss()
            }
            .setNegativeButton("Later") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onResume() {
        super.onResume()
        view?.let { setupUI(it) }
    }

    private fun setupUI(view: View) {
        val layoutUnauth = view.findViewById<View>(R.id.layout_unauthenticated)
        val layoutNoGym = view.findViewById<View>(R.id.layout_no_gym)
        val layoutJoinedGym = view.findViewById<View>(R.id.layout_joined_gym)

        if (sessionManager.isLoggedIn()) {
            layoutUnauth.visibility = View.GONE
            
            if (sessionManager.getGymId() == null) {
                layoutNoGym.visibility = View.VISIBLE
                layoutJoinedGym.visibility = View.GONE
                
                val tvWelcome = view.findViewById<TextView>(R.id.tvWelcomeNoGym)
                tvWelcome.text = getString(R.string.welcome_user, sessionManager.getUsername())
                
                view.findViewById<View>(R.id.btnFindGym).setOnClickListener {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, GymDiscoveryFragment())
                        .addToBackStack(null)
                        .commit()
                }
            } else {
                layoutNoGym.visibility = View.GONE
                layoutJoinedGym.visibility = View.VISIBLE
                
                val tvWelcome = view.findViewById<TextView>(R.id.tvWelcomeJoinedGym)
                tvWelcome.text = getString(R.string.welcome_user, sessionManager.getUsername())
                
                view.findViewById<View>(R.id.cardTodaysTaskNew).setOnClickListener {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, TaskDetailsFragment())
                        .addToBackStack(null)
                        .commit()
                }

                view.findViewById<View>(R.id.btnSubmitTrainer).setOnClickListener {
                    // Logic for submitting trainer ID can be added here
                }
            }
        } else {
            layoutUnauth.visibility = View.VISIBLE
            layoutNoGym.visibility = View.GONE
            layoutJoinedGym.visibility = View.GONE
            
            view.findViewById<View>(R.id.btnLoginSignup).setOnClickListener {
                val intent = android.content.Intent(requireContext(), LoginActivity::class.java)
                startActivity(intent)
            }
        }
    }
}
