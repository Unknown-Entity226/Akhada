package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PointStoreFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var tvPoints: TextView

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

        tvPoints = view.findViewById(R.id.tvYourPoints)
        tvPoints.text = getString(R.string.points_format, 0)

        view.findViewById<View>(R.id.cardGetPoints).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TasksListFragment())
                .addToBackStack(null)
                .commit()
        }

        loadPoints()
    }

    private fun loadPoints() {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getMyRewards()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val rewards = response.body() ?: emptyList()
                        val totalPoints = rewards.sumOf { it.points }
                        tvPoints.text = getString(R.string.points_format, totalPoints)
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.error_sync_points), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), getString(R.string.error_points_sync_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
