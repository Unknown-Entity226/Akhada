package com.unknown.akhada

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.google.android.material.imageview.ShapeableImageView
import com.unknown.akhada.data.SessionManager

class EditProfileFragment : Fragment() {

    private lateinit var sessionManager: SessionManager
    private lateinit var ivAvatar: ShapeableImageView
    private lateinit var tvName: TextView
    private lateinit var tvAge: TextView
    private lateinit var tvGender: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvEmail: TextView

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            ivAvatar.setImageURI(uri)
            sessionManager.setImageUri(uri.toString())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        ivAvatar = view.findViewById(R.id.ivEditProfileAvatar)
        tvName = view.findViewById(R.id.tvCurrentName)
        tvAge = view.findViewById(R.id.tvCurrentAge)
        tvGender = view.findViewById(R.id.tvCurrentGender)
        tvPhone = view.findViewById(R.id.tvCurrentPhone)
        tvEmail = view.findViewById(R.id.tvCurrentEmail)

        loadCurrentData()

        view.findViewById<View>(R.id.rowEditImage).setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        view.findViewById<View>(R.id.rowEditName).setOnClickListener {
            showEditDialog(getString(R.string.label_edit_name), sessionManager.getUsername()) { newValue ->
                sessionManager.setUsername(newValue)
                tvName.text = newValue
            }
        }

        view.findViewById<View>(R.id.rowEditAge).setOnClickListener {
            showEditDialog(getString(R.string.label_edit_age), sessionManager.getAge(), InputType.TYPE_CLASS_NUMBER) { newValue ->
                sessionManager.setAge(newValue)
                tvAge.text = newValue
            }
        }

        view.findViewById<View>(R.id.rowEditGender).setOnClickListener {
            val genders = arrayOf("Male", "Female", "Other")
            AlertDialog.Builder(requireContext(), R.style.Theme_Akhada)
                .setTitle(getString(R.string.label_edit_gender))
                .setItems(genders) { _, which ->
                    val selected = genders[which]
                    sessionManager.setGender(selected)
                    tvGender.text = selected
                }
                .show()
        }

        view.findViewById<View>(R.id.rowEditPhone).setOnClickListener {
            showEditDialog(getString(R.string.label_edit_phone), sessionManager.getPhone(), InputType.TYPE_CLASS_PHONE) { newValue ->
                sessionManager.setPhone(newValue)
                tvPhone.text = newValue
            }
        }

        view.findViewById<View>(R.id.rowEditEmail).setOnClickListener {
            showEditDialog(getString(R.string.label_edit_email), sessionManager.getEmail(), InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS) { newValue ->
                sessionManager.setEmail(newValue)
                tvEmail.text = newValue
            }
        }

        view.findViewById<View>(R.id.btnSaveProfile).setOnClickListener {
            Toast.makeText(requireContext(), getString(R.string.msg_profile_saved_local), Toast.LENGTH_SHORT).show()
            (activity as? MainActivity)?.refreshProfileIcon()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as? MainActivity)?.setProfileIconVisible(visible = false)
    }

    override fun onPause() {
        super.onPause()
        // If we are popping back to ProfileFragment, it will handle hiding it again in its onResume
        (activity as? MainActivity)?.setProfileIconVisible(visible = true)
    }

    private fun loadCurrentData() {
        tvName.text = sessionManager.getUsername()
        tvAge.text = sessionManager.getAge()
        tvGender.text = sessionManager.getGender()
        tvPhone.text = sessionManager.getPhone()
        tvEmail.text = sessionManager.getEmail()
        
        sessionManager.getImageUri()?.let {
            ivAvatar.setImageURI(it.toUri())
        }
    }

    private fun showEditDialog(title: String, currentValue: String, inputType: Int = InputType.TYPE_CLASS_TEXT, onSave: (String) -> Unit) {
        val input = EditText(requireContext()).apply {
            setText(currentValue)
            this.inputType = inputType
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.GRAY)
        }

        AlertDialog.Builder(requireContext(), R.style.Theme_Akhada)
            .setTitle(title)
            .setView(input)
            .setPositiveButton(getString(R.string.btn_submit)) { _, _ ->
                onSave(input.text.toString())
            }
            .setNegativeButton(getString(android.R.string.cancel), null)
            .show()
    }
}
