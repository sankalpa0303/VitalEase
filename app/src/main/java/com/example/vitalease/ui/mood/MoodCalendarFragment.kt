// MoodCalendarFragment.kt
package com.example.vitalease.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MoodCalendarFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mood_calendar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val calendarView = view.findViewById<CalendarView>(R.id.calendar_view)
        val tvSelectedMood = view.findViewById<TextView>(R.id.tv_selected_mood)

        calendarView.setOnDateChangeListener { _, year, month, day ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, day)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val selectedDate = sdf.format(calendar.time)

            val moods = sharedPrefManager.getMoods().filter { it.date == selectedDate }

            if (moods.isNotEmpty()) {
                val moodText = moods.joinToString("\n") { "${it.emoji} - ${it.note}" }
                tvSelectedMood.text = "Moods on this day:\n$moodText"
            } else {
                tvSelectedMood.text = "No moods logged on this day"
            }
        }
    }
}