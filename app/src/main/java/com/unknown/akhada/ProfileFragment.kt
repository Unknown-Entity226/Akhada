package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.imageview.ShapeableImageView
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.RetrofitClient
import com.unknown.akhada.ui.WorkoutGraphView
import kotlinx.coroutines.launch
import kotlin.random.Random

class ProfileFragment : Fragment() {

    private lateinit var graphView: WorkoutGraphView
    private lateinit var sessionManager: SessionManager
    private lateinit var tvName: TextView
    private lateinit var ivAvatar: ShapeableImageView
    private lateinit var tvGym: TextView
    private lateinit var tvFitnessLevel: TextView
    private lateinit var tvAge: TextView
    private lateinit var tvGender: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvEmail: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())
        graphView = view.findViewById(R.id.graphCanvas)
        tvName = view.findViewById(R.id.tvProfileName)
        ivAvatar = view.findViewById(R.id.ivProfileAvatar)
        tvGym = view.findViewById(R.id.tvProfileGym)
        tvFitnessLevel = view.findViewById(R.id.tvProfileFitnessLevel)
        tvAge = view.findViewById(R.id.tvProfileAge)
        tvGender = view.findViewById(R.id.tvProfileGender)
        tvPhone = view.findViewById(R.id.tvProfilePhone)
        tvEmail = view.findViewById(R.id.tvProfileEmail)
        
        setupGraphFilter(view)

        view.findViewById<View>(R.id.btnEditProfile).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EditProfileFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.setProfileIconVisible(visible = false)
        fetchProfileFromServer()
    }

    override fun onPause() {
        super.onPause()
        (activity as? MainActivity)?.setProfileIconVisible(visible = true)
    }

    private fun fetchProfileFromServer() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCurrentUser()
                if ((response.isSuccessful) && (response.body() != null)) {
                    val profile = response.body()!!
                    sessionManager.setUsername(profile.fullName)
                    sessionManager.setEmail(profile.email)
                    sessionManager.setPhone(profile.phoneNumber)
                    sessionManager.setAge(profile.age.toString())
                    sessionManager.setGender(profile.gender)
                    sessionManager.setGymId(profile.gymId)
                    sessionManager.setUserId(profile.id)
                }
            } catch (_: Exception) {}
            updateProfileUI()
        }
    }

    private fun updateProfileUI() {
        tvName.text = sessionManager.getUsername()
        tvEmail.text = getString(R.string.label_email_format, sessionManager.getEmail())
        tvPhone.text = getString(R.string.label_phone_format, sessionManager.getPhone())
        tvAge.text = getString(R.string.label_age_format, sessionManager.getAge())
        tvGender.text = getString(R.string.label_gender_format, sessionManager.getGender())

        val gymId = sessionManager.getGymId()
        tvGym.text = if (gymId == null) {
            getString(R.string.label_no_gym_joined)
        } else {
            getString(R.string.label_gym_id_format, gymId.toString())
        }

        tvFitnessLevel.text = sessionManager.getFitnessLevel()

        sessionManager.getImageUri()?.let {
            ivAvatar.setImageURI(it.toUri())
        }
    }

    private fun setupGraphFilter(view: View) {
        val spinner: Spinner = view.findViewById(R.id.spinnerGraphFilter)
        
        val options = arrayOf(
            getString(R.string.filter_this_week),
            getString(R.string.filter_this_month),
            getString(R.string.filter_last_month),
            getString(R.string.filter_last_3_months),
            getString(R.string.filter_last_year),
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

    private fun updateGraphBounds(filterType: String) {
        val (data, labels) = when (filterType) {
            getString(R.string.filter_this_week) -> {
                Pair(
                    FloatArray(7) { (Random.nextFloat() * 4) + 1 },
                    arrayOf("M", "T", "W", "T", "F", "S", "S"),
                )
            }
            getString(R.string.filter_this_month) -> {
                Pair(
                    FloatArray(4) { (Random.nextFloat() * 15) + 5 },
                    arrayOf("W1", "W2", "W3", "W4"),
                )
            }
            getString(R.string.filter_last_month) -> {
                Pair(
                    FloatArray(4) { (Random.nextFloat() * 15) + 5 },
                    arrayOf("W1", "W2", "W3", "W4"),
                )
            }
            getString(R.string.filter_last_3_months) -> {
                Pair(
                    FloatArray(3) { (Random.nextFloat() * 50) + 20 },
                    arrayOf("M1", "M2", "M3"),
                )
            }
            getString(R.string.filter_last_year) -> {
                Pair(
                    FloatArray(4) { (Random.nextFloat() * 150) + 100 },
                    arrayOf("Q1", "Q2", "Q3", "Q4"),
                )
            }
            else -> Pair(floatArrayOf(), arrayOf())
        }
        
        graphView.setData(data, labels)
    }
}
