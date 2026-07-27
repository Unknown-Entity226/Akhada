package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class TaskDetailsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_task_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mock data populating
        view.findViewById<TextView>(R.id.tvTaskTitle).text = getString(R.string.mock_task_headline)
        view.findViewById<TextView>(R.id.tvTrainerName).text = getString(R.string.mock_task_trainer)
        view.findViewById<TextView>(R.id.tvDifficultyBadge).text = getString(R.string.task_difficulty_medium)
        view.findViewById<TextView>(R.id.tvTaskDescription).text = getString(R.string.mock_task_desc)
        view.findViewById<TextView>(R.id.tvPointsAllocated).text = getString(R.string.points_allocated, 50)

        view.findViewById<View>(R.id.btnCompleteTask).setOnClickListener {
            Toast.makeText(requireContext(), getString(R.string.msg_verification_sent), Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }
}
