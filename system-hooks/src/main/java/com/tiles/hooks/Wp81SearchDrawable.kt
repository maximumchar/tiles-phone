package com.tiles.hooks

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * Pure Android Canvas drawable for the thin WP 8.1 Search magnifying glass.
 */
class Wp81SearchDrawable(color: Int, private val sizePx: Int = 72) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.SQUARE
        strokeJoin = Paint.Join.MITER
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val s = minOf(b.width(), b.height()).toFloat()
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        paint.strokeWidth = (s * 0.085f).coerceAtLeast(3f)

        val r = s * 0.21f
        val lensCx = cx - s * 0.06f
        val lensCy = cy - s * 0.06f
        canvas.drawCircle(lensCx, lensCy, r, paint)

        val d = r * 0.72f
        canvas.drawLine(
            lensCx + d,
            lensCy + d,
            cx + s * 0.28f,
            cy + s * 0.28f,
            paint,
        )
    }

    override fun getIntrinsicWidth(): Int = sizePx

    override fun getIntrinsicHeight(): Int = sizePx

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
