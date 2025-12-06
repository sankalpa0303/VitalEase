package com.example.vitalease.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.vitalease.models.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class SharedPrefManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("VitalEasePrefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // ==================== DATE HELPERS ====================
    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    // ==================== HABITS ====================
    fun saveHabits(habits: List<Habit>) {
        prefs.edit().putString("habits", gson.toJson(habits)).apply()
    }

    fun getHabits(): MutableList<Habit> {
        val json = prefs.getString("habits", "[]")
        val type = object : TypeToken<MutableList<Habit>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun addHabit(habit: Habit) {
        val habits = getHabits()
        habits.add(habit)
        saveHabits(habits)
    }

    fun updateHabit(updatedHabit: Habit) {
        val habits = getHabits()
        val index = habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            habits[index] = updatedHabit
            saveHabits(habits)
        }
    }

    fun deleteHabit(habitId: String) {
        val habits = getHabits()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
    }

    fun getHabitById(id: String): Habit? {
        return getHabits().find { it.id == id }
    }

    // ==================== MOODS ====================
    fun saveMoods(moods: List<MoodEntry>) {
        prefs.edit().putString("moods", gson.toJson(moods)).apply()
    }

    fun getMoods(): MutableList<MoodEntry> {
        val json = prefs.getString("moods", "[]")
        val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun addMood(mood: MoodEntry) {
        val moods = getMoods()
        moods.add(0, mood)
        saveMoods(moods)
    }

    fun deleteMood(moodId: String) {
        val moods = getMoods()
        moods.removeAll { it.id == moodId }
        saveMoods(moods)
    }

    fun getMoodById(id: String): MoodEntry? {
        return getMoods().find { it.id == id }
    }

    // ==================== HYDRATION ====================
    fun saveHydrationLogs(logs: List<HydrationLog>) {
        prefs.edit().putString("hydration_logs", gson.toJson(logs)).apply()
    }

    fun getHydrationLogs(): MutableList<HydrationLog> {
        val json = prefs.getString("hydration_logs", "[]")
        val type = object : TypeToken<MutableList<HydrationLog>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun addHydrationLog(log: HydrationLog) {
        val logs = getHydrationLogs()
        logs.add(0, log)
        saveHydrationLogs(logs)
    }

    fun getTodayHydration(): Int {
        val today = getCurrentDate()
        return getHydrationLogs().filter { it.date == today }.sumOf { it.amount }
    }

    fun saveHydrationSettings(settings: HydrationSettings) {
        prefs.edit().putString("hydration_settings", gson.toJson(settings)).apply()
    }

    fun getHydrationSettings(): HydrationSettings {
        val json = prefs.getString("hydration_settings", null)
        return if (json != null) gson.fromJson(json, HydrationSettings::class.java)
        else HydrationSettings()
    }

    fun clearTodayHydration() {
        val today = getCurrentDate()
        val logs = getHydrationLogs()
        logs.removeAll { it.date == today }
        saveHydrationLogs(logs)
    }

    // ==================== FOOD MANAGEMENT ====================
    fun saveMeals(meals: List<Meal>) {
        prefs.edit().putString("meals", gson.toJson(meals)).apply()
    }

    private fun getAllMeals(): MutableList<Meal> {
        val json = prefs.getString("meals", "[]")
        val type = object : TypeToken<MutableList<Meal>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun getMealsByType(type: String): MutableList<Meal> {
        val today = getCurrentDate()
        return getAllMeals().filter { it.type == type && it.date == today }.toMutableList()
    }

    fun addMeal(meal: Meal) {
        val meals = getAllMeals()
        if (meal.date.isEmpty()) meal.date = getCurrentDate()
        if (meal.time.isEmpty()) meal.time = getCurrentTime()
        val index = meals.indexOfFirst { it.id == meal.id }
        if (index != -1) meals[index] = meal else meals.add(meal)
        saveMeals(meals)
    }

    fun deleteMeal(meal: Meal) {
        val meals = getAllMeals().filterNot { it.id == meal.id }
        saveMeals(meals)
    }

    // ==================== EXERCISE TRACKER ====================
    fun saveExercises(exercises: List<Exercise>) {
        prefs.edit().putString("exercises", gson.toJson(exercises)).apply()
    }

    fun getExercises(): MutableList<Exercise> {
        val json = prefs.getString("exercises", "[]")
        val type = object : TypeToken<MutableList<Exercise>>() {}.type
        return gson.fromJson(json, type) ?: mutableListOf()
    }

    fun saveExercise(exercise: Exercise) {
        val exercises = getExercises()
        exercises.add(0, exercise)
        saveExercises(exercises)
    }

    fun deleteExercise(id: String) {
        val exercises = getExercises()
        exercises.removeAll { it.id == id }
        saveExercises(exercises)
    }

    fun getExerciseByDate(date: String): List<Exercise> {
        return getExercises().filter { it.date == date }
    }

    fun getTotalExerciseDurationToday(): Int {
        val today = getCurrentDate()
        return getExercises().filter { it.date == today }.sumOf { it.durationMinutes }
    }

    fun getTotalCaloriesBurnedToday(): Int {
        val today = getCurrentDate()
        return getExercises().filter { it.date == today }.sumOf { it.caloriesBurned }
    }

    fun hasExercise100NotifiedToday(): Boolean {
        val lastNotifiedDate = prefs.getString("exercise_100_notified_date", null)
        return lastNotifiedDate == getCurrentDate()
    }

    fun setExercise100NotifiedToday() {
        prefs.edit().putString("exercise_100_notified_date", getCurrentDate()).apply()
    }

    // ==================== THEME SETTINGS ====================
    fun setTheme(isDark: Boolean) {
        prefs.edit().putBoolean("dark_theme", isDark).apply()
    }

    fun isDarkTheme(): Boolean {
        return prefs.getBoolean("dark_theme", false)
    }

    // ==================== APP SETTINGS ====================
    fun setFirstLaunch(isFirst: Boolean) {
        prefs.edit().putBoolean("first_launch", isFirst).apply()
    }

    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean("first_launch", true)
    }

    // ==================== USER AUTH ====================
    fun saveUser(name: String, email: String, password: String) {
        prefs.edit().apply {
            putString("user_name", name)
            putString("user_email", email)
            putString("user_password", password)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun validateUser(email: String, password: String): Boolean {
        val savedEmail = prefs.getString("user_email", null)
        val savedPassword = prefs.getString("user_password", null)
        val isValid = (email == savedEmail && password == savedPassword)
        if (isValid) {
            prefs.edit().putBoolean("is_logged_in", true).apply()
        }
        return isValid
    }

    fun getUserName(): String? {
        return prefs.getString("user_name", "Guest")
    }

    fun getUserEmail(): String? {
        return prefs.getString("user_email", null)
    }

    fun isUserLoggedIn(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    fun logoutUser() {
        prefs.edit().apply {
            remove("is_logged_in")
            remove("user_name")
            remove("user_email")
            remove("user_password")
            apply()
        }
    }
}
