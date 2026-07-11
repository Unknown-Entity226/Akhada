package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.PopupMenu
import androidx.fragment.app.Fragment

class WorkoutFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.fragment_workout, container, false)

        val btnExplore = view.findViewById<Button>(R.id.btnExplore)
        btnExplore.setOnClickListener {
            showExploreMenu(it)
        }

        return view
    }

    private fun showExploreMenu(view: View) {
        val popup = PopupMenu(requireContext(), view)
        popup.menu.add(getString(R.string.option_equipments))
        popup.menu.add(getString(R.string.option_exercises))

        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                getString(R.string.option_equipments) -> {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, ExploreEquipmentFragment())
                        .addToBackStack(null)
                        .commit()
                    true
                }
                getString(R.string.option_exercises) -> {
                    // Exercises implementation can go here
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}
