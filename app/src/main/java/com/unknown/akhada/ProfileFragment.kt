package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupGraphFilter(view)
    }

    private fun setupGraphFilter(view: View) {
        val spinner: Spinner = view.findViewById(R.id.spinnerGraphFilter)
        
        val options = arrayOf(
            getString(R.string.filter_this_week),
            getString(R.string.filter_this_month),
            getString(R.string.filter_last_month),
            getString(R.string.filter_last_3_months),
            getString(R.string.filter_last_year)
        )

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedFilter = options[position]
                updateGraphBounds(selectedFilter)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    /**
     * Logic to refresh the graph axis and data based on selected time range
     */
    private fun updateGraphBounds(filterType: String) {
        // Logic to alter X-axis (Days/Weeks/Months) and Y-axis (Hours)
        // For simulation, we show a toast with the logic refresh
        Toast.makeText(requireContext(), "Refreshing Graph for: $filterType", Toast.LENGTH_SHORT).show()
        
        when (filterType) {
            getString(R.string.filter_this_week) -> {
                // X: Mon, Tue... Sun | Y: 0-5 hrs
            }
            getString(R.string.filter_this_month) -> {
                // X: Week 1, 2, 3, 4 | Y: 0-20 hrs
            }
            // ... etc
        }
    }
}
