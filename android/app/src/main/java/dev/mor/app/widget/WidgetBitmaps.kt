package dev.mor.app.widget

import android.content.Context
import android.graphics.*
import kotlin.math.min

/** Dial bitmap for W3 (spec 03 §2): 48 dp square, 6 dp stroke, round cap, from 12 o'clock clockwise. */
object WidgetBitmaps {
    fun dial(
        ctx: Context,
        fraction: Float,
        arc: Int,
        track: Int,
        sizeDp: Float = 48f,
        strokeDp: Float = 6f,
    ): Bitmap {
        val d = ctx.resources.displayMetrics.density
        val px = (sizeDp * d).toInt()
        val sw = strokeDp * d
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val r = RectF(sw / 2, sw / 2, px - sw / 2, px - sw / 2)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = sw
            strokeCap = Paint.Cap.ROUND
        }
        p.color = track
        c.drawArc(r, 0f, 360f, false, p)
        val f = min(1f, fraction.coerceAtLeast(0f))
        if (f > 0f) {
            p.color = arc
            c.drawArc(r, -90f, 360f * f, false, p)
        }
        return bmp
    }

    /** EXPANDED water row: n glasses of 18x25 dp, gap 6 dp, trapezoid 15% inset, fill 86%. */
    fun glasses(ctx: Context, filled: Int, goal: Int, empty: Int, rim: Int): Bitmap {
        val g = goal.coerceIn(1, 12)
        val filledCount = filled.coerceIn(0, g)
        val d = ctx.resources.displayMetrics.density
        val gw = 18 * d
        val gh = 25 * d
        val gap = 6 * d
        val bmp = Bitmap.createBitmap(((gw + gap) * g - gap).toInt(), gh.toInt(), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(g) { i ->
            val x = i * (gw + gap)
            val path = Path().apply {
                moveTo(x, 0f)
                lineTo(x + gw, 0f)
                lineTo(x + gw * .85f, gh)
                lineTo(x + gw * .15f, gh)
                close()
            }
            c.save()
            c.clipPath(path)
            p.shader = null
            p.color = empty
            c.drawRect(x, 0f, x + gw, gh, p)
            if (i < filledCount) {
                p.shader = LinearGradient(
                    0f, gh * .14f, 0f, gh,
                    Color.parseColor("#78BBD2"),
                    Color.parseColor("#3F8DA9"),
                    Shader.TileMode.CLAMP,
                )
                c.drawRect(x, gh * .14f, x + gw, gh, p)
            }
            p.shader = null
            p.color = rim
            c.drawRect(x, 0f, x + gw, 3 * d, p)
            c.restore()
        }
        return bmp
    }
}
