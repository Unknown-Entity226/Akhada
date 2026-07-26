package com.unknown.akhada

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.unknown.akhada.data.SessionManager

class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRow(view.findViewById(R.id.rowPrivacy), getString(R.string.setting_privacy_title), getString(R.string.setting_privacy_desc), R.drawable.ic_privacy)
        setupRow(view.findViewById(R.id.rowNotifications), getString(R.string.setting_notifications_title), getString(R.string.setting_notifications_desc), R.drawable.ic_notifications)
        setupRow(view.findViewById(R.id.rowSecurity), getString(R.string.setting_security_title), getString(R.string.setting_security_desc), R.drawable.ic_security)

        view.findViewById<View>(R.id.btnLogout).setOnClickListener {
            performLogout()
        }
    }

    private fun performLogout() {
        val context = requireContext()
        
        // 1. Clear session credentials
        SessionManager(context).clearLoginSession()
        
        // 2. Wipe temporary app cache
        try {
            context.cacheDir.deleteRecursively()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        // 3. Route to Login screen and clear backstack
        val intent = Intent(context, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        
        // 4. Close current activity
        requireActivity().finish()
    }

    private fun setupRow(row: View, title: String, description: String, iconRes: Int) {
        row.findViewById<TextView>(R.id.tvSettingTitle).text = title
        row.findViewById<TextView>(R.id.tvSettingDescription).text = description
        row.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(iconRes)
    }
}
