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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.models.TaskDifficulty
import com.unknown.akhada.models.TaskItem

class TasksListFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: TasksAdapter
    private val allTasks = mutableListOf<TaskItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_tasks_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupMockData()
        setupRecyclerView(view)
        setupDifficultyFilter(view)
    }

    private fun setupMockData() {
        allTasks.addAll(listOf(
            TaskItem(1, "AI Posture Check Squats", "Complete 20 squats with AI-verified form.", TaskDifficulty.EASY, 10),
            TaskItem(2, "Plank Stability Hold", "Hold a plank for 90 seconds.", TaskDifficulty.MEDIUM, 20),
            TaskItem(3, "Perfect-Form Overhead Press", "15 reps of strict overhead press.", TaskDifficulty.HARD, 30),
            TaskItem(4, "Elite Burpee Challenge", "50 burpees under 3 minutes.", TaskDifficulty.ULTIMATE, 100),
            TaskItem(5, "Core Activation Flow", "10-minute focused core routine.", TaskDifficulty.EASY, 10),
            TaskItem(6, "Explosive Box Jumps", "20 reps of high box jumps.", TaskDifficulty.HARD, 30)
        ))
    }

    private fun setupRecyclerView(view: View) {
        val rvTasks = view.findViewById<RecyclerView>(R.id.rvTasks)
        rvTasks.layoutManager = LinearLayoutManager(requireContext())
        
        val isLocked = sessionManager.getPoints() < 1000
        
        adapter = TasksAdapter(allTasks, isLocked) { task ->
            // Handle task click - Navigate to details
            Toast.makeText(requireContext(), getString(R.string.msg_selected, task.title), Toast.LENGTH_SHORT).show()
        }
        rvTasks.adapter = adapter
    }

    private fun setupDifficultyFilter(view: View) {
        val spinner: Spinner = view.findViewById(R.id.spinnerDifficulty)
        val isLocked = sessionManager.getPoints() < 1000

        val options = mutableListOf(
            getString(R.string.difficulty_all),
            TaskDifficulty.EASY.name,
            TaskDifficulty.MEDIUM.name,
            TaskDifficulty.HARD.name
        )
        
        if (isLocked) {
            options.add(getString(R.string.difficulty_ultimate_locked))
        } else {
            options.add(TaskDifficulty.ULTIMATE.name)
        }

        val arrayAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, options)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = arrayAdapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selected = options[position]
                
                if (selected == getString(R.string.difficulty_ultimate_locked)) {
                    Toast.makeText(requireContext(), getString(R.string.msg_ultimate_locked), Toast.LENGTH_LONG).show()
                    spinner.setSelection(0) // Reset to "All"
                    return
                }

                filterTasks(selected)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filterTasks(difficulty: String) {
        val filteredList = if (difficulty == getString(R.string.difficulty_all)) {
            allTasks
        } else {
            allTasks.filter { it.difficulty.name == difficulty }
        }
        
        val isLocked = sessionManager.getPoints() < 1000
        adapter = TasksAdapter(filteredList, isLocked) { task ->
             Toast.makeText(requireContext(), getString(R.string.msg_selected, task.title), Toast.LENGTH_SHORT).show()
        }
        view?.findViewById<RecyclerView>(R.id.rvTasks)?.adapter = adapter
    }
}
