package com.unknown.akhada

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        setupRow(view.findViewById(R.id.rowPrivacy), getString(R.string.setting_privacy_title), getString(R.string.setting_privacy_desc), R.drawable.ic_privacy)
        setupRow(view.findViewById(R.id.rowNotifications), getString(R.string.setting_notifications_title), getString(R.string.setting_notifications_desc), R.drawable.ic_notifications)
        setupRow(view.findViewById(R.id.rowSecurity), getString(R.string.setting_security_title), getString(R.string.setting_security_desc), R.drawable.ic_security)

        return view
    }

    private fun setupRow(row: View, title: String, description: String, iconRes: Int) {
        row.findViewById<TextView>(R.id.tvSettingTitle).text = title
        row.findViewById<TextView>(R.id.tvSettingDescription).text = description
        row.findViewById<ImageView>(R.id.ivSettingIcon).setImageResource(iconRes)
    }
}
