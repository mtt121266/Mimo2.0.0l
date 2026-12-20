package com.mimo.assistant

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import kotlin.math.min

class OrbView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var pulse = 1f
    private var rotation = 0f

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        ValueAnimator.ofFloat(0.90f, 1.08f).apply {
            duration = 1700
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                pulse = it.animatedValue as Float
                rotation += 1.2f
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val base = min(width, height) * 0.27f * pulse

        paint.shader = RadialGradient(
            cx, cy, base * 2.0f,
            intArrayOf(0x55A9F7FF, 0x334A6BFF, 0x228F45FF, 0x00070916),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, base * 2f, paint)

        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = 0x8879CFFF.toInt()
        canvas.save()
        canvas.rotate(rotation, cx, cy)
        canvas.drawOval(cx - base * 1.55f, cy - base * 0.62f,
            cx + base * 1.55f, cy + base * 0.62f, paint)
        canvas.rotate(65f, cx, cy)
        paint.color = 0x778E72FF.toInt()
        canvas.drawOval(cx - base * 1.55f, cy - base * 0.62f,
            cx + base * 1.55f, cy + base * 0.62f, paint)
        canvas.restore()

        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(
            cx - base * 0.25f, cy - base * 0.3f, base * 1.35f,
            intArrayOf(0xFFE7FFFF.toInt(), 0xFF66C9FF.toInt(), 0xFF435CFF.toInt(), 0xFF8C35D8.toInt()),
            floatArrayOf(0f, 0.35f, 0.72f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, base, paint)
        paint.shader = null
    }
}
