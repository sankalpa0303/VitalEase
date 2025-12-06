package com.example.vitalease.ui.mood

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.models.MoodEntry
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.button.MaterialButton

class AddMoodFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var tvSelectedEmoji: TextView
    private lateinit var tvMoodDescription: TextView
    private lateinit var etNote: EditText
    private var selectedEmoji = "😊"
    private var selectedMoodLevel = 4


    private val moodOptions = listOf(
        Triple("😢", 1, "Sad"),
        Triple("😞", 2, "Down"),
        Triple("😐", 3, "Neutral"),
        Triple("😊", 4, "Happy"),
        Triple("😁", 5, "Excited"),
        Triple("😡", 2, "Angry"),
        Triple("😴", 3, "Tired"),
        Triple("🥳", 5, "Party"),
        Triple("😰", 2, "Anxious"),
        Triple("😌", 4, "Calm")
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        tvSelectedEmoji = view.findViewById(R.id.tv_selected_emoji)
        tvMoodDescription = view.findViewById(R.id.tv_mood_description)
        etNote = view.findViewById(R.id.et_mood_note)


        setupMoodButtons(view)

        view.findViewById<MaterialButton>(R.id.btn_save_mood).setOnClickListener {
            saveMood()
        }

        view.findViewById<MaterialButton>(R.id.btn_cancel).setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupMoodButtons(view: View) {
        val buttons = listOf(

            view.findViewById<MaterialButton>(R.id.btn_mood_2),
            view.findViewById<MaterialButton>(R.id.btn_mood_3),
            view.findViewById<MaterialButton>(R.id.btn_mood_4),
            view.findViewById<MaterialButton>(R.id.btn_mood_5),
            view.findViewById<MaterialButton>(R.id.btn_mood_6),
            view.findViewById<MaterialButton>(R.id.btn_mood_7),
            view.findViewById<MaterialButton>(R.id.btn_mood_8),
            view.findViewById<MaterialButton>(R.id.btn_mood_10)
        )

        val defaultStrokeColor = ContextCompat.getColor(requireContext(), R.color.text_secondary_light)
        val selectedColor = ContextCompat.getColor(requireContext(), R.color.accent_yellow)
        val selectedBgColor = ContextCompat.getColor(requireContext(), R.color.background_light)

        buttons.forEachIndexed { index, button ->
            val (emoji, level, description) = moodOptions[index]
            button.text = emoji

            button.setOnClickListener {
                // Update selected mood data
                selectedEmoji = emoji
                selectedMoodLevel = level
                tvSelectedEmoji.text = emoji
                tvMoodDescription.text = description

                // Reset all buttons to default outline
                buttons.forEach { btn ->
                    btn.strokeColor = ColorStateList.valueOf(defaultStrokeColor)
                    btn.backgroundTintList = ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
                }

                // Highlight selected button
                button.strokeColor = ColorStateList.valueOf(selectedColor)
                button.backgroundTintList = ColorStateList.valueOf(selectedBgColor)
            }
        }
    }

    private fun saveMood() {
        val note = etNote.text.toString().trim()
        val today = sharedPrefManager.getCurrentDate()

        val mood = MoodEntry(
            emoji = selectedEmoji,
            moodLevel = selectedMoodLevel,
            note = note,
            date = today
        )

        sharedPrefManager.addMood(mood)

        Toast.makeText(requireContext(), getString(R.string.mood_added), Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }
}
