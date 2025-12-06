package com.example.vitalease.ui.food

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.models.Meal

class FoodAdapter(
    private var meals: MutableList<Meal>,
    private val onEdit: (Meal) -> Unit,
    private val onDelete: (Meal) -> Unit
) : RecyclerView.Adapter<FoodAdapter.MealViewHolder>() {

    class MealViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tv_meal_name)
        val tvCalories: TextView = view.findViewById(R.id.tv_meal_calories)
        val tvNotes: TextView = view.findViewById(R.id.tv_meal_notes)
        val tvDateTime: TextView = view.findViewById(R.id.tv_meal_date_time)
        val btnEdit: ImageButton = view.findViewById(R.id.btn_edit_meal)
        val btnDelete: ImageButton = view.findViewById(R.id.btn_delete_meal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meal, parent, false)
        return MealViewHolder(view)
    }

    override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
        val meal = meals[position]
        holder.tvName.text = meal.name
        holder.tvCalories.text = "${meal.calories} kcal"
        holder.tvNotes.text = meal.notes.ifEmpty { "No notes" }
        holder.tvDateTime.text = "Added on ${meal.date} at ${meal.time}"

        holder.btnEdit.setOnClickListener { onEdit(meal) }
        holder.btnDelete.setOnClickListener { onDelete(meal) }
    }

    override fun getItemCount() = meals.size

    fun update(newMeals: MutableList<Meal>) {
        meals = newMeals
        notifyDataSetChanged()
    }
}
