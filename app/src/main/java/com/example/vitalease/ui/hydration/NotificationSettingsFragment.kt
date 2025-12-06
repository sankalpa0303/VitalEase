// NotificationSettingsFragment.kt
package com.example.vitalease.ui.hydration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R

class NotificationSettingsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_notification_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tv_info).text =
            "Notification settings can be customized here.\n\n" +
                    "Features:\n" +
                    "• Sound preferences\n" +
                    "• Vibration settings\n" +
                    "• Quiet hours\n" +
                    "• Custom notification tone"
    }
}
