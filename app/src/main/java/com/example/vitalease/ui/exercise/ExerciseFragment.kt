package com.example.vitalease.ui.exercise

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.TextView
import android.widget.Toast
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class ExerciseFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var exerciseAdapter: ExerciseAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotalDuration: TextView
    private lateinit var tvTotalCalories: TextView
    private lateinit var tvEmptyState: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_exercise, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        recyclerView = view.findViewById(R.id.recycler_exercises)
        tvTotalDuration = view.findViewById(R.id.tv_total_duration)
        tvTotalCalories = view.findViewById(R.id.tv_total_calories)
        tvEmptyState = view.findViewById(R.id.tv_empty_state)
        val fabAddExercise = view.findViewById<FloatingActionButton>(R.id.fab_add_exercise)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        exerciseAdapter = ExerciseAdapter(
            exercises = mutableListOf(),
            onExerciseClick = { /* Future: open detail */ },
            onDeleteExercise = { exercise ->
                sharedPrefManager.deleteExercise(exercise.id)
                Toast.makeText(requireContext(), "Exercise deleted", Toast.LENGTH_SHORT).show()
                loadExercises()
            }
        )

        recyclerView.adapter = exerciseAdapter

        fabAddExercise.setOnClickListener {
            findNavController().navigate(R.id.action_exerciseFragment_to_addExerciseFragment)
        }

        loadExercises()
    }

    override fun onResume() {
        super.onResume()
        loadExercises()
    }

    private fun loadExercises() {
        val exercises = sharedPrefManager.getExercises()
        if (exercises.isEmpty()) {
            recyclerView.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
            tvTotalDuration.text = "Total Duration: 0 min"
            tvTotalCalories.text = "Calories Burned: 0 kcal"
        } else {
            recyclerView.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
            exerciseAdapter.updateExercises(exercises)

            val totalDuration = exercises.sumOf { it.durationMinutes }
            val totalCalories = exercises.sumOf { it.caloriesBurned }

            tvTotalDuration.text = "Total Duration: $totalDuration min"
            tvTotalCalories.text = "Calories Burned: $totalCalories kcal"

            // Notify once per day when reaching 100 minutes
            if (totalDuration >= 100 && !sharedPrefManager.hasExercise100NotifiedToday()) {
                showCongratsNotification(totalDuration)
                sharedPrefManager.setExercise100NotifiedToday()
            }
        }
    }

    private fun showCongratsNotification(totalToday: Int) {
        val channelId = "exercise_progress_channel"
        val nm = requireContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Exercise Progress",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(requireContext(), channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("You are doing well")
            .setContentText("You've reached $totalToday minutes of exercise today. Keep going!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(requireContext()).notify(1002, notification)
    }
}
