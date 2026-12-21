package com.simarjot.carlauncher.ui.dashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.simarjot.carlauncher.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Renders a Google Pixel-inspired scalloped 12-lobed analog clock with thick rounded
 * Material You hands, a floating orbiting seconds dot, and an upright compact day-date label.
 */
class PixelAnalogClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val PATH_STEPS = 240
        private const val TWO_PI = (2.0 * Math.PI).toFloat()
        private const val LOBE_COUNT = 12f
        private const val LOBE_AMPLITUDE = 0.052f
        private const val MAX_SCALE = 1f + LOBE_AMPLITUDE
        private const val EDIT_HOUR = 10f
        private const val EDIT_MINUTE = 10f
        private const val EDIT_SECOND = 8f
    }

    private val dialPath = Path()
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("EEE d", Locale.getDefault())

    private var cx = 0f
    private var cy = 0f
    private var radius = 0f
    private var isTicking = false

    private val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_surface_container)
        style = Paint.Style.FILL
    }

    private val dialStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_dial_stroke)
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * resources.displayMetrics.density
    }

    private val hourTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_outline_subtle)
        style = Paint.Style.FILL
    }

    private val hourHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_hand_hour)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val minuteHandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_hand_minute)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val secondDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_accent_dot)
        style = Paint.Style.FILL
    }

    private val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_surface_container)
        style = Paint.Style.FILL
    }

    private val dateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_on_surface_variant)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        letterSpacing = 0.08f
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (!isTicking) return
            invalidate()
            val delayMs = 1000L - (System.currentTimeMillis() % 1000L)
            postDelayed(this, delayMs.coerceAtLeast(16L))
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startTickingIfVisible()
    }

    override fun onDetachedFromWindow() {
        stopTicking()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) {
            startTickingIfVisible()
        } else {
            stopTicking()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val availW = (w - paddingLeft - paddingRight).toFloat()
        val availH = (h - paddingTop - paddingBottom).toFloat()
        cx = paddingLeft + availW / 2f
        cy = paddingTop + availH / 2f
        radius = min(availW, availH) / 2f / MAX_SCALE

        dialPath.reset()
        if (radius <= 0f) return

        for (i in 0..PATH_STEPS) {
            val theta = (i.toFloat() / PATH_STEPS) * TWO_PI
            val scale = 1f + LOBE_AMPLITUDE * cos(LOBE_COUNT * theta)
            val x = cx + radius * scale * cos(theta)
            val y = cy + radius * scale * sin(theta)
            if (i == 0) {
                dialPath.moveTo(x, y)
            } else {
                dialPath.lineTo(x, y)
            }
        }
        dialPath.close()

        hourHandPaint.strokeWidth = radius * 0.165f
        minuteHandPaint.strokeWidth = radius * 0.135f
        dateTextPaint.textSize = (radius * 0.135f).coerceAtLeast(12f)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (dialPath.isEmpty || radius <= 0f) return

        // Scalloped dial background and subtle rim stroke
        canvas.drawPath(dialPath, dialPaint)
        canvas.drawPath(dialPath, dialStrokePaint)

        val hourValue: Float
        val minuteValue: Float
        val secondValue: Float
        val dateLabel: String

        if (isInEditMode) {
            hourValue = EDIT_HOUR
            minuteValue = EDIT_MINUTE
            secondValue = EDIT_SECOND
            dateLabel = "MON 21"
        } else {
            calendar.timeInMillis = System.currentTimeMillis()
            val s = calendar.get(Calendar.SECOND)
            val m = calendar.get(Calendar.MINUTE)
            val h = calendar.get(Calendar.HOUR)
            secondValue = s.toFloat()
            minuteValue = m + s / 60f
            hourValue = h + minuteValue / 60f
            dateLabel = dateFormat.format(calendar.time).uppercase(Locale.getDefault())
        }

        // Subtle cardinal hour pips inside the scalloped edge
        val pipRingRadius = radius * 0.81f
        val pipRadius = radius * 0.022f
        for (index in 0 until 4) {
            val angleRad = Math.toRadians((index * 90 - 90).toDouble())
            val px = cx + pipRingRadius * cos(angleRad).toFloat()
            val py = cy + pipRingRadius * sin(angleRad).toFloat()
            canvas.drawCircle(px, py, pipRadius, hourTickPaint)
        }

        // Upright day-date stamp tucked cleanly in the lower inner dial
        val dateBaselineY = cy + radius * 0.56f
        canvas.drawText(dateLabel, cx, dateBaselineY, dateTextPaint)

        // Hour hand (muted lavender-gray, thick rounded pill)
        val hourAngleRad = Math.toRadians((hourValue * 30f - 90f).toDouble())
        val hourLength = radius * 0.42f
        canvas.drawLine(
            cx,
            cy,
            cx + hourLength * cos(hourAngleRad).toFloat(),
            cy + hourLength * sin(hourAngleRad).toFloat(),
            hourHandPaint
        )

        // Minute hand (bright pale lavender, longer rounded pill)
        val minuteAngleRad = Math.toRadians((minuteValue * 6f - 90f).toDouble())
        val minuteLength = radius * 0.62f
        canvas.drawLine(
            cx,
            cy,
            cx + minuteLength * cos(minuteAngleRad).toFloat(),
            cy + minuteLength * sin(minuteAngleRad).toFloat(),
            minuteHandPaint
        )

        // Crisp subtle pivot dot inside the center intersection
        canvas.drawCircle(cx, cy, radius * 0.026f, centerDotPaint)

        // Floating orbiting seconds dot near the scalloped rim
        val secondAngleRad = Math.toRadians((secondValue * 6f - 90f).toDouble())
        val secondOrbitRadius = radius * 0.78f
        val sx = cx + secondOrbitRadius * cos(secondAngleRad).toFloat()
        val sy = cy + secondOrbitRadius * sin(secondAngleRad).toFloat()
        canvas.drawCircle(sx, sy, radius * 0.068f, secondDotPaint)
    }

    private fun startTickingIfVisible() {
        if (isInEditMode || isTicking || windowVisibility != VISIBLE) return
        isTicking = true
        tickRunnable.run()
    }

    private fun stopTicking() {
        isTicking = false
        removeCallbacks(tickRunnable)
    }
}
