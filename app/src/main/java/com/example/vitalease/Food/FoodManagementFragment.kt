package com.example.vitalease.ui.food

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vitalease.R
import com.example.vitalease.models.Meal
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.card.MaterialCardView

class FoodManagementFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var adapterBreakfast: FoodAdapter
    private lateinit var adapterLunch: FoodAdapter
    private lateinit var adapterDinner: FoodAdapter

    override fun onResume() {
        super.onResume()
        refreshMeals()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_food_management, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        // Setup RecyclerViews
        val rvBreakfast = view.findViewById<RecyclerView>(R.id.rv_breakfast)
        val rvLunch = view.findViewById<RecyclerView>(R.id.rv_lunch)
        val rvDinner = view.findViewById<RecyclerView>(R.id.rv_dinner)

        rvBreakfast.layoutManager = LinearLayoutManager(requireContext())
        rvLunch.layoutManager = LinearLayoutManager(requireContext())
        rvDinner.layoutManager = LinearLayoutManager(requireContext())

        adapterBreakfast = FoodAdapter(sharedPrefManager.getMealsByType("breakfast"),
            ::onEditMeal, ::onDeleteMeal)
        adapterLunch = FoodAdapter(sharedPrefManager.getMealsByType("lunch"),
            ::onEditMeal, ::onDeleteMeal)
        adapterDinner = FoodAdapter(sharedPrefManager.getMealsByType("dinner"),
            ::onEditMeal, ::onDeleteMeal)

        rvBreakfast.adapter = adapterBreakfast
        rvLunch.adapter = adapterLunch
        rvDinner.adapter = adapterDinner

        // Add buttons
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_add_breakfast).setOnClickListener {
            navigateToAddMeal("breakfast")
        }
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_add_lunch).setOnClickListener {
            navigateToAddMeal("lunch")
        }
        view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_add_dinner).setOnClickListener {
            navigateToAddMeal("dinner")
        }

    }

    private fun navigateToAddMeal(mealType: String) {
        val action = FoodManagementFragmentDirections
            .actionFoodManagementFragmentToAddMealFragment(mealType, null)
        findNavController().navigate(action)
    }

    private fun onEditMeal(meal: Meal) {
        val action = FoodManagementFragmentDirections
            .actionFoodManagementFragmentToAddMealFragment(meal.type, meal)
        findNavController().navigate(action)
    }

    private fun onDeleteMeal(meal: Meal) {
        sharedPrefManager.deleteMeal(meal)
        refreshMeals()
    }

    private fun refreshMeals() {
        adapterBreakfast.update(sharedPrefManager.getMealsByType("breakfast"))
        adapterLunch.update(sharedPrefManager.getMealsByType("lunch"))
        adapterDinner.update(sharedPrefManager.getMealsByType("dinner"))
    }
}
