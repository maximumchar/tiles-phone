package com.tiles.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Enforces WP 8.1 lowercase rule on page titles [S: docs/DESIGN_SPEC.md §3].
 */
@Composable
fun PageTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalTileTheme.current.foreground,
) {
    val scale = LocalWpScale.current
    Text(
        text = text.lowercase(Locale.getDefault()),
        color = color,
        fontFamily = SelawikSemilight,
        fontSize = scale.fontExtraExtraLarge,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        modifier = modifier,
    )
}

/**
 * Enforces WP 8.1 ALL UPPERCASE rule on section/app headers [S: docs/DESIGN_SPEC.md §3].
 */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalTileTheme.current.foreground,
) {
    val scale = LocalWpScale.current
    Text(
        text = text.uppercase(Locale.getDefault()),
        color = color,
        fontFamily = SelawikSemibold,
        fontSize = scale.fontSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        modifier = modifier,
    )
}

/**
 * WP 8.1 Toggle switch with explicit On/Off word next to the sharp rectangular box.
 */
@Composable
fun WpToggle(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = scale.wp(10f)),
    ) {
        Text(
            text = title,
            color = theme.foreground,
            fontFamily = SelawikLight,
            fontSize = scale.fontMediumLarge,
        )
        Spacer(modifier = Modifier.height(scale.wp(4f)))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (checked) "On" else "Off",
                color = theme.foreground,
                fontFamily = SelawikSemilight,
                fontSize = scale.fontNormal,
            )
            // Sharp zero-radius WP 8.1 toggle switch box [S: reference screenshots]
            Box(
                modifier = Modifier
                    .width(scale.wp(72f))
                    .height(scale.wp(28f))
                    .border(scale.wp(2f), theme.foreground)
                    .padding(scale.wp(3f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = if (checked) scale.wp(16f) else 0.dp)
                        .background(if (checked) theme.accent else Color.Transparent),
                )
                Box(
                    modifier = Modifier
                        .align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                        .width(scale.wp(14f))
                        .height(scale.wp(28f))
                        .background(theme.foreground),
                )
            }
        }
    }
}

/**
 * Dotted indeterminate WP 8.1 progress bar across the top of pages.
 */
@Composable
fun WpProgressDots(
    modifier: Modifier = Modifier,
    color: Color = LocalTileTheme.current.accent,
) {
    val transition = rememberInfiniteTransition(label = "wpDots")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wpDotsProgress",
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
    ) {
        val count = 5
        val dotSize = 4.dp.toPx()
        for (i in 0 until count) {
            val phase = (progress - i * 0.085f)
            if (phase in 0f..0.75f) {
                val n = phase / 0.75f
                val eased = if (n < 0.35f) {
                    val u = n / 0.35f
                    0.35f * WpMotion.expEaseOut(u)
                } else if (n < 0.65f) {
                    0.35f + (n - 0.35f) * 0.9f
                } else {
                    val u = (n - 0.65f) / 0.35f
                    0.62f + 0.38f * WpMotion.expEaseIn(u)
                }
                val x = eased * size.width
                val alpha = when {
                    n < 0.1f -> n / 0.1f
                    n > 0.9f -> (1f - n) / 0.1f
                    else -> 1f
                }
                drawRect(
                    color = color.copy(alpha = alpha.coerceIn(0f, 1f)),
                    topLeft = Offset(x, (size.height - dotSize) * 0.5f),
                    size = Size(dotSize, dotSize),
                )
            }
        }
    }
}

/**
 * Press-tilt wrapper matching Windows Phone's Tilt effect (14 deg max, Log(10) release).
 * No color change on touch [S: docs/DESIGN_SPEC.md].
 */
@Composable
fun WpTiltContainer(
    modifier: Modifier = Modifier,
    slowMoFactor: Float = 1f,
    enabled: Boolean = true,
    onLongPress: (() -> Unit)? = null,
    onTap: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    val screenHeightPx = with(LocalDensity.current) {
        androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp.toPx()
    }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }
    var targetSink by remember { mutableFloatStateOf(0f) }
    val press = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .onSizeChanged { boxSize = it }
            .graphicsLayer {
                val p = press.value
                rotationX = targetRotX * p
                rotationY = targetRotY * p
                val s = 1f - targetSink * p
                scaleX = s
                scaleY = s
                transformOrigin = TransformOrigin.Center
                cameraDistance = WpMotion.cameraDistanceDp(screenHeightPx, density)
            }
            .pointerInput(enabled, slowMoFactor) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = { offset ->
                        val (nx, ny) = WpMotion.normalizeTouch(
                            offset,
                            boxSize.width.toFloat(),
                            boxSize.height.toFloat(),
                        )
                        val (rx, ry, sink) = WpMotion.computeTilt(nx, ny)
                        targetRotX = rx
                        targetRotY = ry
                        targetSink = sink
                        val inMs = (WpMotion.TILT_IN_MS * slowMoFactor).toInt().coerceAtLeast(16)
                        scope.launch {
                            press.animateTo(1f, tween(inMs, easing = LinearEasing))
                        }
                        tryAwaitRelease()
                        val outMs = (WpMotion.TILT_OUT_MS * slowMoFactor).toInt().coerceAtLeast(30)
                        scope.launch {
                            press.animateTo(
                                0f,
                                tween(outMs) { t -> WpMotion.wpLog(t, WpMotion.TILT_OUT_LOG_WEIGHT) },
                            )
                        }
                    },
                    onLongPress = onLongPress?.let { cb -> { cb() } },
                    onTap = { onTap() },
                )
            },
        content = content,
    )
}

/**
 * Official MetroGridHelper debug overlay [S: docs/DESIGN_SPEC.md §2]:
 * 25×25 WP-unit squares inside 24-unit outer padding, 12 units apart.
 */
@Composable
fun WpGridDebugOverlay(modifier: Modifier = Modifier) {
    val scale = LocalWpScale.current
    Canvas(modifier = modifier.fillMaxSize()) {
        val pad = scale.wpPx(24f)
        val sq = scale.wpPx(25f)
        val gap = scale.wpPx(12f)
        val step = sq + gap
        val fill = Color(0x28FF2A6D)
        val edge = Color(0x66FF2A6D)

        var y = pad
        while (y < size.height - pad) {
            var x = pad
            while (x < size.width - pad) {
                drawRect(
                    color = fill,
                    topLeft = Offset(x, y),
                    size = Size(sq, sq),
                )
                drawRect(
                    color = edge,
                    topLeft = Offset(x, y),
                    size = Size(sq, sq),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f),
                )
                x += step
            }
            y += step
        }
    }
}
