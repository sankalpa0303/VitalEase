package com.example.vitalease.ui.hydration

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.switchmaterial.SwitchMaterial

class SetReminderFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var etInterval: EditText
    private lateinit var etDailyGoal: EditText
    private lateinit var etGlassSize: EditText
    private lateinit var switchReminder: SwitchMaterial

    private var pendingIntervalForPermission: Int? = null

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val interval = pendingIntervalForPermission
        pendingIntervalForPermission = null
        if (granted && interval != null) {
            if (ensureExactAlarmPermission()) {
                scheduleNotifications(interval)
                Toast.makeText(requireContext(), getString(R.string.reminder_set), Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        } else if (!granted) {
            Toast.makeText(requireContext(), getString(R.string.notification_permission_denied), Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_set_reminder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        etInterval = view.findViewById(R.id.et_reminder_interval)
        etDailyGoal = view.findViewById(R.id.et_daily_goal)
        etGlassSize = view.findViewById(R.id.et_glass_size)
        switchReminder = view.findViewById(R.id.switch_reminder)

        loadCurrentSettings()

        view.findViewById<Button>(R.id.btn_save_settings).setOnClickListener {
            saveSettings()
        }
        view.findViewById<Button>(R.id.btn_cancel).setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun loadCurrentSettings() {
        val settings = sharedPrefManager.getHydrationSettings()
        etInterval.setText(settings.reminderInterval.toString())
        etDailyGoal.setText(settings.dailyGoal.toString())
        etGlassSize.setText(settings.glassSize.toString())
        switchReminder.isChecked = settings.reminderEnabled
    }

    private fun saveSettings() {
        var interval = etInterval.text.toString().toIntOrNull() ?: 120
        val dailyGoal = etDailyGoal.text.toString().toIntOrNull() ?: 2000
        val glassSize = etGlassSize.text.toString().toIntOrNull() ?: 250
        val reminderEnabled = switchReminder.isChecked

        val settings = sharedPrefManager.getHydrationSettings()
        settings.reminderInterval = interval
        settings.dailyGoal = dailyGoal
        settings.glassSize = glassSize
        settings.reminderEnabled = reminderEnabled
        sharedPrefManager.saveHydrationSettings(settings)

        if (reminderEnabled) {
            // Android 13+ notifications runtime permission
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                pendingIntervalForPermission = interval
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }

            if (!ensureExactAlarmPermission()) return

            scheduleNotifications(interval)
        } else {
            cancelNotifications()
        }

        Toast.makeText(requireContext(), getString(R.string.reminder_set), Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }

    private fun ensureExactAlarmPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!am.canScheduleExactAlarms()) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intent)
                Toast.makeText(requireContext(), getString(R.string.enable_exact_alarms_hint), Toast.LENGTH_LONG).show()
                return false
            }
        }
        return true
    }

    private fun scheduleNotifications(intervalMinutes: Int) {
        HydrationReminderReceiver.scheduleExactAlarm(requireContext(), intervalMinutes)
    }

    private fun cancelNotifications() {
        HydrationReminderReceiver.cancelAlarm(requireContext())
    }
}
