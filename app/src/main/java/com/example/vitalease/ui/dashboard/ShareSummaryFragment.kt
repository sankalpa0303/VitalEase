package com.example.vitalease.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ShareSummaryFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var tvSummary: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_share_summary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())
        tvSummary = view.findViewById(R.id.tv_summary)

        generateSummary()

        view.findViewById<Button>(R.id.btn_share).setOnClickListener {
            shareSummary()
        }
    }

    private fun generateSummary() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()

        // Get data for last 7 days
        val habits = sharedPrefManager.getHabits()
        val moods = sharedPrefManager.getMoods()
        val hydrationLogs = sharedPrefManager.getHydrationLogs()

        // Filter last 7 days
        val last7Days = mutableListOf<String>()
        for (i in 0..6) {
            calendar.time = java.util.Date()
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            last7Days.add(sdf.format(calendar.time))
        }

        val recentMoods = moods.filter { it.date in last7Days }
        val recentHydration = hydrationLogs.filter { it.date in last7Days }

        // Calculate stats
        val avgMood = if (recentMoods.isNotEmpty()) {
            recentMoods.map { it.moodLevel }.average()
        } else 0.0

        val totalWater = recentHydration.sumOf { it.amount }
        val avgWater = if (recentHydration.isNotEmpty()) totalWater / 7 else 0

        val habitCompletionRate = if (habits.isNotEmpty()) {
            val completed = habits.count { it.isCompletedToday }
            (completed * 100) / habits.size
        } else 0

        // Build summary
        val summary = buildString {
            appendLine("📊 VitalEase Weekly Summary")
            appendLine("========================")
            appendLine()
            appendLine("🎯 Habits:")
            appendLine("  • Total habits: ${habits.size}")
            appendLine("  • Today's completion: $habitCompletionRate%")
            appendLine("  • Active streaks: ${habits.count { it.streak > 0 }}")
            appendLine()
            appendLine("😊 Mood:")
            appendLine("  • Entries logged: ${recentMoods.size}")
            appendLine("  • Average mood: ${"%.1f".format(avgMood)}/5")
            appendLine()
            appendLine("💧 Hydration:")
            appendLine("  • Total water: $totalWater ml")
            appendLine("  • Daily average: $avgWater ml")
            appendLine()
            appendLine("Keep up the great work! 🌟")
        }

        tvSummary.text = summary
    }

    private fun shareSummary() {
        val summary = tvSummary.text.toString()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My VitalEase Weekly Summary")
            putExtra(Intent.EXTRA_TEXT, summary)
        }

        startActivity(Intent.createChooser(intent, "Share Summary"))
    }
}