package com.unknown.akhada

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.RetrofitClient
import com.unknown.akhada.network.TrainerCreate
import com.unknown.akhada.network.TrainerResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TrainersFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var progress: ProgressBar
    private lateinit var rvTrainers: RecyclerView
    private lateinit var layoutAddTrainer: LinearLayout
    private lateinit var btnToggleAddTrainer: Button
    
    private val trainersList = mutableListOf<Trainer>()
    private lateinit var adapter: TrainerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_trainers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        
        rvTrainers = view.findViewById(R.id.rvTrainers)
        progress = view.findViewById(R.id.trainersProgress)
        layoutAddTrainer = view.findViewById(R.id.layoutAddTrainer)
        btnToggleAddTrainer = view.findViewById(R.id.btnToggleAddTrainer)
        
        rvTrainers.layoutManager = LinearLayoutManager(requireContext())
        adapter = TrainerAdapter(trainersList)
        rvTrainers.adapter = adapter
        
        btnToggleAddTrainer.setOnClickListener {
            layoutAddTrainer.visibility = if (layoutAddTrainer.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
        
        val etName = view.findViewById<TextInputEditText>(R.id.etTrainerName)
        val etSpec = view.findViewById<TextInputEditText>(R.id.etSpecialization)
        val etContact = view.findViewById<TextInputEditText>(R.id.etTrainerContact)
        val etExp = view.findViewById<TextInputEditText>(R.id.etExperience)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitTrainer)
        
        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val spec = etSpec.text.toString().trim()
            val contact = etContact.text.toString().trim()
            val expStr = etExp.text.toString().trim()
            
            if (name.isEmpty() || spec.isEmpty() || contact.isEmpty() || expStr.isEmpty()) {
                Toast.makeText(requireContext(), getString(R.string.error_fill_all_fields), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val exp = expStr.toIntOrNull() ?: 0
            val gymId = sessionManager.getGymId() ?: return@setOnClickListener
            
            val request = TrainerCreate(gymId, name, spec, contact, exp)
            saveTrainer(request)
        }
        
        loadTrainers()
    }
    
    private fun loadTrainers() {
        val myGymId = sessionManager.getGymId() ?: return

        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { progress.visibility = View.VISIBLE }
            try {
                val response = RetrofitClient.apiService.getAllTrainers()
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    if (response.isSuccessful) {
                        val allTrainers = response.body() ?: emptyList()
                        val filtered = allTrainers.filter { it.gymId == myGymId }
                        
                        trainersList.clear()
                        filtered.forEach { item ->
                            trainersList.add(Trainer(
                                name = item.trainerName,
                                info = item.specialization,
                                load = -1, // -1 means not yet tracked
                                salary = getString(R.string.placeholder_dash), 
                                memberCount = -1,
                                experience = getString(R.string.label_age_format, item.experienceYears.toString()) // Reusing age format for years
                            ))
                        }
                        adapter.notifyDataSetChanged()
                        Toast.makeText(requireContext(), getString(R.string.msg_trainers_synchronized), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { progress.visibility = View.GONE }
            }
        }
    }
    
    private fun saveTrainer(request: TrainerCreate) {
        lifecycleScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { progress.visibility = View.VISIBLE }
            try {
                val response = RetrofitClient.apiService.createTrainer(request)
                withContext(Dispatchers.Main) {
                    progress.visibility = View.GONE
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), getString(R.string.msg_trainer_added), Toast.LENGTH_SHORT).show()
                        layoutAddTrainer.visibility = View.GONE
                        // Refresh from server to ensure state consistency
                        loadTrainers()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { progress.visibility = View.GONE }
            }
        }
    }
}

data class Trainer(
    val name: String,
    val info: String,
    val load: Int, // 0-100 percentage
    val salary: String,
    val memberCount: Int,
    val experience: String
)

class TrainerAdapter(private val trainers: List<Trainer>) : RecyclerView.Adapter<TrainerAdapter.TrainerViewHolder>() {

    class TrainerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvTrainerName)
        val tvInfo: TextView = view.findViewById(R.id.tvTrainerInfo)
        val pbLoad: ProgressBar = view.findViewById(R.id.pbTrainerLoad)
        val layoutDetails: View = view.findViewById(R.id.layoutDetails)
        val tvSalary: TextView = view.findViewById(R.id.tvSalary)
        val tvEnrolled: TextView = view.findViewById(R.id.tvEnrolledCount)
        val tvExp: TextView = view.findViewById(R.id.tvExperience)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrainerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_trainer_card, parent, false)
        return TrainerViewHolder(view)
    }

    override fun onBindViewHolder(holder: TrainerViewHolder, position: Int) {
        val trainer = trainers[position]
        holder.tvName.text = trainer.name
        holder.tvInfo.text = trainer.info
        
        if (trainer.load == -1) {
            holder.pbLoad.progress = 0
            holder.pbLoad.alpha = 0.3f
            holder.tvEnrolled.text = holder.itemView.context.getString(R.string.placeholder_dash)
        } else {
            // Calculate progress based on default max 10
            val currentClients = trainer.memberCount
            val maxClients = 10
            val progressPercent = (currentClients.toFloat() / maxClients * 100).toInt()
            holder.pbLoad.progress = progressPercent
            holder.pbLoad.alpha = 1.0f
            
            val color = when {
                progressPercent < 40 -> Color.GREEN
                progressPercent < 70 -> Color.parseColor("#FFA500")
                else -> Color.RED
            }
            holder.pbLoad.progressTintList = ColorStateList.valueOf(color)
            holder.tvEnrolled.text = holder.itemView.context.getString(R.string.trainer_load_format, currentClients, maxClients)
        }

        holder.tvSalary.text = trainer.salary
        holder.tvExp.text = trainer.experience

        holder.itemView.setOnClickListener {
            holder.layoutDetails.visibility = if (holder.layoutDetails.visibility == View.VISIBLE) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
    }

    override fun getItemCount() = trainers.size
}
