package com.tiles.design

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Windows Phone 8.1 motion constants & easing equations.
 * Constants verified against real Lumia 820 (60 fps) and WP 8.1 (30 fps) captures
 * and UIXMobile / uixrender.dll notes documented in docs/DESIGN_SPEC.md §5.
 */
object WpMotion {
    // Single perspective projection [S]
    const val FOV_DEG = 34f

    // Press tilt [S]
    const val TILT_DEG = 14f
    const val TILT_LIFT_UNITS = 40f
    const val PRESS_SINK = 0.045f
    const val MAGNET_SINK = 0.12f
    const val TILT_IN_MS = 75
    const val TILT_OUT_MS = 200
    const val TILT_OUT_LOG_WEIGHT = 10f

    // Signature Start tile-position-aware launch & exit [S]
    const val TILE_OUT_DEG = 88f
    const val TILE_OUT_DEPTH = 0.09f
    const val TILE_OUT_LIFE_MS = 180f
    const val TILE_OUT_SWEEP_L = 0.047f
    const val TILE_OUT_SWEEP_R = 0.098f
    const val TILE_TAPPED_WAIT_MS = 80f
    const val TILE_TAPPED_LIFE_MS = 180f * (55f / 85f) // ~116.5 ms
    const val TILE_IN_DEG = 69.8f
    const val TILE_IN_DEPTH = 0.182f
    const val TILE_ROW_MS = 50f
    const val TILE_LEFT_MS = 51f
    const val TILE_SMALL_EARLY_MS = 33f
    const val TILE_LAST_LATE_MS = 70f
    const val TILE_JITTER_MS = 6f
    const val TILE_JITTER_SPEED = 0.05f
    const val TILE_JITTER_TRAVEL = 0.15f

    // Gap and app turnstile [S: ztOS]
    const val TURN_GAP_MS = 120f
    const val BACK_GAP_MS = 110f
    const val APP_IN_MS = 320f
    const val APP_OUT_MS = 230f
    const val TURN_OUT_DEG = 80f
    const val TURN_IN_DEG = 80f

    // In-app row turnstile [S: UIXMobile TurnstileForwardOut]
    const val ROW_OUT_MS = 128
    const val ROW_IN_MS = 180
    const val ROW_STAGGER_MS = 33
    const val ROW_TURN_OUT_DEG = 50f
    const val ROW_TURN_IN_DEG = 80f
    const val ROW_GAP_MS = 120

    // Chrome [S]
    const val SHADE_MS = 260
    const val TOAST_IN_MS = 300
    const val TOAST_OUT_MS = 199

    /**
     * Windows Phone uixrender.dll exponential/logarithmic curve:
     * g(t, b) = (b^t - 1) / (b - 1), linear when b == 1.
     */
    fun wpG(t: Float, b: Float): Float {
        val u = t.coerceIn(0f, 1f)
        if (b == 1f) return u
        return (b.pow(u) - 1f) / (b - 1f)
    }

    /** Decelerating curve (Log(10) lifts a pressed tile back up). */
    fun wpLog(t: Float, weight: Float = TILT_OUT_LOG_WEIGHT): Float = wpG(t, 1f / weight)

    /** Accelerating curve (Exp(w) swings a tile outward). */
    fun wpExp(t: Float, weight: Float = 5f): Float = wpG(t, weight)

    /** Normalized exponential ease-out: (1 - 2^(-10*t)) / (1 - 1/1024). */
    fun expEaseOut(t: Float): Float {
        val u = t.coerceIn(0f, 1f)
        return (1f - 2f.pow(-10f * u)) / (1f - 1f / 1024f)
    }

    /** Reversed exponential ease-out (ease-in). */
    fun expEaseIn(t: Float): Float {
        val u = t.coerceIn(0f, 1f)
        return 1f - expEaseOut(1f - u)
    }

    /** Back-ease-out for live-tile flip rock-back. */
    fun backEaseOut(t: Float, overshoot: Float = 0.06f): Float {
        val u = t.coerceIn(0f, 1f) - 1f
        val c1 = 1.70158f * overshoot / 0.1f
        val c3 = c1 + 1f
        return 1f + c3 * u * u * u + c1 * u * u
    }

    /** Cubic bezier solver matching LAUNCH_BEZIER (0.2, 0.0, 0.0, 1.0). */
    fun launchBezier(t: Float): Float = cubicBezier(t, 0.2f, 0f, 0f, 1f)

    fun cubicBezier(t: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val targetX = t.coerceIn(0f, 1f)
        var lo = 0f
        var hi = 1f
        var u = targetX
        repeat(10) {
            val x = sampleCubic(u, x1, x2)
            if (abs(x - targetX) < 1e-4f) return sampleCubic(u, y1, y2)
            if (x < targetX) lo = u else hi = u
            u = 0.5f * (lo + hi)
        }
        return sampleCubic(u, y1, y2)
    }

    private fun sampleCubic(u: Float, p1: Float, p2: Float): Float {
        val inv = 1f - u
        return 3f * inv * inv * u * p1 + 3f * inv * u * u * p2 + u * u * u
    }

    /**
     * Computes deterministic organic jitter in [-1, 1] from a tile index & seed.
     */
    fun tileJitter(idHash: Int, salt: Int = 17): Float {
        val mixed = ((idHash * 1103515245 + salt * 12345) ushr 16) and 0x7FFF
        return (mixed / 16383.5f) - 1f
    }

    /**
     * Computes each tile's departure delay (ms) on launch:
     * - Bottom rows leave first (50 ms/row)
     * - Right neighbor leaves before left neighbor (51 ms)
     * - Small tiles lead by 33 ms
     * - Top-left anchor tile leaves slightly later (70 ms)
     * - Tapped tile lingers alone at the end (80 ms after all other tiles start leaving)
     */
    fun computeTileExitDelayMs(
        row: Int,
        col: Int,
        isSmall: Boolean,
        isTopLeft: Boolean,
        isTapped: Boolean,
        maxRow: Int,
        maxCol: Int,
        lastNonTappedStartMs: Float,
        idHash: Int,
    ): Float {
        if (isTapped) {
            return lastNonTappedStartMs + TILE_TAPPED_WAIT_MS
        }
        val rowOrder = max(0, maxRow - row) * TILE_ROW_MS
        val colOrder = max(0, maxCol - col) * TILE_LEFT_MS * 0.45f
        val smallBias = if (isSmall) -TILE_SMALL_EARLY_MS else 0f
        val topLeftHold = if (isTopLeft) TILE_LAST_LATE_MS else 0f
        val jitter = tileJitter(idHash, salt = 31) * TILE_JITTER_MS
        return max(0f, rowOrder + colOrder + smallBias + topLeftHold + jitter)
    }

    /**
     * Converts a 2D touch offset inside a tile (normalized -1..1 from center)
     * into X/Y tilt rotations (degrees) plus press sink fraction.
     */
    fun computeTilt(normX: Float, normY: Float): Triple<Float, Float, Float> {
        val nx = normX.coerceIn(-1f, 1f)
        val ny = normY.coerceIn(-1f, 1f)
        val dist = sqrt(nx * nx + ny * ny).coerceAtMost(1f)
        val rotY = nx * TILT_DEG
        val rotX = -ny * TILT_DEG
        val sink = PRESS_SINK + (1f - dist) * (MAGNET_SINK - PRESS_SINK) * 0.45f
        return Triple(rotX, rotY, sink)
    }

    /**
     * Exact perspective camera distance matching vertical FOV = 34 deg in Compose graphicsLayer.
     * In Android View/RenderNode/Compose, distance in px = cameraDistance * density * 72.
     * At 1080×2400 (density 2.625), eyePx = 1200 / tan(17 deg) = ~3925 px => cameraDistance ~= 20.8f.
     * Always pass FULL viewportHeightPx (not an individual tile's height!) to avoid fisheye warp.
     */
    fun cameraDistanceDp(viewportHeightPx: Float, density: Float): Float {
        val safeHeight = viewportHeightPx.coerceAtLeast(1600f)
        val halfHeight = safeHeight * 0.5f
        val tanHalf = kotlin.math.tan(Math.toRadians((FOV_DEG * 0.5).toDouble())).toFloat()
        val eyePx = halfHeight / tanHalf
        return max(18f, eyePx / (density.coerceAtLeast(1f) * 72f))
    }

    /** Normalize raw touch offset to (-1..1) relative to box center. */
    fun normalizeTouch(point: Offset, width: Float, height: Float): Pair<Float, Float> {
        if (width <= 0f || height <= 0f) return 0f to 0f
        val nx = ((point.x / width) * 2f - 1f).coerceIn(-1f, 1f)
        val ny = ((point.y / height) * 2f - 1f).coerceIn(-1f, 1f)
        return nx to ny
    }
}
