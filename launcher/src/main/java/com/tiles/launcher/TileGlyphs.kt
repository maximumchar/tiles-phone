package com.tiles.launcher

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Original minimal geometric white glyphs (no Microsoft icons or assets).
 */
@Composable
fun OriginalTileGlyph(
    glyph: TileGlyph,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = minOf(w, h)
        val stroke = (s * 0.08f).coerceAtLeast(2f)
        val cx = w * 0.5f
        val cy = h * 0.5f

        when (glyph) {
            TileGlyph.PHONE -> drawPhone(cx, cy, s, color, stroke)
            TileGlyph.MESSAGING -> drawMessaging(cx, cy, s, color, stroke)
            TileGlyph.BROWSER -> drawGlobe(cx, cy, s, color, stroke)
            TileGlyph.MAIL -> drawMail(cx, cy, s, color, stroke)
            TileGlyph.PEOPLE -> drawPeople(cx, cy, s, color, stroke)
            TileGlyph.PHOTOS -> drawPhotos(cx, cy, s, color, stroke)
            TileGlyph.CALENDAR -> drawCalendar(cx, cy, s, color, stroke)
            TileGlyph.CAMERA -> drawCamera(cx, cy, s, color, stroke)
            TileGlyph.MUSIC -> drawMusic(cx, cy, s, color, stroke)
            TileGlyph.SETTINGS -> drawSettings(cx, cy, s, color, stroke)
            TileGlyph.CLOCK -> drawClock(cx, cy, s, color, stroke)
            TileGlyph.STORE -> drawBag(cx, cy, s, color, stroke)
            TileGlyph.MAPS -> drawPin(cx, cy, s, color, stroke)
            TileGlyph.NOTES -> drawNotes(cx, cy, s, color, stroke)
            TileGlyph.CALCULATOR -> drawCalculator(cx, cy, s, color, stroke)
            TileGlyph.FILES -> drawFolder(cx, cy, s, color, stroke)
        }
    }
}

private fun DrawScope.drawPhone(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val p = Path().apply {
        moveTo(cx - s * 0.28f, cy - s * 0.28f)
        lineTo(cx - s * 0.14f, cy - s * 0.14f)
        lineTo(cx - s * 0.22f, cy - s * 0.04f)
        lineTo(cx + s * 0.04f, cy + s * 0.22f)
        lineTo(cx + s * 0.14f, cy + s * 0.14f)
        lineTo(cx + s * 0.28f, cy + s * 0.28f)
        lineTo(cx + s * 0.18f, cy + s * 0.36f)
        quadraticTo(cx - s * 0.06f, cy + s * 0.28f, cx - s * 0.28f, cy + s * 0.06f)
        quadraticTo(cx - s * 0.38f, cy - s * 0.14f, cx - s * 0.28f, cy - s * 0.28f)
        close()
    }
    drawPath(p, color = c)
}

private fun DrawScope.drawMessaging(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val p = Path().apply {
        moveTo(cx - s * 0.34f, cy - s * 0.26f)
        lineTo(cx + s * 0.34f, cy - s * 0.26f)
        lineTo(cx + s * 0.34f, cy + s * 0.16f)
        lineTo(cx - s * 0.06f, cy + s * 0.16f)
        lineTo(cx - s * 0.24f, cy + s * 0.34f)
        lineTo(cx - s * 0.24f, cy + s * 0.16f)
        lineTo(cx - s * 0.34f, cy + s * 0.16f)
        close()
    }
    drawPath(p, color = c)
    // Two minimal horizontal lines inside bubble
    drawRect(color = Color.Transparent, topLeft = Offset(cx - s * 0.2f, cy - s * 0.1f), size = Size(s * 0.4f, st))
}

private fun DrawScope.drawGlobe(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val r = s * 0.34f
    drawCircle(c, radius = r, center = Offset(cx, cy), style = Stroke(st))
    drawOval(c, topLeft = Offset(cx - r * 0.45f, cy - r), size = Size(r * 0.9f, r * 2f), style = Stroke(st * 0.85f))
    drawLine(c, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = st * 0.85f)
}

private fun DrawScope.drawMail(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.72f
    val h = s * 0.48f
    drawRect(c, Offset(cx - w / 2, cy - h / 2), Size(w, h), style = Stroke(st))
    val p = Path().apply {
        moveTo(cx - w / 2, cy - h / 2)
        lineTo(cx, cy + h * 0.1f)
        lineTo(cx + w / 2, cy - h / 2)
    }
    drawPath(p, c, style = Stroke(st, cap = StrokeCap.Square, join = StrokeJoin.Miter))
}

private fun DrawScope.drawPeople(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    drawCircle(c, radius = s * 0.14f, center = Offset(cx - s * 0.12f, cy - s * 0.16f))
    drawArc(
        color = c,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - s * 0.36f, cy + s * 0.02f),
        size = Size(s * 0.48f, s * 0.44f),
    )
    drawCircle(c.copy(alpha = 0.78f), radius = s * 0.11f, center = Offset(cx + s * 0.2f, cy - s * 0.12f))
    drawArc(
        color = c.copy(alpha = 0.78f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx + s * 0.04f, cy + s * 0.04f),
        size = Size(s * 0.34f, s * 0.34f),
    )
}

private fun DrawScope.drawPhotos(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.7f
    val h = s * 0.54f
    drawRect(c, Offset(cx - w / 2, cy - h / 2), Size(w, h), style = Stroke(st))
    drawCircle(c, s * 0.07f, Offset(cx - w * 0.22f, cy - h * 0.15f))
    val mountain = Path().apply {
        moveTo(cx - w * 0.42f, cy + h * 0.38f)
        lineTo(cx - w * 0.08f, cy - h * 0.02f)
        lineTo(cx + w * 0.1f, cy + h * 0.18f)
        lineTo(cx + w * 0.24f, cy + h * 0.04f)
        lineTo(cx + w * 0.42f, cy + h * 0.38f)
        close()
    }
    drawPath(mountain, c)
}

private fun DrawScope.drawCalendar(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.68f
    val h = s * 0.62f
    drawRect(c, Offset(cx - w / 2, cy - h / 2 + s * 0.04f), Size(w, h), style = Stroke(st))
    drawRect(c, Offset(cx - w / 2, cy - h / 2 + s * 0.04f), Size(w, h * 0.26f))
    drawLine(c, Offset(cx - w * 0.24f, cy - h / 2 - s * 0.06f), Offset(cx - w * 0.24f, cy - h / 2 + s * 0.1f), st)
    drawLine(c, Offset(cx + w * 0.24f, cy - h / 2 - s * 0.06f), Offset(cx + w * 0.24f, cy - h / 2 + s * 0.1f), st)
}

private fun DrawScope.drawCamera(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.72f
    val h = s * 0.48f
    drawRect(c, Offset(cx - w / 2, cy - h / 2 + s * 0.05f), Size(w, h), style = Stroke(st))
    drawRect(c, Offset(cx - s * 0.12f, cy - h / 2 - s * 0.06f), Size(s * 0.24f, s * 0.12f))
    drawCircle(c, s * 0.13f, Offset(cx, cy + s * 0.05f), style = Stroke(st))
}

private fun DrawScope.drawMusic(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    drawLine(c, Offset(cx - s * 0.12f, cy + s * 0.2f), Offset(cx - s * 0.12f, cy - s * 0.28f), st)
    drawLine(c, Offset(cx + s * 0.24f, cy + s * 0.14f), Offset(cx + s * 0.24f, cy - s * 0.34f), st)
    drawLine(c, Offset(cx - s * 0.12f, cy - s * 0.28f), Offset(cx + s * 0.24f, cy - s * 0.34f), st * 1.4f)
    drawCircle(c, s * 0.1f, Offset(cx - s * 0.2f, cy + s * 0.22f))
    drawCircle(c, s * 0.1f, Offset(cx + s * 0.16f, cy + s * 0.16f))
}

private fun DrawScope.drawSettings(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    drawCircle(c, s * 0.22f, Offset(cx, cy), style = Stroke(st * 1.25f))
    val tooth = s * 0.1f
    val outer = s * 0.34f
    for (i in 0 until 8) {
        val ang = Math.toRadians(i * 45.0)
        val x1 = cx + (kotlin.math.cos(ang) * (outer - tooth)).toFloat()
        val y1 = cy + (kotlin.math.sin(ang) * (outer - tooth)).toFloat()
        val x2 = cx + (kotlin.math.cos(ang) * outer).toFloat()
        val y2 = cy + (kotlin.math.sin(ang) * outer).toFloat()
        drawLine(c, Offset(x1, y1), Offset(x2, y2), strokeWidth = st * 1.35f, cap = StrokeCap.Square)
    }
}

private fun DrawScope.drawClock(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val r = s * 0.33f
    drawCircle(c, r, Offset(cx, cy), style = Stroke(st))
    drawLine(c, Offset(cx, cy), Offset(cx, cy - r * 0.58f), st)
    drawLine(c, Offset(cx, cy), Offset(cx + r * 0.44f, cy + r * 0.2f), st)
}

private fun DrawScope.drawBag(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.58f
    val h = s * 0.5f
    drawRect(c, Offset(cx - w / 2, cy - h / 2 + s * 0.08f), Size(w, h), style = Stroke(st))
    drawArc(
        color = c,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.26f, cy - h / 2 - s * 0.1f),
        size = Size(w * 0.52f, s * 0.36f),
        style = Stroke(st),
    )
}

private fun DrawScope.drawPin(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val r = s * 0.22f
    drawCircle(c, r, Offset(cx, cy - s * 0.08f), style = Stroke(st))
    val tip = Path().apply {
        moveTo(cx - r * 0.72f, cy + r * 0.2f)
        lineTo(cx, cy + s * 0.36f)
        lineTo(cx + r * 0.72f, cy + r * 0.2f)
    }
    drawPath(tip, c, style = Stroke(st))
    drawCircle(c, s * 0.07f, Offset(cx, cy - s * 0.08f))
}

private fun DrawScope.drawNotes(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.56f
    val h = s * 0.68f
    drawRect(c, Offset(cx - w / 2, cy - h / 2), Size(w, h), style = Stroke(st))
    for (i in -1..1) {
        val y = cy + i * s * 0.14f
        drawLine(c, Offset(cx - w * 0.3f, y), Offset(cx + w * 0.3f, y), st * 0.85f)
    }
}

private fun DrawScope.drawCalculator(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.56f
    val h = s * 0.68f
    drawRect(c, Offset(cx - w / 2, cy - h / 2), Size(w, h), style = Stroke(st))
    drawRect(c, Offset(cx - w * 0.32f, cy - h * 0.34f), Size(w * 0.64f, h * 0.2f))
    val dot = s * 0.09f
    for (r in 0..1) {
        for (col in 0..2) {
            drawRect(
                c,
                Offset(cx - w * 0.3f + col * s * 0.14f, cy + r * s * 0.14f),
                Size(dot, dot),
            )
        }
    }
}

private fun DrawScope.drawFolder(cx: Float, cy: Float, s: Float, c: Color, st: Float) {
    val w = s * 0.7f
    val h = s * 0.5f
    val p = Path().apply {
        moveTo(cx - w / 2, cy - h / 2)
        lineTo(cx - w * 0.12f, cy - h / 2)
        lineTo(cx, cy - h * 0.32f)
        lineTo(cx + w / 2, cy - h * 0.32f)
        lineTo(cx + w / 2, cy + h / 2)
        lineTo(cx - w / 2, cy + h / 2)
        close()
    }
    drawPath(p, c, style = Stroke(st))
}

/**
 * Official-style Windows Phone 8.1 perspective four-pane Start emblem.
 * Explicitly approved by the human for private-use-only builds (2026-12-21; see docs/DECISIONS.md).
 */
@Composable
fun OriginalStartGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val s = minOf(size.width, size.height)
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f

        val leftX = cx - s * 0.38f
        val midX = cx - s * 0.05f
        val gap = s * 0.06f
        val rightMidX = midX + gap
        val rightX = cx + s * 0.38f

        // Perspective top/bottom slope matching WP 8.1 Start button silhouette
        val topLeftY = cy - s * 0.24f
        val topRightY = cy - s * 0.36f
        val topMidY = (topLeftY + topRightY) * 0.5f - s * 0.005f
        val botLeftY = cy + s * 0.24f
        val botRightY = cy + s * 0.36f
        val botMidY = (botLeftY + botRightY) * 0.5f + s * 0.005f

        val hGapHalf = s * 0.03f

        // Top-left pane
        val tl = Path().apply {
            moveTo(leftX, topLeftY)
            lineTo(midX, topMidY)
            lineTo(midX, cy - hGapHalf)
            lineTo(leftX, cy - hGapHalf)
            close()
        }
        // Bottom-left pane
        val bl = Path().apply {
            moveTo(leftX, cy + hGapHalf)
            lineTo(midX, cy + hGapHalf)
            lineTo(midX, botMidY)
            lineTo(leftX, botLeftY)
            close()
        }
        // Top-right pane
        val tr = Path().apply {
            moveTo(rightMidX, topMidY - s * 0.01f)
            lineTo(rightX, topRightY)
            lineTo(rightX, cy - hGapHalf)
            lineTo(rightMidX, cy - hGapHalf)
            close()
        }
        // Bottom-right pane
        val br = Path().apply {
            moveTo(rightMidX, cy + hGapHalf)
            lineTo(rightX, cy + hGapHalf)
            lineTo(rightX, botRightY)
            lineTo(rightMidX, botMidY + s * 0.01f)
            close()
        }
        drawPath(tl, color)
        drawPath(bl, color)
        drawPath(tr, color)
        drawPath(br, color)
    }
}
