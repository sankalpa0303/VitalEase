package com.example.vitalease.ui.exercise

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.models.Exercise
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class AddExerciseFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_exercise, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val etName = view.findViewById<EditText>(R.id.et_exercise_name)
        val etDuration = view.findViewById<EditText>(R.id.et_duration)
        val etCalories = view.findViewById<EditText>(R.id.et_calories)
        val btnSave = view.findViewById<MaterialButton>(R.id.btn_save_exercise)

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val duration = etDuration.text.toString().toIntOrNull() ?: 0
            val calories = etCalories.text.toString().toIntOrNull() ?: 0

            if (name.isEmpty() || duration <= 0 || calories <= 0) {
                Toast.makeText(requireContext(), "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.format(Date())

            val exercise = Exercise(
                id = UUID.randomUUID().toString(),
                name = name,
                category = "General",
                durationMinutes = duration,
                caloriesBurned = calories,
                date = date,
                time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            )

            sharedPrefManager.saveExercise(exercise)
            Toast.makeText(requireContext(), "Exercise added!", Toast.LENGTH_SHORT).show()

            // Check if user reached 100 minutes today and notify once per day
            val totalToday = sharedPrefManager.getTotalExerciseDurationToday()
            if (totalToday >= 100 && !sharedPrefManager.hasExercise100NotifiedToday()) {
                showCongratsNotification(totalToday)
                sharedPrefManager.setExercise100NotifiedToday()
            }
            findNavController().navigateUp()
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
            .setContentTitle("You're doing great today!")
            .setContentText("You've reached $totalToday minutes of exercise. Keep it up!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(requireContext()).notify(1001, notification)
    }
}
