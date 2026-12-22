package com.tiles.hooks

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * Pure Android Canvas drawable for the thin WP 8.1 Back arrow (<-).
 */
class Wp81BackDrawable(color: Int, private val sizePx: Int = 72) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.SQUARE
        strokeJoin = Paint.Join.MITER
    }
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val s = minOf(b.width(), b.height()).toFloat()
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()
        paint.strokeWidth = (s * 0.085f).coerceAtLeast(3f)

        val left = cx - s * 0.28f
        val right = cx + s * 0.28f
        val wing = s * 0.24f

        canvas.drawLine(right, cy, left, cy, paint)
        path.reset()
        path.moveTo(left + wing, cy - wing)
        path.lineTo(left, cy)
        path.lineTo(left + wing, cy + wing)
        canvas.drawPath(path, paint)
    }

    override fun getIntrinsicWidth(): Int = sizePx

    override fun getIntrinsicHeight(): Int = sizePx

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
