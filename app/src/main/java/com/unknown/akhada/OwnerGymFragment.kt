package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.RecentMember
import com.unknown.akhada.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OwnerGymFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var tvTotalMembers: TextView
    private lateinit var tvTotalTrainers: TextView
    private lateinit var rvRecentMembers: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var fabAddTrainer: FloatingActionButton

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

        tvTotalMembers = view.findViewById(R.id.tvTotalMembers)
        tvTotalTrainers = view.findViewById(R.id.tvTotalTrainers)
        rvRecentMembers = view.findViewById(R.id.rvRecentMembers)
        progress = view.findViewById(R.id.dashboardProgress)
        fabAddTrainer = view.findViewById(R.id.fabAddTrainer)

        rvRecentMembers.layoutManager = LinearLayoutManager(requireContext())

        fabAddTrainer.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TrainersFragment())
                .addToBackStack(null)
                .commit()
        }

        loadDashboardData()
    }

    private fun loadDashboardData() {
        val gymId = sessionManager.getGymId()
        if (gymId == null) {
            Toast.makeText(requireContext(), getString(R.string.label_no_gym_joined), Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                progress.visibility = View.VISIBLE
            }

            try {
                val response = RetrofitClient.apiService.getGymDashboard(gymId)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    if (response.isSuccessful) {
                        val dashboard = response.body()
                        if (dashboard != null) {
                            tvTotalMembers.text = dashboard.totalMembers.toString()
                            tvTotalTrainers.text = dashboard.totalTrainers.toString()
                            setupRecentMembersList(dashboard.recentMembers)
                        }
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.error_server_handshake, response.code()), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    Toast.makeText(requireContext(), getString(R.string.error_network, e.message), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupRecentMembersList(members: List<RecentMember>) {
        val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                val v = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false)
                return object : RecyclerView.ViewHolder(v) {}
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val member = members[position]
                holder.itemView.findViewById<TextView>(android.R.id.text1).apply {
                    text = member.fullName
                    setTextColor(android.graphics.Color.WHITE)
                }
                holder.itemView.findViewById<TextView>(android.R.id.text2).apply {
                    text = getString(R.string.member_plan_status_format, member.planName, member.status)
                    setTextColor(android.graphics.Color.GRAY)
                }
            }

            override fun getItemCount(): Int = members.size
        }
        rvRecentMembers.adapter = adapter
    }
}
