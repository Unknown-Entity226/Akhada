package com.unknown.akhada

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class TrainerVerificationFragment : Fragment() {

    private var selectedFileUri: Uri? = null
    private lateinit var tvFileName: TextView
    private lateinit var sessionManager: SessionManager

    private val getPdf = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            tvFileName.text = it.lastPathSegment ?: getString(R.string.msg_document_selected)
            tvFileName.setTextColor(android.graphics.Color.WHITE)
            sessionManager.setTrainerCertUri(it.toString())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        sessionManager = SessionManager(requireContext())
        return inflater.inflate(R.layout.fragment_trainer_verification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        tvFileName = view.findViewById(R.id.tvFileName)
        val btnUpload = view.findViewById<Button>(R.id.btnUploadPdf)
        val btnSubmit = view.findViewById<Button>(R.id.btnSubmitTrainer)
        val etTargetGym = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etTargetGym)
        
        btnUpload.setOnClickListener {
            getPdf.launch("application/pdf")
        }
        
        btnSubmit.setOnClickListener {
            sessionManager.setTrainerTargetGym(etTargetGym.text.toString())
            AlertDialog.Builder(requireContext(), androidx.appcompat.R.style.Theme_AppCompat_Dialog_Alert)
                .setTitle(getString(R.string.title_verification_dispatched))
                .setMessage("Request dispatched to Gym Owner for authorization review.")
                .setPositiveButton("OK") { _, _ ->
                    (activity as? LoginActivity)?.completeOnboarding(SessionManager.ROLE_TRAINER)
                }
                .show()
        }
    }
}
