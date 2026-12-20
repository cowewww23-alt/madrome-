package com.my.browser

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Падающие/летящие частицы. mode: 0 нет, 1 снег, 2 дождь, 3 сакура, 4 пузыри, 5 звёзды, 6 искры */
class ParticleView(c: Context) : View(c) {
    private var mode = 0
    private var n = 0
    private var speed = 1f
    private var size = 1f
    private var wind = 0f
    private var col = Color.WHITE
    private val d = resources.displayMetrics.density
    private val rnd = java.util.Random()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private var px = FloatArray(0)
    private var py = FloatArray(0)
    private var pr = FloatArray(0)
    private var pp = FloatArray(0)
    private var pv = FloatArray(0)
    private var last = 0L

    fun configure(mode: Int, count: Int, speed: Float, size: Float, wind: Float, color: Int) {
        this.mode = mode
        this.speed = speed
        this.size = size
        this.wind = wind
        this.col = color or 0xFF000000.toInt()
        if (count != n) {
            n = count
            px = FloatArray(n); py = FloatArray(n); pr = FloatArray(n); pp = FloatArray(n); pv = FloatArray(n)
            for (i in 0 until n) seed(i, true, true)
        }
        last = 0L
        invalidate()
    }

    private fun seed(i: Int, anywhere: Boolean, fromTop: Boolean) {
        val w = maxOf(width, 1).toFloat()
        val h = maxOf(height, 1).toFloat()
        px[i] = rnd.nextFloat() * w
        py[i] = if (anywhere) rnd.nextFloat() * h else if (fromTop) -20f * d else h + 20f * d + rnd.nextFloat() * 40f * d
        pr[i] = 0.5f + rnd.nextFloat()
        pv[i] = 0.6f + rnd.nextFloat() * 0.8f
        pp[i] = rnd.nextFloat() * 6.28f
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        for (i in 0 until n) seed(i, true, true)
    }

    override fun onDraw(c: Canvas) {
        if (mode == 0 || n == 0 || width == 0) return
        val now = System.nanoTime()
        val dt = if (last == 0L) 0.016f else minOf((now - last) / 1e9f, 0.05f)
        last = now
        val w = width.toFloat()
        val h = height.toFloat()
        paint.color = col
        for (i in 0 until n) {
            pp[i] += dt * (0.6f + pv[i]) * speed
            val s = d * size * pr[i]
            when (mode) {
                1 -> {
                    py[i] += (35f + 25f * pr[i]) * d * speed * pv[i] * dt
                    px[i] += (sin(pp[i]) * 18f * d + wind * 60f * d) * dt
                    paint.style = Paint.Style.FILL
                    paint.alpha = 210
                    c.drawCircle(px[i], py[i], 2.2f * s, paint)
                    if (py[i] > h + 10f) seed(i, false, true)
                }
                2 -> {
                    val v = 900f * d * speed * pv[i]
                    val vx = wind * 220f * d
                    py[i] += v * dt
                    px[i] += vx * dt
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 1.3f * d * size
                    paint.alpha = 140
                    c.drawLine(px[i], py[i], px[i] - vx * 0.03f, py[i] - v * 0.03f, paint)
                    if (py[i] > h + 20f) seed(i, false, true)
                }
                3 -> {
                    py[i] += (45f + 20f * pr[i]) * d * speed * pv[i] * dt
                    px[i] += (sin(pp[i]) * 30f * d + wind * 70f * d) * dt
                    paint.style = Paint.Style.FILL
                    paint.alpha = 225
                    c.save()
                    c.translate(px[i], py[i])
                    c.rotate(pp[i] * 57f)
                    c.scale(1f, 0.55f + 0.45f * cos(pp[i] * 1.3f))
                    rect.set(-6f * s, -3.5f * s, 6f * s, 3.5f * s)
                    c.drawOval(rect, paint)
                    c.restore()
                    if (py[i] > h + 20f) seed(i, false, true)
                }
                4 -> {
                    py[i] -= (40f + 30f * pr[i]) * d * speed * pv[i] * dt
                    px[i] += (sin(pp[i]) * 14f * d + wind * 50f * d) * dt
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 1.2f * d
                    paint.alpha = 170
                    c.drawCircle(px[i], py[i], 6f * s, paint)
                    paint.style = Paint.Style.FILL
                    paint.alpha = 90
                    c.drawCircle(px[i] - 2f * s, py[i] - 2f * s, 1.5f * s, paint)
                    if (py[i] < -20f) seed(i, false, false)
                }
                5 -> {
                    val a = (sin(pp[i] * 2f) + 1f) / 2f
                    px[i] += wind * 10f * d * dt
                    paint.style = Paint.Style.FILL
                    paint.alpha = (40 + 215 * a).toInt()
                    c.drawCircle(px[i], py[i], 1.6f * s * (0.6f + a * 0.6f), paint)
                }
                else -> {
                    py[i] -= (60f + 50f * pr[i]) * d * speed * pv[i] * dt
                    px[i] += (sin(pp[i] * 2f) * 20f * d + wind * 60f * d) * dt
                    val life = (py[i] / h).coerceIn(0f, 1f)
                    paint.style = Paint.Style.FILL
                    paint.alpha = (255 * life).toInt()
                    c.drawCircle(px[i], py[i], 2f * s * (0.4f + life), paint)
                    if (py[i] < -10f) seed(i, false, false)
                }
            }
            if (px[i] < -30f) px[i] = w + 30f else if (px[i] > w + 30f) px[i] = -30f
        }
        postInvalidateOnAnimation()
    }
}
