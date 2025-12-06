package com.example.vitalease.ui.hydration

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class HydrationBarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#20CACA")
        style = Paint.Style.FILL
    }
    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E0E0E0")
        strokeWidth = 2f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#6C757D")
        textSize = 28f
    }

    private var values: List<Int> = emptyList()
    private var labels: List<String> = emptyList()

    fun setData(values: List<Int>, labels: List<String>) {
        this.values = values
        this.labels = labels
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.isEmpty()) return

        val paddingLeft = paddingLeft + 32
        val paddingRight = paddingRight + 32
        val paddingTop = paddingTop + 32
        val paddingBottom = paddingBottom + 64

        val widthAvail = width - paddingLeft - paddingRight
        val heightAvail = height - paddingTop - paddingBottom

        // axes
        val baselineY = (height - paddingBottom).toFloat()
        canvas.drawLine(
            paddingLeft.toFloat(), baselineY,
            (width - paddingRight).toFloat(), baselineY,
            axisPaint
        )

        val maxValue = max(1, values.maxOrNull() ?: 1)
        val barCount = values.size
        val barSpacing = 16f
        val totalSpacing = barSpacing * (barCount + 1)
        val barWidth = (widthAvail - totalSpacing) / barCount.toFloat()

        var x = paddingLeft + barSpacing
        values.forEachIndexed { index, v ->
            val barHeight = (v / maxValue.toFloat()) * heightAvail
            val left = x
            val top = baselineY - barHeight
            val right = x + barWidth
            val bottom = baselineY
            canvas.drawRoundRect(left, top, right, bottom, 18f, 18f, barPaint)
            // label
            val label = labels.getOrNull(index) ?: ""
            val tw = textPaint.measureText(label)
            canvas.drawText(label, left + (barWidth - tw) / 2f, baselineY + 36f, textPaint)
            x += (barWidth + barSpacing)
        }
    }
}
