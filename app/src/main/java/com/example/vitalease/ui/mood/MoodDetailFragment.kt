package com.example.vitalease.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MoodDetailFragment : Fragment() {

    private var moodId: String = ""
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        moodId = arguments?.getString("moodId") ?: ""
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mood_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val mood = sharedPrefManager.getMoodById(moodId)

        if (mood != null) {
            view.findViewById<TextView>(R.id.tv_emoji).text = mood.emoji
            view.findViewById<TextView>(R.id.tv_note).text = mood.note.ifEmpty { "No note added" }

            val sdf = SimpleDateFormat("EEEE, MMMM dd, yyyy 'at' HH:mm", Locale.getDefault())
            view.findViewById<TextView>(R.id.tv_date).text = sdf.format(Date(mood.timestamp))
            view.findViewById<TextView>(R.id.tv_mood_level).text = "Mood level: ${mood.moodLevel}/5"
        }
    }
}