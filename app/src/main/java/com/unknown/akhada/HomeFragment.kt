package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager
import kotlin.random.Random

class HomeFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    private val workouts = arrayOf(
        "Heavy Pull Session", "Leg Day Hypertrophy", "Upper Body Power",
        "Core & Stability Flow", "HIIT Endurance Protocol",
    )
    
    private val recommendations = arrayOf(
        Pair("Push Day Intensity Protocol", "Focus on progressive overload for bench press and overhead movements."),
        Pair("Lower Body Explosiveness", "Incorporate plyometrics and speed work into your squat variations."),
        Pair("Posterior Chain Focus", "Prioritize deadlifts and rows to build a strong back and glutes."),
        Pair("Metabolic Conditioning", "High-intensity circuits to boost cardiovascular capacity and fat oxidation."),
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sessionManager = SessionManager(requireContext())
        setupUI(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { setupUI(it) }
    }

    private fun setupUI(view: View) {
        val layoutUnauth = view.findViewById<View>(R.id.layout_unauthenticated)
        val layoutAuth = view.findViewById<View>(R.id.layout_authenticated)

        if (sessionManager.isLoggedIn()) {
            layoutUnauth.visibility = View.GONE
            layoutAuth.visibility = View.VISIBLE
            
            // Correction 3: Initialize Fresh Account States (Hide containers if fresh)
            if (sessionManager.getWorkoutsCount() == 0) {
                view.findViewById<View>(R.id.cardLastWorkout)?.visibility = View.GONE
                view.findViewById<View>(R.id.cardRecommendation)?.visibility = View.GONE
            } else {
                view.findViewById<View>(R.id.cardLastWorkout)?.visibility = View.VISIBLE
                view.findViewById<View>(R.id.cardRecommendation)?.visibility = View.VISIBLE
            }

            populateDashboard(view)
        } else {
            layoutUnauth.visibility = View.VISIBLE
            layoutAuth.visibility = View.GONE
            
            view.findViewById<View>(R.id.btnLoginSignup).setOnClickListener {
                val intent = android.content.Intent(requireContext(), LoginActivity::class.java)
                startActivity(intent)
            }
        }

        view.findViewById<View>(R.id.cardTodaysTask)?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TaskDetailsFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun populateDashboard(view: View) {
        // Populate Greeting
        val tvGreeting = view.findViewById<TextView>(R.id.tvGreeting)
        tvGreeting.text = getString(R.string.welcome_user, sessionManager.getUsername())

        // Populate Last Workout (Simulated)
        val tvLastWorkoutName = view.findViewById<TextView>(R.id.tvLastWorkoutName)
        val tvLastWorkoutMetrics = view.findViewById<TextView>(R.id.tvLastWorkoutMetrics)
        
        val randomWorkout = workouts[Random.nextInt(workouts.size)]
        tvLastWorkoutName.text = randomWorkout
        tvLastWorkoutMetrics.text = getString(
            R.string.workout_metrics_format,
            Random.nextInt(30, 90),
            Random.nextInt(200, 600),
            Random.nextInt(8, 16)
        )

        // Populate Recommendation (Simulated AI Logic)
        val tvRecName = view.findViewById<TextView>(R.id.tvRecommendationName)
        val tvRecDesc = view.findViewById<TextView>(R.id.tvRecommendationDescription)
        
        val randomRec = recommendations[Random.nextInt(recommendations.size)]
        tvRecName.text = randomRec.first
        tvRecDesc.text = randomRec.second
    }
}
