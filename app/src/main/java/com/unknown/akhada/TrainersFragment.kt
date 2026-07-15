package com.unknown.akhada

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TrainersFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_trainers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rvTrainers = view.findViewById<RecyclerView>(R.id.rvTrainers)
        rvTrainers.layoutManager = LinearLayoutManager(requireContext())
        
        val mockTrainers = listOf(
            Trainer("Aryan Singh", "Strength & Conditioning", 35, "₹45,000", 15, "6 Years"),
            Trainer("Sanya Malhotra", "Yoga & Mobility", 55, "₹42,000", 22, "4 Years"),
            Trainer("Vikram Rathore", "Powerlifting Specialist", 85, "₹55,000", 38, "8 Years"),
            Trainer("Riya Sen", "Zumba & HIIT", 25, "₹38,000", 12, "3 Years")
        )
        
        rvTrainers.adapter = TrainerAdapter(mockTrainers)
    }
}

data class Trainer(
    val name: String,
    val info: String,
    val load: Int,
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
        holder.pbLoad.progress = trainer.load
        
        // Workload State Engine: Update ProgressBar Tint
        val color = when {
            trainer.load < 40 -> Color.GREEN // Vibrant Safe Green
            trainer.load < 60 -> Color.parseColor("#FFA500") // Alert Orange
            trainer.load < 90 -> Color.RED // Critical Warning Red
            else -> Color.parseColor("#8B0000") // Dark Red for > 90%
        }
        holder.pbLoad.progressTintList = ColorStateList.valueOf(color)

        holder.tvSalary.text = trainer.salary
        holder.tvEnrolled.text = "${trainer.memberCount} Active"
        holder.tvExp.text = trainer.experience

        // Expandable logic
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
