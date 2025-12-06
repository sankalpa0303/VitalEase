package com.example.vitalease.ui.hydration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.models.HydrationLog
import com.example.vitalease.utils.SharedPrefManager
 

class HydrationHomeFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvGlasses: TextView
    private lateinit var btnResetWater: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        tvProgress = view.findViewById(R.id.tv_water_progress)
        progressBar = view.findViewById(R.id.progress_water)
        tvGlasses = view.findViewById(R.id.tv_glasses)
        btnResetWater = view.findViewById(R.id.btn_reset_water)

        // 👉 Buttons
        view.findViewById<Button>(R.id.btn_log_water).setOnClickListener {
            logWater()
        }

        view.findViewById<Button>(R.id.btn_set_reminder).setOnClickListener {
            findNavController().navigate(R.id.action_hydration_to_reminder)
        }

        view.findViewById<Button>(R.id.btn_view_history).setOnClickListener {
            findNavController().navigate(R.id.action_hydration_to_history)
        }

        view.findViewById<Button>(R.id.btn_notification_settings).setOnClickListener {
            findNavController().navigate(R.id.action_hydration_to_notification_settings)
        }

        view.findViewById<Button>(R.id.btn_view_chart).setOnClickListener {
            findNavController().navigate(R.id.action_hydration_to_chart)
        }

        // 👉 Reset Button Functionality
        btnResetWater.setOnClickListener {
            sharedPrefManager.clearTodayHydration()
            updateProgress()
            Toast.makeText(requireContext(), getString(R.string.reset_done), Toast.LENGTH_SHORT).show()
        }

        updateProgress()
    }

    override fun onResume() {
        super.onResume()
        updateProgress()
    }

    private fun logWater() {
        val settings = sharedPrefManager.getHydrationSettings()
        val today = sharedPrefManager.getCurrentDate()

        val log = HydrationLog(
            amount = settings.glassSize,
            date = today
        )

        sharedPrefManager.addHydrationLog(log)
        updateProgress()

        Toast.makeText(requireContext(), getString(R.string.water_logged), Toast.LENGTH_SHORT).show()
    }

    private fun updateProgress() {
        val settings = sharedPrefManager.getHydrationSettings()
        val todayWater = sharedPrefManager.getTodayHydration()

        val percentage = if (settings.dailyGoal > 0) {
            ((todayWater * 100) / settings.dailyGoal).coerceAtMost(100)
        } else 0

        progressBar.progress = percentage
        tvProgress.text = "$todayWater / ${settings.dailyGoal} ml"

        val glasses = todayWater / settings.glassSize
        tvGlasses.text = "$glasses glasses today 💧"
    }

}
