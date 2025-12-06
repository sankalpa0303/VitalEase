package com.example.vitalease.ui.mood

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
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class MoodChartFragment : Fragment() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var lineChart: LineChart
    private lateinit var barChart: BarChart
    private lateinit var tvNoData: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_chart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPrefManager = SharedPrefManager(requireContext())

        // Initialize views
        lineChart = view.findViewById(R.id.line_chart)
        barChart = view.findViewById(R.id.bar_chart)
        tvNoData = view.findViewById(R.id.tv_no_data)

        setupLineChart()
        setupBarChart()
        loadChartData()
    }

    /** 🔷 Setup Line Chart (Mood Trend) */
    private fun setupLineChart() {
        lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            setNoDataText("No mood data yet")

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.DKGRAY
            }

            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 6f
                setDrawGridLines(true)
                textColor = Color.DKGRAY
            }

            axisRight.isEnabled = false
            legend.textColor = Color.DKGRAY
        }
    }

    /** 🔶 Setup Bar Chart (Mood Distribution) */
    private fun setupBarChart() {
        barChart.apply {
            description.isEnabled = false
            setFitBars(true)
            setDrawGridBackground(false)
            setNoDataText("No mood distribution data")

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.DKGRAY
                valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String {
                        val moodLabels = listOf("😢", "🙁", "😐", "🙂", "😊")
                        val index = value.toInt()
                        return if (index in moodLabels.indices) moodLabels[index] else ""
                    }
                }
            }

            axisLeft.apply {
                axisMinimum = 0f
                textColor = Color.DKGRAY
            }

            axisRight.isEnabled = false
            legend.textColor = Color.DKGRAY
        }
    }

    /** 📊 Load and Display Mood Data */
    private fun loadChartData() {
        val moods = sharedPrefManager.getMoods()

        if (moods.isEmpty()) {
            lineChart.visibility = View.GONE
            barChart.visibility = View.GONE
            tvNoData.visibility = View.VISIBLE
            return
        }

        lineChart.visibility = View.VISIBLE
        barChart.visibility = View.VISIBLE
        tvNoData.visibility = View.GONE

        // ---------- Line Chart Data (7 Days Mood Trend) ----------
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateLabels = mutableListOf<String>()
        val dateMap = mutableMapOf<String, MutableList<Int>>()

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val date = sdf.format(calendar.time)
            dateLabels.add(date)
            dateMap[date] = mutableListOf()
        }

        moods.forEach { mood ->
            if (dateMap.containsKey(mood.date)) {
                dateMap[mood.date]?.add(mood.moodLevel)
            }
        }

        val entries = mutableListOf<Entry>()
        dateLabels.forEachIndexed { index, date ->
            val levels = dateMap[date]
            if (!levels.isNullOrEmpty()) {
                val avgLevel = levels.average().toFloat()
                entries.add(Entry(index.toFloat(), avgLevel))
            }
        }

        if (entries.isEmpty()) {
            lineChart.visibility = View.GONE
        } else {
            val dataSet = LineDataSet(entries, "Mood Trend (Last 7 Days)").apply {
                color = Color.parseColor("#4A90E2")
                setCircleColor(Color.parseColor("#4A90E2"))
                lineWidth = 2f
                circleRadius = 4f
                setDrawCircleHole(false)
                valueTextSize = 10f
                setDrawFilled(true)
                fillColor = Color.parseColor("#4A90E2")
                fillAlpha = 50
                mode = LineDataSet.Mode.CUBIC_BEZIER
            }

            val lineData = LineData(dataSet)
            lineChart.data = lineData

            lineChart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val index = value.toInt()
                    return if (index in dateLabels.indices) {
                        val date = dateLabels[index]
                        val parts = date.split("-")
                        "${parts[1]}/${parts[2]}"
                    } else ""
                }
            }
            lineChart.invalidate()
        }

        // ---------- Bar Chart Data (Mood Frequency) ----------
        val moodFrequency = IntArray(5) { 0 } // 1..5 mood levels
        moods.forEach { mood ->
            val level = mood.moodLevel
            if (level in 1..5) moodFrequency[level - 1]++
        }

        val barEntries = mutableListOf<BarEntry>()
        for (i in moodFrequency.indices) {
            barEntries.add(BarEntry(i.toFloat(), moodFrequency[i].toFloat()))
        }

        if (barEntries.isEmpty()) {
            barChart.visibility = View.GONE
        } else {
            val barDataSet = BarDataSet(barEntries, "Mood Distribution").apply {
                color = Color.parseColor("#FFA726")
                valueTextColor = Color.DKGRAY
                valueTextSize = 12f
            }

            val barData = BarData(barDataSet)
            barData.barWidth = 0.5f
            barChart.data = barData
            barChart.invalidate()
        }
    }
}
