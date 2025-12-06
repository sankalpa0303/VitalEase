package com.example.vitalease.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HabitsListFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvProgress: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvEmptyState: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        // Initialize views
        recyclerView = view.findViewById(R.id.recycler_habits)
        tvProgress = view.findViewById(R.id.tv_progress)
        progressBar = view.findViewById(R.id.progress_bar)
        tvEmptyState = view.findViewById(R.id.tv_empty_state)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add_habit)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        habitAdapter = HabitAdapter(
            habits = mutableListOf(),
            onHabitClick = { habit ->
                val bundle = Bundle().apply {
                    putString("habitId", habit.id)
                }
                findNavController().navigate(R.id.habitDetailFragment, bundle)
            },
            onHabitChecked = { habit, isChecked ->
                habit.isCompletedToday = isChecked

                if (isChecked) {
                    val today = sharedPrefManager.getCurrentDate()
                    if (habit.lastCompletedDate != today) {
                        habit.totalCompletions++
                        habit.lastCompletedDate = today

                        // Update streak
                        val yesterday = getYesterdayDate()
                        if (habit.lastCompletedDate == yesterday || habit.streak == 0) {
                            habit.streak++
                        } else {
                            habit.streak = 1
                        }
                    }
                }

                sharedPrefManager.updateHabit(habit)
                updateProgress()
            },
            onHabitDelete = { habit ->
                sharedPrefManager.deleteHabit(habit.id)
                loadHabits()
            }
        )

        recyclerView.adapter = habitAdapter

        fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_habits_to_add)
        }

        loadHabits()
    }

    override fun onResume() {
        super.onResume()
        loadHabits()
    }

    private fun loadHabits() {
        val habits = sharedPrefManager.getHabits()

        if (habits.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
            tvProgress.text = "No habits yet"
            progressBar.progress = 0
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
            habitAdapter.updateHabits(habits)
            updateProgress()
        }
    }

    private fun updateProgress() {
        val habits = sharedPrefManager.getHabits()
        val completed = habits.count { it.isCompletedToday }
        val total = habits.size

        if (total > 0) {
            val percentage = (completed * 100) / total
            progressBar.progress = percentage
            tvProgress.text = "$completed / $total completed ($percentage%)"
        } else {
            progressBar.progress = 0
            tvProgress.text = "0 / 0 completed"
        }
    }

    private fun getYesterdayDate(): String {
        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.DAY_OF_MONTH, -1)
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return sdf.format(calendar.time)
    }
}