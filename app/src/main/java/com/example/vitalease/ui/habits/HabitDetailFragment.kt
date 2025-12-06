package com.example.vitalease.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager

class HabitDetailFragment : Fragment() {

    private var habitId: String = ""
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        habitId = arguments?.getString("habitId") ?: ""
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_habit_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val habit = sharedPrefManager.getHabitById(habitId)

        if (habit != null) {
            view.findViewById<TextView>(R.id.tv_icon).text = habit.icon
            view.findViewById<TextView>(R.id.tv_name).text = habit.name
            view.findViewById<TextView>(R.id.tv_description).text = habit.description.ifEmpty { "No description" }
            view.findViewById<TextView>(R.id.tv_streak).text = "${habit.streak} days"
            view.findViewById<TextView>(R.id.tv_total).text = "${habit.totalCompletions} times"

            view.findViewById<Button>(R.id.btn_edit).setOnClickListener {
                val bundle = Bundle().apply {
                    putString("habitId", habit.id)
                }
                findNavController().navigate(R.id.editHabitFragment, bundle)
            }

            view.findViewById<Button>(R.id.btn_view_history).setOnClickListener {
                val bundle = Bundle().apply {
                    putString("habitId", habit.id)
                }
                findNavController().navigate(R.id.habitHistoryFragment, bundle)
            }
        }
    }
}