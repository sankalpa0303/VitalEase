package com.example.vitalease.ui.hydration

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.vitalease.R
import com.example.vitalease.utils.SharedPrefManager
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class HydrationChartFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart
    private lateinit var tvAverageValue: TextView
    private lateinit var tvTotalValue: TextView
    private lateinit var tvGoalPercentage: TextView
    private lateinit var tvSubtitle: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration_chart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())
        barChart = view.findViewById(R.id.hydration_chart)
        pieChart = view.findViewById(R.id.hydration_pie_chart)
        tvAverageValue = view.findViewById(R.id.tv_average_value)
        tvTotalValue = view.findViewById(R.id.tv_total_value)
        tvGoalPercentage = view.findViewById(R.id.tv_goal_percentage)
        tvSubtitle = view.findViewById(R.id.tv_chart_subtitle)

        setupBarChart()
        setupPieChart()
        loadHydrationData()
    }

    /** 📊 Set up the bar chart look */
    private fun setupBarChart() {
        barChart.apply {
            description.isEnabled = false
            setDrawGridBackground(false)
            setFitBars(true)
            setNoDataText("No hydration data available")

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                textColor = Color.DKGRAY
            }

            axisLeft.textColor = Color.DKGRAY
            axisRight.isEnabled = false
            legend.textColor = Color.DKGRAY
        }
    }

    /** 🥧 Set up the pie chart look */
    private fun setupPieChart() {
        pieChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.TRANSPARENT)
            setUsePercentValues(true)
            setEntryLabelColor(Color.DKGRAY)
            setEntryLabelTextSize(12f)
            legend.textColor = Color.DKGRAY
        }
    }

    /** 💧 Load hydration data from SharedPrefManager */
    private fun loadHydrationData() {
        val hydrationLogs = sharedPrefManager.getHydrationLogs()
        val settings = sharedPrefManager.getHydrationSettings()
        val goal = settings.dailyGoal.takeIf { it > 0 } ?: 2000 // Default 2000ml

        if (hydrationLogs.isEmpty()) {
            barChart.clear()
            pieChart.clear()
            return
        }

        // --- Prepare data for last 7 days ---
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val dateLabels = mutableListOf<String>()
        val dateMap = mutableMapOf<String, Int>()

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val date = sdf.format(calendar.time)
            dateLabels.add(date)
            dateMap[date] = 0
        }

        hydrationLogs.forEach { log ->
            if (dateMap.containsKey(log.date)) {
                dateMap[log.date] = dateMap[log.date]!! + log.amount
            }
        }

        // --- Bar chart entries ---
        val barEntries = mutableListOf<BarEntry>()
        var total = 0
        dateLabels.forEachIndexed { index, date ->
            val amount = dateMap[date] ?: 0
            barEntries.add(BarEntry(index.toFloat(), amount.toFloat()))
            total += amount
        }

        val average = total / 7
        val goalPercent = (average * 100) / goal

        tvAverageValue.text = "${average}ml"
        tvTotalValue.text = "${total}ml"
        tvGoalPercentage.text = "${goalPercent}%"
        tvSubtitle.text = "Last 7 days hydration summary"

        // --- Bar Chart Setup ---
        val barDataSet = BarDataSet(barEntries, "Water Intake (ml)").apply {
            color = Color.parseColor("#4A90E2")
            valueTextColor = Color.DKGRAY
            valueTextSize = 12f
        }

        val barData = BarData(barDataSet)
        barChart.data = barData

        barChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                if (index >= 0 && index < dateLabels.size) {
                    val date = dateLabels[index]
                    return date.substring(5) // MM-DD
                }
                return ""
            }
        }

        barChart.invalidate()

        // --- Pie Chart Setup (SAME DATA AS BAR CHART) ---
        val pieEntries = mutableListOf<PieEntry>()
        dateMap.forEach { (date, amount) ->
            if (amount > 0) pieEntries.add(PieEntry(amount.toFloat(), date.substring(5)))
        }

        if (pieEntries.isEmpty()) {
            pieChart.clear()
        } else {
            val pieDataSet = PieDataSet(pieEntries, "Water Intake Distribution").apply {
                colors = listOf(
                    Color.parseColor("#42A5F5"),
                    Color.parseColor("#64B5F6"),
                    Color.parseColor("#90CAF9"),
                    Color.parseColor("#BBDEFB"),
                    Color.parseColor("#2196F3"),
                    Color.parseColor("#1E88E5"),
                    Color.parseColor("#1565C0")
                )
                valueTextColor = Color.WHITE
                valueTextSize = 12f
                sliceSpace = 2f
            }

            val pieData = PieData(pieDataSet)
            pieChart.data = pieData
            pieChart.invalidate() // 🔄 Must call to refresh
        }
    }
}
