package com.simarjot.carlauncher.ui.dashboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.SweepGradient
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.simarjot.carlauncher.R
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Minimal, bold Material You speedometer arc gauge designed to match
 * [PixelAnalogClockView]'s sculptural weight: a chunky rounded track tucked cleanly
 * inside the clover frame, crisp circular scale pips, a smooth lavender gradient sweep,
 * and a bold orbiting tip dot.
 */
class SpeedArcView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val START_ANGLE = 135f
        private const val MAX_SWEEP = 270f
        private const val PIP_COUNT = 7 // 8 circular pips: 0, 20, 40, 60, 80, 100, 120, 140
        private const val ANIM_DURATION_MS = 280L
        private const val SPEED_EPSILON = 0.25f

        // Proportional geometry relative to half = min(availW, availH) / 2f
        // Optically centered vertically inside the rounded-square card:
        // top gap (0.146H) == bottom cap gap (0.146H).
        private const val ARC_RADIUS_FACTOR = 0.75f
        private const val ARC_STROKE_FACTOR = 0.135f // matches clock minute hand thickness
        private const val PIP_ORBIT_FACTOR = 0.615f
        private const val PIP_RADIUS_FACTOR = 0.020f
        private const val CY_OFFSET_FACTOR = 0.11f // shifts horseshoe down for exact visual centering
    }

    private val rect = RectF()
    private val gradientMatrix = Matrix()

    private val arcStartColor = ContextCompat.getColor(context, R.color.pixel_speed_arc_start)
    private val arcMidColor = ContextCompat.getColor(context, R.color.pixel_speed_arc_mid)
    private val arcHighColor = ContextCompat.getColor(context, R.color.pixel_speed_arc_high)

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_outline_subtle)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = arcMidColor
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val pipInactivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_hand_hour)
        alpha = 110
        style = Paint.Style.FILL
    }

    private val pipActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_hand_minute)
        style = Paint.Style.FILL
    }

    private val tipCollarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_widget_sage_container)
        style = Paint.Style.FILL
    }

    private val tipDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.pixel_clock_accent_dot)
        style = Paint.Style.FILL
    }

    private var cx = 0f
    private var cy = 0f
    private var arcRadius = 0f
    private var strokeWidthPx = 0f
    private var pipOrbitR = 0f
    private var pipRadius = 0f
    private var displayedSpeed = if (isInEditMode) 64f else 0f
    private var speedAnimator: ValueAnimator? = null

    var maxSpeed: Float = 140f
        set(value) {
            field = value.coerceAtLeast(1f)
            invalidate()
        }

    var currentSpeed: Float = displayedSpeed
        set(value) {
            val clamped = value.coerceIn(0f, maxSpeed)
            if (abs(clamped - field) < SPEED_EPSILON && !isInEditMode) return
            field = clamped
            if (isInEditMode || !isAttachedToWindow) {
                displayedSpeed = clamped
                invalidate()
                return
            }
            speedAnimator?.cancel()
            speedAnimator = ValueAnimator.ofFloat(displayedSpeed, clamped).apply {
                duration = ANIM_DURATION_MS
                interpolator = DecelerateInterpolator()
                addUpdateListener { anim ->
                    displayedSpeed = anim.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

    override fun onDetachedFromWindow() {
        speedAnimator?.cancel()
        speedAnimator = null
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val availW = (w - paddingLeft - paddingRight).toFloat()
        val availH = (h - paddingTop - paddingBottom).toFloat()
        val half = (min(availW, availH) / 2f).coerceAtLeast(0f)
        cx = paddingLeft + availW / 2f
        cy = paddingTop + availH / 2f + half * CY_OFFSET_FACTOR

        arcRadius = half * ARC_RADIUS_FACTOR
        strokeWidthPx = half * ARC_STROKE_FACTOR
        pipOrbitR = half * PIP_ORBIT_FACTOR
        pipRadius = half * PIP_RADIUS_FACTOR

        trackPaint.strokeWidth = strokeWidthPx
        progressPaint.strokeWidth = strokeWidthPx
        rect.set(cx - arcRadius, cy - arcRadius, cx + arcRadius, cy + arcRadius)

        if (arcRadius > 0f) {
            gradientMatrix.setRotate(START_ANGLE - 10f, cx, cy)
            val gradient = SweepGradient(
                cx,
                cy,
                intArrayOf(
                    arcStartColor,
                    arcStartColor,
                    arcMidColor,
                    arcHighColor,
                    arcHighColor,
                    arcStartColor
                ),
                floatArrayOf(0f, 0.06f, 0.44f, 0.78f, 0.88f, 1f)
            )
            gradient.setLocalMatrix(gradientMatrix)
            progressPaint.shader = gradient
        } else {
            progressPaint.shader = null
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (arcRadius <= 0f) return

        val progressFraction = (displayedSpeed / maxSpeed).coerceIn(0f, 1f)
        val currentSweep = progressFraction * MAX_SWEEP
        val isMoving = displayedSpeed > 0.5f

        // Bold rounded track and smooth lavender gradient progress arc
        canvas.drawArc(rect, START_ANGLE, MAX_SWEEP, false, trackPaint)
        if (currentSweep > 0.25f) {
            canvas.drawArc(rect, START_ANGLE, currentSweep, false, progressPaint)
        }

        // Minimal circular pips echoing the Pixel clock's cardinal dots
        for (i in 0..PIP_COUNT) {
            val fraction = i.toFloat() / PIP_COUNT
            val angleRad = Math.toRadians((START_ANGLE + fraction * MAX_SWEEP).toDouble())
            val px = cx + pipOrbitR * cos(angleRad).toFloat()
            val py = cy + pipOrbitR * sin(angleRad).toFloat()
            val paint = if (isMoving && fraction <= progressFraction + 0.002f) {
                pipActivePaint
            } else {
                pipInactivePaint
            }
            canvas.drawCircle(px, py, pipRadius, paint)
        }

        // Bold indicator dot sitting cleanly on the arc tip
        val tipAngleRad = Math.toRadians((START_ANGLE + currentSweep).toDouble())
        val tipX = cx + arcRadius * cos(tipAngleRad).toFloat()
        val tipY = cy + arcRadius * sin(tipAngleRad).toFloat()
        if (isMoving) {
            canvas.drawCircle(tipX, tipY, strokeWidthPx * 0.44f, tipCollarPaint)
        }
        canvas.drawCircle(tipX, tipY, strokeWidthPx * 0.28f, tipDotPaint)
    }
}
