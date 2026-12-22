package com.tiles.hooks

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable

/**
 * Pure Android Canvas drawable for the WP 8.1 perspective four-pane Start button.
 * Approved by human for private-use-only builds (see docs/DECISIONS.md).
 */
class Wp81StartDrawable(color: Int, private val sizePx: Int = 72) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val s = minOf(b.width(), b.height()).toFloat()
        val cx = b.exactCenterX()
        val cy = b.exactCenterY()

        val leftX = cx - s * 0.34f
        val midX = cx - s * 0.045f
        val gap = s * 0.055f
        val rightMidX = midX + gap
        val rightX = cx + s * 0.34f

        val topLeftY = cy - s * 0.22f
        val topRightY = cy - s * 0.33f
        val topMidY = (topLeftY + topRightY) * 0.5f
        val botLeftY = cy + s * 0.22f
        val botRightY = cy + s * 0.33f
        val botMidY = (botLeftY + botRightY) * 0.5f
        val hGapHalf = s * 0.028f

        // TL
        path.reset()
        path.moveTo(leftX, topLeftY)
        path.lineTo(midX, topMidY)
        path.lineTo(midX, cy - hGapHalf)
        path.lineTo(leftX, cy - hGapHalf)
        path.close()
        canvas.drawPath(path, paint)

        // BL
        path.reset()
        path.moveTo(leftX, cy + hGapHalf)
        path.lineTo(midX, cy + hGapHalf)
        path.lineTo(midX, botMidY)
        path.lineTo(leftX, botLeftY)
        path.close()
        canvas.drawPath(path, paint)

        // TR
        path.reset()
        path.moveTo(rightMidX, topMidY - s * 0.01f)
        path.lineTo(rightX, topRightY)
        path.lineTo(rightX, cy - hGapHalf)
        path.lineTo(rightMidX, cy - hGapHalf)
        path.close()
        canvas.drawPath(path, paint)

        // BR
        path.reset()
        path.moveTo(rightMidX, cy + hGapHalf)
        path.lineTo(rightX, cy + hGapHalf)
        path.lineTo(rightX, botRightY)
        path.lineTo(rightMidX, botMidY + s * 0.01f)
        path.close()
        canvas.drawPath(path, paint)
    }

    override fun getIntrinsicWidth(): Int = sizePx

    override fun getIntrinsicHeight(): Int = sizePx

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}
