package com.simarjot.carlauncher.ui.dashboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.simarjot.carlauncher.R
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Renders Google Pixel Material You expressive widget shapes:
 * - [SHAPE_WAVY_CIRCLE]: 12-lobed scalloped cookie/flower silhouette
 * - [SHAPE_CLOVER]: 4-lobed rounded clover silhouette
 * - [SHAPE_PEBBLE]: Organic irregular pebble silhouette
 * - [SHAPE_SQUIRCLE]: Continuous-curvature superellipse squircle
 */
class PixelShapeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        const val SHAPE_WAVY_CIRCLE = 0
        const val SHAPE_CLOVER = 1
        const val SHAPE_PEBBLE = 2
        const val SHAPE_SQUIRCLE = 3

        private const val PATH_STEPS = 240
        private const val TWO_PI = (2.0 * Math.PI).toFloat()
        private const val SQUIRCLE_EXPONENT = 2f / 4.2f
    }

    private val path = Path()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    var shapeType: Int = SHAPE_WAVY_CIRCLE
        set(value) {
            if (field != value) {
                field = value
                rebuildPath()
                invalidate()
            }
        }

    var shapeColor: Int = ContextCompat.getColor(context, R.color.pixel_surface_container)
        set(value) {
            field = value
            paint.color = value
            invalidate()
        }

    init {
        if (attrs != null) {
            val typedArray = context.obtainStyledAttributes(attrs, R.styleable.PixelShapeView)
            try {
                shapeType = typedArray.getInt(
                    R.styleable.PixelShapeView_pixelShape,
                    SHAPE_WAVY_CIRCLE
                )
                shapeColor = typedArray.getColor(
                    R.styleable.PixelShapeView_pixelShapeColor,
                    ContextCompat.getColor(context, R.color.pixel_surface_container)
                )
            } finally {
                typedArray.recycle()
            }
        } else {
            paint.color = shapeColor
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        rebuildPath()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!path.isEmpty) {
            canvas.drawPath(path, paint)
        }
    }

    private fun rebuildPath() {
        path.reset()
        if (width <= 0 || height <= 0) return

        val halfW = (width - paddingLeft - paddingRight) / 2f
        val halfH = (height - paddingTop - paddingBottom) / 2f
        val cx = paddingLeft + halfW
        val cy = paddingTop + halfH

        val maxFactor = when (shapeType) {
            SHAPE_WAVY_CIRCLE -> 1.055f
            SHAPE_CLOVER -> 0.96f
            SHAPE_PEBBLE -> 1.08f
            SHAPE_SQUIRCLE -> 1.0f
            else -> 1.055f
        }
        val rx = halfW / maxFactor
        val ry = halfH / maxFactor

        for (i in 0..PATH_STEPS) {
            val theta = (i.toFloat() / PATH_STEPS) * TWO_PI
            val cosTheta = cos(theta)
            val sinTheta = sin(theta)

            val (x, y) = if (shapeType == SHAPE_SQUIRCLE) {
                val sx = cx + rx * sign(cosTheta) * abs(cosTheta).pow(SQUIRCLE_EXPONENT)
                val sy = cy + ry * sign(sinTheta) * abs(sinTheta).pow(SQUIRCLE_EXPONENT)
                sx to sy
            } else {
                val scale = when (shapeType) {
                    SHAPE_WAVY_CIRCLE -> 1f + 0.055f * cos(12f * theta)
                    SHAPE_CLOVER -> 1f - 0.11f * cos(4f * theta)
                    SHAPE_PEBBLE -> 1f + 0.05f * cos(3f * theta) + 0.03f * sin(2f * theta)
                    else -> 1f
                }
                (cx + rx * scale * cosTheta) to (cy + ry * scale * sinTheta)
            }

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()
    }
}
