package com.example.vitalease.ui.mood

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MoodListFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmptyState: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        recyclerView = view.findViewById(R.id.recycler_moods)
        tvEmptyState = view.findViewById(R.id.tv_empty_state)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add_mood)
        val btnChart = view.findViewById<Button>(R.id.btn_view_chart)
        val btnCalendar = view.findViewById<Button>(R.id.btn_view_calendar)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        moodAdapter = MoodAdapter(
            moods = mutableListOf(),
            onMoodClick = { mood ->
                val bundle = Bundle().apply {
                    putString("moodId", mood.id)
                }
                findNavController().navigate(R.id.moodDetailFragment, bundle)
            },
            onMoodDelete = { mood ->
                sharedPrefManager.deleteMood(mood.id)
                loadMoods()
            }
        )

        recyclerView.adapter = moodAdapter

        // ➕ Add Mood FAB
        fabAdd.setOnClickListener {
            findNavController().navigate(R.id.addMoodFragment)
        }

        // 📊 Chart Button
        btnChart.setOnClickListener {
            findNavController().navigate(R.id.moodChartFragment)
        }

        // 📅 Calendar Button
        btnCalendar.setOnClickListener {
            findNavController().navigate(R.id.moodCalendarFragment)
        }

        loadMoods()
    }

    override fun onResume() {
        super.onResume()
        loadMoods()
    }

    private fun loadMoods() {
        val moods = sharedPrefManager.getMoods()

        if (moods.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
            moodAdapter.updateMoods(moods)
        }
    }
}
