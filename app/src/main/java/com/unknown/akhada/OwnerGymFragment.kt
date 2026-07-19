package com.unknown.akhada

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.ui.WorkoutGraphView

class OwnerGymFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_owner_gym, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        
        val tvOwnerName = view.findViewById<TextView>(R.id.tvOwnerName)
        val tvGymName = view.findViewById<TextView>(R.id.tvGymName)
        val tvMerchantUpi = view.findViewById<TextView>(R.id.tvOwnerMerchantUpi)
        val graphView = view.findViewById<WorkoutGraphView>(R.id.ownerGraphCanvas)
        
        // Step 1: Dynamic Profile Binding
        tvOwnerName.text = sessionManager.getUsername()
        tvGymName.text = sessionManager.getOwnerGymName()
        tvMerchantUpi.text = sessionManager.getOwnerMerchantUpi()
        
        // Inline Performance Graph (Mockup data)
        if (sessionManager.getUserRole() == SessionManager.ROLE_OWNER) {
            val dummyData = floatArrayOf(2.5f, 4.8f, 3.2f, 5.0f, 4.1f)
            val dummyLabels = arrayOf("Mon", "Tue", "Wed", "Thu", "Fri")
            graphView.setData(dummyData, dummyLabels)
        }

        // Step 2: Sub-Flow Navigation & Hooking
        view.findViewById<View>(R.id.btnAddNewTask).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, CreateTaskFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.btnAddNewEquipment).setOnClickListener {
            Log.d("OwnerGym", "Inventory management triggered")
            Toast.makeText(requireContext(), "Inventory Management Module (Coming Soon)", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<View>(R.id.cardGymPerformance).setOnClickListener {
            Log.d("OwnerGym", "Detailed performance report requested")
            Toast.makeText(requireContext(), "Opening Detailed Analytics...", Toast.LENGTH_SHORT).show()
        }
    }
}
