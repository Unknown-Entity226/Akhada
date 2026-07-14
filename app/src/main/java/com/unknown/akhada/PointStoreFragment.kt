package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class PointStoreFragment : Fragment() {

    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_point_store, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        val tvPoints = view.findViewById<TextView>(R.id.tvYourPoints)
        tvPoints.text = getString(R.string.points_format, sessionManager.getPoints())

        view.findViewById<View>(R.id.cardGetPoints).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TasksListFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}
