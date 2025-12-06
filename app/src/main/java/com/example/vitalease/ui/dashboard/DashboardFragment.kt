package com.example.vitalease.ui.dashboard

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager

    // UI Elements
    private lateinit var tvWelcome: TextView
    private lateinit var tvHabitsProgress: TextView
    private lateinit var tvWaterProgress: TextView
    private lateinit var tvMoodToday: TextView
    private lateinit var tvHabitsPercentage: TextView
    private lateinit var tvWaterPercentage: TextView

    // Progress Views (these are the gradient bars in your XML)
    private lateinit var progressHabitsView: View
    private lateinit var progressWaterView: View

    // Buttons
    private lateinit var btnAddHabit: MaterialButton
    private lateinit var btnLogMood: MaterialButton
    private lateinit var btnLogWater: MaterialButton
    private lateinit var btnFoodManagement: MaterialButton
    private lateinit var btnShareSummary: MaterialButton

    // Weekly Summary (Today + previous 6 days)
    private lateinit var tvTodayScore: TextView
    private lateinit var tvTodayHabits: TextView
    private lateinit var tvTodayWater: TextView

    private lateinit var tvDay2Score: TextView
    private lateinit var tvDay2Habits: TextView
    private lateinit var tvDay2Water: TextView
    private lateinit var tvDay3Score: TextView
    private lateinit var tvDay3Habits: TextView
    private lateinit var tvDay3Water: TextView
    private lateinit var tvDay4Score: TextView
    private lateinit var tvDay4Habits: TextView
    private lateinit var tvDay4Water: TextView
    private lateinit var tvDay5Score: TextView
    private lateinit var tvDay5Habits: TextView
    private lateinit var tvDay5Water: TextView
    private lateinit var tvDay6Score: TextView
    private lateinit var tvDay6Habits: TextView
    private lateinit var tvDay6Water: TextView
    private lateinit var tvDay7Score: TextView
    private lateinit var tvDay7Habits: TextView
    private lateinit var tvDay7Water: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPrefManager = SharedPrefManager(requireContext())

        initializeViews(view)
        setWelcomeMessage()
        loadDashboardData()
        loadWeeklySummary()
        setupClickListeners()
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
        loadWeeklySummary()
    }

    private fun initializeViews(view: View) {
        // Header & stats
        tvWelcome = view.findViewById(R.id.tv_welcome)
        tvHabitsProgress = view.findViewById(R.id.tv_habits_progress)
        tvWaterProgress = view.findViewById(R.id.tv_water_progress)
        tvMoodToday = view.findViewById(R.id.tv_mood_today)
        tvHabitsPercentage = view.findViewById(R.id.tv_habits_percentage)
        tvWaterPercentage = view.findViewById(R.id.tv_water_percentage)

        // Animated progress bars
        progressHabitsView = view.findViewById(R.id.progress_habits_view)
        progressWaterView = view.findViewById(R.id.progress_water_view)

        // Buttons
        btnAddHabit = view.findViewById(R.id.btn_add_habit)
        btnLogMood = view.findViewById(R.id.btn_log_mood)
        btnLogWater = view.findViewById(R.id.btn_log_water)
        btnFoodManagement = view.findViewById(R.id.btn_food_management)
        btnShareSummary = view.findViewById(R.id.btn_share_summary)

        // Weekly summary views
        tvTodayScore = view.findViewById(R.id.tv_today_score)
        tvTodayHabits = view.findViewById(R.id.tv_today_habits)
        tvTodayWater = view.findViewById(R.id.tv_today_water)

        tvDay2Score = view.findViewById(R.id.tv_day2_score)
        tvDay2Habits = view.findViewById(R.id.tv_day2_habits)
        tvDay2Water = view.findViewById(R.id.tv_day2_water)

        tvDay3Score = view.findViewById(R.id.tv_day3_score)
        tvDay3Habits = view.findViewById(R.id.tv_day3_habits)
        tvDay3Water = view.findViewById(R.id.tv_day3_water)

        tvDay4Score = view.findViewById(R.id.tv_day4_score)
        tvDay4Habits = view.findViewById(R.id.tv_day4_habits)
        tvDay4Water = view.findViewById(R.id.tv_day4_water)

        tvDay5Score = view.findViewById(R.id.tv_day5_score)
        tvDay5Habits = view.findViewById(R.id.tv_day5_habits)
        tvDay5Water = view.findViewById(R.id.tv_day5_water)

        tvDay6Score = view.findViewById(R.id.tv_day6_score)
        tvDay6Habits = view.findViewById(R.id.tv_day6_habits)
        tvDay6Water = view.findViewById(R.id.tv_day6_water)

        tvDay7Score = view.findViewById(R.id.tv_day7_score)
        tvDay7Habits = view.findViewById(R.id.tv_day7_habits)
        tvDay7Water = view.findViewById(R.id.tv_day7_water)
    }

    private fun setWelcomeMessage() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when (hour) {
            in 0..11 -> "Good Morning ☀️"
            in 12..16 -> "Good Afternoon 🌤️"
            in 17..20 -> "Good Evening 🌇"
            else -> "Good Night 🌙"
        }
        val userName = sharedPrefManager.getUserName() ?: "User"
        tvWelcome.text = "$greeting, $userName!"
    }

    /** ------- DASHBOARD (Today) ------- */
    private fun loadDashboardData() {
        // Habits (today)
        val habits = sharedPrefManager.getHabits()
        val completedToday = habits.count { it.isCompletedToday }
        val totalHabits = habits.size
        val habitsPercentage = if (totalHabits > 0) (completedToday * 100) / totalHabits else 0
        tvHabitsProgress.text = "$completedToday / $totalHabits habits completed"
        tvHabitsPercentage.text = "$habitsPercentage%"
        animateProgress(progressHabitsView, habitsPercentage)

        // Hydration (today)
        val settings = sharedPrefManager.getHydrationSettings()
        val todayWater = sharedPrefManager.getTodayHydration()
        val goal = settings.dailyGoal
        val waterPercentage = if (goal > 0) ((todayWater * 100) / goal).coerceAtMost(100) else 0
        tvWaterProgress.text = "$todayWater / $goal ml"
        tvWaterPercentage.text = "$waterPercentage%"
        animateProgress(progressWaterView, waterPercentage)

        // Mood (today)
        val moods = sharedPrefManager.getMoods()
        val today = sharedPrefManager.getCurrentDate()
        val todayMood = moods.firstOrNull { it.date == today }
        tvMoodToday.text = if (todayMood != null)
            "Today's mood: ${todayMood.emoji}"
        else
            "No mood logged today 😐"
    }

    /** ------- WEEKLY SUMMARY (Today + previous 6 days) ------- */
    private fun loadWeeklySummary() {
        val weeklyData = buildWeeklyDashboardData()
        if (weeklyData.isNotEmpty()) {
            updateDayCard(tvTodayScore, tvTodayHabits, tvTodayWater, weeklyData[0])
            updateDayCard(tvDay2Score, tvDay2Habits, tvDay2Water, weeklyData.getOrNull(1))
            updateDayCard(tvDay3Score, tvDay3Habits, tvDay3Water, weeklyData.getOrNull(2))
            updateDayCard(tvDay4Score, tvDay4Habits, tvDay4Water, weeklyData.getOrNull(3))
            updateDayCard(tvDay5Score, tvDay5Habits, tvDay5Water, weeklyData.getOrNull(4))
            updateDayCard(tvDay6Score, tvDay6Habits, tvDay6Water, weeklyData.getOrNull(5))
            updateDayCard(tvDay7Score, tvDay7Habits, tvDay7Water, weeklyData.getOrNull(6))
        }
    }

    // Local summary model to avoid touching SharedPrefManager API
    private data class DaySummary(
        val date: String,
        val overallScore: Int,     // 0..100
        val habitsCompleted: Int,
        val totalHabits: Int,
        val waterIntake: Int       // ml
    )

    /**
     * Build weekly dashboard data from existing sources:
     * - Habits: uses Habit.lastCompletedDate to infer per-day completion.
     * - Hydration: sums HydrationLog.amount for each date.
     * - Score: simple average of (habits%) and (water%), weighted 50/50.
     */
    private fun buildWeeklyDashboardData(): List<DaySummary> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = Date()
        val cal = Calendar.getInstance()

        val habits = sharedPrefManager.getHabits()
        val logs = sharedPrefManager.getHydrationLogs()
        val dailyGoal = sharedPrefManager.getHydrationSettings().dailyGoal.coerceAtLeast(1) // avoid div by 0

        val result = mutableListOf<DaySummary>()

        // Build list for today (index 0) and previous 6 days
        for (i in 0..6) {
            cal.time = today
            cal.add(Calendar.DAY_OF_MONTH, -i)
            val dateStr = dateFormat.format(cal.time)

            // Habits: count how many have lastCompletedDate == dateStr
            // If your Habit model doesn’t have lastCompletedDate, this will result in 0 for past days,
            // but today will still be correct via isCompletedToday.
            val completedCount = habits.count {
                // prefer lastCompletedDate when available; fallback to isCompletedToday for today
                val last = try {
                    // If your model doesn't have it, this "get" will throw; we catch and ignore.
                    val field = it::class.java.getDeclaredField("lastCompletedDate")
                    field.isAccessible = true
                    field.get(it) as? String
                } catch (_: Exception) {
                    null
                }
                when {
                    last != null -> last == dateStr
                    i == 0 -> it.isCompletedToday
                    else -> false
                }
            }
            val total = habits.size

            // Water intake for that date
            val waterForDay = logs.filter { it.date == dateStr }.sumOf { it.amount }

            // Percentages
            val habitsPct = if (total > 0) (completedCount * 100) / total else 0
            val waterPct = ((waterForDay * 100) / dailyGoal).coerceIn(0, 100)

            // Overall score = simple average
            val overall = ((habitsPct + waterPct) / 2.0).toInt()

            result.add(
                DaySummary(
                    date = dateStr,
                    overallScore = overall,
                    habitsCompleted = completedCount,
                    totalHabits = total,
                    waterIntake = waterForDay
                )
            )
        }

        // We built [today, yesterday, ...]. Your UI expects the same order, so keep as-is.
        return result
    }

    private fun updateDayCard(score: TextView, habits: TextView, water: TextView, data: DaySummary?) {
        if (data != null) {
            score.text = "${data.overallScore}%"
            habits.text = "${data.habitsCompleted}/${data.totalHabits} Habits"
            water.text = "${data.waterIntake}ml Water"
        } else {
            score.text = "--"
            habits.text = "-- Habits"
            water.text = "-- ml"
        }
    }

    /** ------- ANIMATION FOR PROGRESS BARS ------- */
    private fun animateProgress(view: View, percentage: Int) {
        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val paddingPx = (48 * displayMetrics.density).toInt() // ~24dp each side container padding
        val maxWidth = (screenWidth - paddingPx).coerceAtLeast(0)
        val targetWidth = (maxWidth * percentage).coerceAtLeast(0) / 100

        val animator = ValueAnimator.ofInt(0, targetWidth)
        animator.duration = 1000
        animator.interpolator = DecelerateInterpolator()
        animator.addUpdateListener {
            val value = it.animatedValue as Int
            view.layoutParams = view.layoutParams.apply { width = value }
            view.requestLayout()
        }
        animator.start()
    }

    /** ------- CLICKS ------- */
    private fun setupClickListeners() {
        btnAddHabit.setOnClickListener {
            findNavController().navigate(R.id.habitsListFragment)
        }
        btnLogMood.setOnClickListener {
            findNavController().navigate(R.id.moodListFragment)
        }
        btnLogWater.setOnClickListener {
            // We avoid calling a non-existent saveTodayHydration().
            // Send the user to Hydration screen where logs are added.
            findNavController().navigate(R.id.hydrationHomeFragment)
        }
        btnFoodManagement.setOnClickListener {
            findNavController().navigate(R.id.foodManagementFragment)
        }
        btnShareSummary.setOnClickListener {
            shareSummary()
        }
    }

    private fun shareSummary() {
        val habits = sharedPrefManager.getHabits()
        val completed = habits.count { it.isCompletedToday }
        val total = habits.size

        val water = sharedPrefManager.getTodayHydration()
        val goal = sharedPrefManager.getHydrationSettings().dailyGoal

        val moods = sharedPrefManager.getMoods()
        val todayMood = moods.firstOrNull { it.date == sharedPrefManager.getCurrentDate() }?.emoji ?: "😐"

        val summary = """
            📊 My Daily Summary
            
            ✅ Habits: $completed / $total completed
            💧 Water: $water / $goal ml
            😊 Mood: $todayMood

            Keep tracking your progress! 💪
        """.trimIndent()

        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, summary)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(intent, "Share Summary"))
    }
}
