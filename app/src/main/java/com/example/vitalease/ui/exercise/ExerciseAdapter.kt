package com.example.vitalease.ui.exercise

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageButton
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.models.Exercise

class ExerciseAdapter(
    private var exercises: MutableList<Exercise>,
    private val onExerciseClick: (Exercise) -> Unit,
    private val onDeleteExercise: (Exercise) -> Unit
) : RecyclerView.Adapter<ExerciseAdapter.ExerciseViewHolder>() {

    inner class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tv_exercise_name)
        val tvDetails: TextView = itemView.findViewById(R.id.tv_exercise_details)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_exercise)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val exercise = exercises[position]
        holder.tvName.text = exercise.name
        holder.tvDetails.text =
            "${exercise.durationMinutes} min • ${exercise.caloriesBurned} kcal"
        holder.itemView.setOnClickListener { onExerciseClick(exercise) }
        holder.btnDelete.setOnClickListener { onDeleteExercise(exercise) }
    }

    override fun getItemCount() = exercises.size

    fun updateExercises(newExercises: List<Exercise>) {
        exercises.clear()
        exercises.addAll(newExercises)
        notifyDataSetChanged()
    }
}
