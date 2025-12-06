package com.example.vitalease.ui.food

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.vitalease.R
import com.example.vitalease.models.Meal
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.button.MaterialButton
import java.util.*

class AddMealFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private val args: AddMealFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_add_meal, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        val etMealName = view.findViewById<EditText>(R.id.et_meal_name)
        val etCalories = view.findViewById<EditText>(R.id.et_meal_calories)
        val btnSave = view.findViewById<MaterialButton>(R.id.btn_save_meal)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btn_cancel_meal)
        val existingMeal = args.meal

        // If editing an existing meal, prefill data
        if (existingMeal != null) {
            etMealName.setText(existingMeal.name)
            etCalories.setText(existingMeal.calories.toString())
        }

        // ✅ Save Meal Button
        btnSave.setOnClickListener {
            val name = etMealName.text.toString().trim()
            val calories = etCalories.text.toString().toIntOrNull() ?: 0

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a meal name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val meal = existingMeal ?: Meal()
            if (meal.id.isNullOrEmpty()) meal.id = UUID.randomUUID().toString()
            meal.name = name
            meal.calories = calories
            meal.type = args.mealType
            meal.date = sharedPrefManager.getCurrentDate()

            sharedPrefManager.addMeal(meal)
            Toast.makeText(requireContext(), "Meal saved!", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }

        // ✅ Cancel Button (works correctly now)
        btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }
}
