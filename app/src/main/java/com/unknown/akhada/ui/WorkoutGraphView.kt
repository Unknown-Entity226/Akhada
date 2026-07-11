package com.unknown.akhada.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

import androidx.core.graphics.toColorInt

class WorkoutGraphView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    private var data: FloatArray = floatArrayOf()
    private var labels: Array<String> = arrayOf()

    private val axisPaint = Paint().apply {
        color = Color.WHITE
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }

    private val gridPaint = Paint().apply {
        color = Color.DKGRAY
        strokeWidth = 1f
        style = Paint.Style.STROKE
    }

    private val barPaint = Paint().apply {
        color = "#2F80ED".toColorInt() // Sports Blue
        style = Paint.Style.FILL
    }

    private val textPaint = Paint().apply {
        color = Color.GRAY
        textSize = 24f
        textAlign = Paint.Align.CENTER
    }

    fun setData(newData: FloatArray, newLabels: Array<String>) {
        this.data = newData
        this.labels = newLabels
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.isEmpty()) return

        val padding = 60f
        val graphWidth = width - (padding * 2)
        val graphHeight = height - (padding * 2)

        // Draw Axes
        canvas.drawLine(padding, padding, padding, height - padding, axisPaint) // Y
        canvas.drawLine(padding, height - padding, width - padding, height - padding, axisPaint) // X

        // Draw Grid and Y-Labels (0 to max)
        val maxVal = (data.maxOrNull() ?: 10f).coerceAtLeast(5f)
        val steps = 5
        for (i in 0..steps) {
            val y = height - padding - (graphHeight * i / steps)
            canvas.drawLine(padding, y, width - padding, y, gridPaint)
            canvas.drawText((maxVal * i / steps).toInt().toString(), padding / 2, y + 8f, textPaint)
        }

        // Draw Bars and X-Labels
        val barWidth = graphWidth / data.size * 0.6f
        val spacing = graphWidth / data.size

        for (i in data.indices) {
            val x = padding + spacing * i + spacing / 2
            val barHeight = graphHeight * (data[i] / maxVal)
            
            canvas.drawRect(
                x - barWidth / 2,
                height - padding - barHeight,
                x + barWidth / 2,
                height - padding,
                barPaint
            )

            if (i < labels.size) {
                canvas.drawText(labels[i], x, height - padding / 2, textPaint)
            }
        }
    }
}
