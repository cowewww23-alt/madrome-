package com.my.browser

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/** Идентификаторы векторных иконок */
object Ic {
    const val BACK = 0
    const val FWD = 1
    const val HOME = 2
    const val PLUS = 3
    const val TABS = 4
    const val RELOAD = 5
    const val CLOSE = 6
    const val SLIDERS = 7
    const val SEARCH = 8
    const val LOCK = 9
    const val PANEL = 10
    const val IMAGE = 11
    const val SPARK = 12
    const val GLOBE = 13
    const val DROP = 14
}

/** Иконка, нарисованная кодом в сетке 24x24 (тонкие скруглённые линии вместо символов-«эмодзи») */
class IconView(c: Context, var type: Int) : View(c) {
    var color = Color.WHITE
    var weight = 2f      // толщина линии в единицах сетки 24x24
    var glyph = 24       // размер значка в dp
    var label = ""       // число на иконке вкладок

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val path = Path()
    private val rf = RectF()

    override fun onDraw(cv: Canvas) {
        val sz = glyph * resources.displayMetrics.density
        cv.save()
        cv.translate((width - sz) / 2f, (height - sz) / 2f)
        cv.scale(sz / 24f, sz / 24f)
        p.color = color
        p.strokeWidth = weight
        p.style = Paint.Style.STROKE
        path.reset()
        when (type) {
            Ic.BACK -> { path.moveTo(15f, 5f); path.lineTo(8f, 12f); path.lineTo(15f, 19f); cv.drawPath(path, p) }
            Ic.FWD -> { path.moveTo(9f, 5f); path.lineTo(16f, 12f); path.lineTo(9f, 19f); cv.drawPath(path, p) }
            Ic.HOME -> {
                path.moveTo(3.5f, 11.5f); path.lineTo(12f, 4f); path.lineTo(20.5f, 11.5f)
                path.moveTo(6f, 10f); path.lineTo(6f, 20f); path.lineTo(10.5f, 20f); path.lineTo(10.5f, 15f)
                path.lineTo(13.5f, 15f); path.lineTo(13.5f, 20f); path.lineTo(18f, 20f); path.lineTo(18f, 10f)
                cv.drawPath(path, p)
            }
            Ic.PLUS -> { cv.drawLine(12f, 5f, 12f, 19f, p); cv.drawLine(5f, 12f, 19f, 12f, p) }
            Ic.TABS -> {
                rf.set(4f, 4.5f, 20f, 19.5f)
                cv.drawRoundRect(rf, 4.5f, 4.5f, p)
                if (label.isNotEmpty()) {
                    tp.color = color
                    tp.textSize = if (label.length > 1) 8.5f else 10f
                    cv.drawText(label, 12f, 12f + tp.textSize * 0.36f, tp)
                }
            }
            Ic.RELOAD -> {
                rf.set(5f, 5f, 19f, 19f)
                cv.drawArc(rf, -40f, 280f, false, p)
                val a = Math.toRadians(240.0)
                val ex = 12f + 7f * cos(a).toFloat()
                val ey = 12f + 7f * sin(a).toFloat()
                val tx = -sin(a).toFloat()
                val ty = cos(a).toFloat()
                val nx = cos(a).toFloat()
                val ny = sin(a).toFloat()
                path.moveTo(ex + tx * 3.4f, ey + ty * 3.4f)
                path.lineTo(ex + nx * 3f, ey + ny * 3f)
                path.lineTo(ex - nx * 3f, ey - ny * 3f)
                path.close()
                p.style = Paint.Style.FILL
                cv.drawPath(path, p)
            }
            Ic.CLOSE -> { cv.drawLine(6f, 6f, 18f, 18f, p); cv.drawLine(18f, 6f, 6f, 18f, p) }
            Ic.SLIDERS -> {
                cv.drawLine(4f, 7f, 12.8f, 7f, p); cv.drawLine(17.2f, 7f, 20f, 7f, p); cv.drawCircle(15f, 7f, 2.2f, p)
                cv.drawLine(4f, 12f, 6.8f, 12f, p); cv.drawLine(11.2f, 12f, 20f, 12f, p); cv.drawCircle(9f, 12f, 2.2f, p)
                cv.drawLine(4f, 17f, 13.8f, 17f, p); cv.drawLine(18.2f, 17f, 20f, 17f, p); cv.drawCircle(16f, 17f, 2.2f, p)
            }
            Ic.SEARCH -> { cv.drawCircle(11f, 11f, 6.2f, p); cv.drawLine(15.6f, 15.6f, 20f, 20f, p) }
            Ic.LOCK -> {
                rf.set(6f, 10.5f, 18f, 20f)
                cv.drawRoundRect(rf, 2.5f, 2.5f, p)
                rf.set(8.5f, 4.5f, 15.5f, 11.5f)
                path.moveTo(8.5f, 10.5f); path.lineTo(8.5f, 8f); path.arcTo(rf, 180f, 180f, false); path.lineTo(15.5f, 10.5f)
                cv.drawPath(path, p)
            }
            Ic.PANEL -> {
                rf.set(3.5f, 5f, 20.5f, 19f)
                cv.drawRoundRect(rf, 3f, 3f, p)
                cv.drawLine(3.5f, 9.5f, 20.5f, 9.5f, p)
            }
            Ic.IMAGE -> {
                rf.set(4f, 5f, 20f, 19f)
                cv.drawRoundRect(rf, 3f, 3f, p)
                cv.drawCircle(9f, 10f, 1.5f, p)
                path.moveTo(5f, 17.5f); path.lineTo(10f, 13.5f); path.lineTo(13.5f, 16.5f); path.lineTo(15.5f, 14.8f); path.lineTo(19.5f, 18.2f)
                cv.drawPath(path, p)
            }
            Ic.SPARK -> {
                path.moveTo(12f, 3f); path.quadTo(12f, 12f, 21f, 12f); path.quadTo(12f, 12f, 12f, 21f)
                path.quadTo(12f, 12f, 3f, 12f); path.quadTo(12f, 12f, 12f, 3f)
                cv.drawPath(path, p)
            }
            Ic.GLOBE -> {
                cv.drawCircle(12f, 12f, 8.5f, p)
                rf.set(8f, 3.5f, 16f, 20.5f)
                cv.drawOval(rf, p)
                cv.drawLine(3.5f, 12f, 20.5f, 12f, p)
            }
            Ic.DROP -> {
                rf.set(5.5f, 8f, 18.5f, 21f)
                path.moveTo(12f, 3.5f); path.cubicTo(12f, 3.5f, 5.5f, 10.5f, 5.5f, 14.5f)
                path.arcTo(rf, 180f, -180f, false)
                path.cubicTo(18.5f, 10.5f, 12f, 3.5f, 12f, 3.5f)
                cv.drawPath(path, p)
            }
        }
        cv.restore()
    }
}

/** Цветовой круг: оттенок — угол, насыщенность — расстояние от центра. Яркость задаёт setValue(). */
class ColorWheelView(c: Context, init: Int, private val onPick: (Int) -> Unit) : View(c) {
    private val hsv = FloatArray(3)
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val thumb = Paint(Paint.ANTI_ALIAS_FLAG)
    private var cx = 0f
    private var cy = 0f
    private var r = 0f
    private var sweep: SweepGradient? = null
    private var radial: RadialGradient? = null

    init { Color.colorToHSV(init or 0xFF000000.toInt(), hsv) }

    val value: Float get() = hsv[2]

    fun color(): Int = Color.HSVToColor(hsv) and 0xFFFFFF

    fun setColor(col: Int) {
        Color.colorToHSV(col or 0xFF000000.toInt(), hsv)
        invalidate()
    }

    fun setValue(v: Float) {
        hsv[2] = v.coerceIn(0f, 1f)
        invalidate()
        onPick(color())
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        cx = w / 2f
        cy = h / 2f
        r = min(w, h) / 2f - 12f * resources.displayMetrics.density
        val cols = IntArray(7) { Color.HSVToColor(floatArrayOf(it * 60f, 1f, 1f)) }
        sweep = SweepGradient(cx, cy, cols, null)
        radial = RadialGradient(cx, cy, r, Color.WHITE, 0x00FFFFFF, Shader.TileMode.CLAMP)
    }

    override fun onDraw(cv: Canvas) {
        if (r <= 0f) return
        paint.style = Paint.Style.FILL
        paint.shader = sweep
        cv.drawCircle(cx, cy, r, paint)
        paint.shader = radial
        cv.drawCircle(cx, cy, r, paint)
        paint.shader = null
        paint.color = Color.argb(((1f - hsv[2]) * 255).toInt(), 0, 0, 0)
        cv.drawCircle(cx, cy, r, paint)
        val d = resources.displayMetrics.density
        val a = Math.toRadians(hsv[0].toDouble())
        val tx = cx + (cos(a) * hsv[1] * r).toFloat()
        val ty = cy + (sin(a) * hsv[1] * r).toFloat()
        thumb.style = Paint.Style.FILL
        thumb.color = color() or 0xFF000000.toInt()
        cv.drawCircle(tx, ty, 11f * d, thumb)
        thumb.style = Paint.Style.STROKE
        thumb.strokeWidth = 3f * d
        thumb.color = Color.WHITE
        cv.drawCircle(tx, ty, 11f * d, thumb)
        thumb.strokeWidth = 1f * d
        thumb.color = 0x66000000
        cv.drawCircle(tx, ty, 13f * d, thumb)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        parent?.requestDisallowInterceptTouchEvent(true)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val dx = e.x - cx
                val dy = e.y - cy
                hsv[0] = ((Math.toDegrees(atan2(dy, dx).toDouble()) + 360.0) % 360.0).toFloat()
                hsv[1] = min(1f, hypot(dx, dy) / r)
                invalidate()
                onPick(color())
            }
        }
        return true
    }
}
