package com.example.vitalease.ui.habits

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.models.Habit

class HabitAdapter(
    private var habits: MutableList<Habit>,
    private val onHabitClick: (Habit) -> Unit,
    private val onHabitChecked: (Habit, Boolean) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tv_habit_icon)
        val tvName: TextView = view.findViewById(R.id.tv_habit_name)
        val tvStreak: TextView = view.findViewById(R.id.tv_habit_streak)
        val checkbox: CheckBox = view.findViewById(R.id.checkbox_habit)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete_habit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]

        holder.tvIcon.text = habit.icon
        holder.tvName.text = habit.name
        holder.tvStreak.text = if (habit.streak > 0) {
            "🔥 ${habit.streak} day streak"
        } else {
            "Start your streak!"
        }

        holder.checkbox.isChecked = habit.isCompletedToday

        holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
            onHabitChecked(habit, isChecked)
        }

        holder.itemView.setOnClickListener {
            onHabitClick(habit)
        }

        holder.btnDelete.setOnClickListener {
            onHabitDelete(habit)
        }
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }
}