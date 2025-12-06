package com.example.vitalease.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager

class HabitHistoryFragment : Fragment() {

    private var habitId: String = ""
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        habitId = arguments?.getString("habitId") ?: ""
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_habit_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val habit = sharedPrefManager.getHabitById(habitId)

        if (habit != null) {
            view.findViewById<TextView>(R.id.tv_habit_name).text = habit.name
            view.findViewById<TextView>(R.id.tv_history_info).text = buildString {
                appendLine("Total completions: ${habit.totalCompletions}")
                appendLine("Current streak: ${habit.streak} days")
                appendLine("Last completed: ${habit.lastCompletedDate}")
            }
        }
    }
}