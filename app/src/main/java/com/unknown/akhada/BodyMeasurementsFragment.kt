package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.unknown.akhada.data.SessionManager

class BodyMeasurementsFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_body_measurements, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val tilWeight = view.findViewById<TextInputLayout>(R.id.tilWeight)
        val tilHeight = view.findViewById<TextInputLayout>(R.id.tilHeight)
        val etWeight = view.findViewById<TextInputEditText>(R.id.etWeight)
        val etHeight = view.findViewById<TextInputEditText>(R.id.etHeight)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSaveMeasurements)
        val btnAiScanner = view.findViewById<MaterialButton>(R.id.btnAiScanner)

        btnSave.setOnClickListener {
            val weightStr = etWeight.text.toString()
            val heightStr = etHeight.text.toString()

            val weight = weightStr.toFloatOrNull()
            val height = heightStr.toFloatOrNull()

            var isValid = true

            if (weight == null || weight < 20.0f || weight > 500.0f) {
                tilWeight.error = "Weight must be between 20kg and 500kg"
                isValid = false
            } else {
                tilWeight.error = null
            }

            if (height == null || height < 3.0f || height > 8.0f) {
                tilHeight.error = "Height must be between 3.0ft and 8.0ft"
                isValid = false
            } else {
                tilHeight.error = null
            }

            if (isValid) {
                sessionManager.saveBodyMeasurements(weight!!, height!!)
                Toast.makeText(requireContext(), "Measurements saved successfully!", Toast.LENGTH_SHORT).show()
                parentFragmentManager.popBackStack()
            }
        }

        btnAiScanner.setOnClickListener {
            Toast.makeText(requireContext(), "AI Scanner is under construction right now.", Toast.LENGTH_SHORT).show()
        }
    }
}
