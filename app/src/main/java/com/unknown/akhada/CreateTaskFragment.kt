package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class CreateTaskFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_create_task, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etName = view.findViewById<TextInputEditText>(R.id.etTaskName)
        val etDesc = view.findViewById<TextInputEditText>(R.id.etTaskDesc)
        val etPoints = view.findViewById<TextInputEditText>(R.id.etTaskPoints)
        val spinnerDifficulty = view.findViewById<AutoCompleteTextView>(R.id.spinnerDifficulty)
        val btnPublish = view.findViewById<MaterialButton>(R.id.btnPublishChallenge)

        // Setup Difficulty Dropdown
        val items = arrayOf("Easy", "Medium", "Hard", "Ultimate")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, items)
        spinnerDifficulty.setAdapter(adapter)

        btnPublish.setOnClickListener {
            val name = etName.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val points = etPoints.text.toString().trim()
            val difficulty = spinnerDifficulty.text.toString()

            if (name.isEmpty() || desc.isEmpty() || points.isEmpty() || difficulty.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_fill_all_fields_publish), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Mockup Persistence Logic
            android.util.Log.d("CreateTask", "Task Published: $name, $difficulty, $points pts")
            Toast.makeText(requireContext(), getString(R.string.msg_challenge_dispatched), Toast.LENGTH_LONG).show()
            
            // Return to Owner Portal
            parentFragmentManager.popBackStack()
        }
    }
}
