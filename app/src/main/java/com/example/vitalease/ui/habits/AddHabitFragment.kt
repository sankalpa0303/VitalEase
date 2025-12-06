package com.example.vitalease.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.models.Habit
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup


class AddHabitFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var etName: EditText
    private lateinit var etDescription: EditText
    private lateinit var tvSelectedIcon: TextView
    private lateinit var chipGroupIcons: ChipGroup
    private var selectedIcon = "🎯"

    private val habitIcons = listOf(
        "🎯", "💪", "📚", "🧘", "🏃", "💧", "🥗", "😴",
        "🎨", "🎵", "✍️", "🧠", "❤️", "☀️", "🌙", "⭐"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_habit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        etName = view.findViewById(R.id.et_habit_name)
        etDescription = view.findViewById(R.id.et_habit_description)
        tvSelectedIcon = view.findViewById(R.id.tv_selected_icon)
        chipGroupIcons = view.findViewById(R.id.chip_group_icons)

        setupIconSelector()

        view.findViewById<Button>(R.id.btn_save_habit).setOnClickListener {
            saveHabit()
        }

        view.findViewById<Button>(R.id.btn_cancel).setOnClickListener {
            findNavController().navigateUp()
        }


    }

    private fun setupIconSelector() {
        habitIcons.forEach { icon ->
            val chip = Chip(requireContext()).apply {
                text = icon
                textSize = 20f
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedIcon = icon
                        tvSelectedIcon.text = icon
                    }
                }
            }
            chipGroupIcons.addView(chip)
        }

        // Select first icon by default
        (chipGroupIcons.getChildAt(0) as? Chip)?.isChecked = true
    }

    private fun saveHabit() {
        val name = etName.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter habit name", Toast.LENGTH_SHORT).show()
            return
        }

        val description = etDescription.text.toString().trim()

        val habit = Habit(
            name = name,
            description = description,
            icon = selectedIcon
        )

        sharedPrefManager.addHabit(habit)

        Toast.makeText(requireContext(), getString(R.string.habit_added), Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }
}