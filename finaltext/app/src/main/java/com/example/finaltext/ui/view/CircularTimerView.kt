package com.example.finaltext.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CircularTimerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var progress: Float = 1.0f // 1.0 to 0.0
    private var timeText: String = "00:24:59"

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 24f
        color = Color.parseColor("#E9ECEF")
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 24f
        color = Color.parseColor("#A81C1C")
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1A1D1E")
        textSize = 96f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val rectF = RectF()

    fun updateProgress(remainingMillis: Long, totalMillis: Long) {
        progress = if (totalMillis > 0) remainingMillis.toFloat() / totalMillis.toFloat() else 0f
        val seconds = (remainingMillis / 1000) % 60
        val minutes = (remainingMillis / (1000 * 60)) % 60
        val hours = remainingMillis / (1000 * 60 * 60)

        timeText = if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d:%02d", 0, minutes, seconds)
        }
        invalidate()
    }

    fun setTimeDisplay(text: String, progressRatio: Float) {
        timeText = text
        progress = progressRatio
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val padding = 40f
        val diameter = Math.min(width, height) - padding * 2
        val cx = width / 2f
        val cy = height / 2f
        val radius = diameter / 2f

        rectF.set(cx - radius, cy - radius, cx + radius, cy + radius)

        // Draw outer track
        canvas.drawArc(rectF, 0f, 360f, false, trackPaint)

        // Draw progress arc (-90 degrees is top)
        val sweepAngle = 360f * progress
        canvas.drawArc(rectF, -90f, sweepAngle, false, progressPaint)

        // Draw text
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(timeText, cx, textY, textPaint)
    }
}
