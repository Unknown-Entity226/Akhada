package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment

class AuthEntryFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_auth_entry, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        view.findViewById<Button>(R.id.btnLoginSignup).setOnClickListener {
            try {
                (activity as? LoginActivity)?.replaceFragment(LoginFragment())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        // Google Auth button is a placeholder layout, no listener needed for now
    }
}
