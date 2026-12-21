package com.tiles.launcher

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.tiles.design.LocalTileTheme
import com.tiles.design.LocalWpScale
import com.tiles.design.SelawikLight
import com.tiles.design.SelawikRegular
import com.tiles.design.SelawikSemilight
import com.tiles.design.WpMotion
import com.tiles.design.WpTiltContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure Windows Phone 8.1 Start Screen with ztOS-verified 3D motion:
 * - 6 small cells across (= 3 medium columns, Lumia 1520/930 large-screen layout)
 * - 14 deg press tilt toward touch point with Log(10) release
 * - Staggered live-tile 3D flips
 * - Signature tile-position-aware exit & return (88 deg left-edge swing, bottom-up,
 *   right-before-left, tapped tile lingers alone for 80 ms, black gap)
 */
@Composable
fun StartScreen(
    tiles: List<TileItem>,
    slowMoFactor: Float,
    launchRevision: Int,
    onTileLaunched: (TileItem) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenActionCenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()

    val maxRow = remember(tiles) { tiles.maxOfOrNull { it.row + it.span.rowSpan - 1 } ?: 0 }
    val maxCol = 5 // 6 small cells: 0..5

    // Launch/return master clock in milliseconds:
    //  exitPhase: 0f = idle at rest, >0f = elapsed exit ms
    //  returnAnim: 0f = tiles flat at rest, 1f = tiles turned away behind screen
    var tappedTileId by remember { mutableStateOf<String?>(null) }
    val exitElapsedMs = remember { Animatable(0f) }
    var isExiting by remember { mutableStateOf(false) }

    // Return entrance animation played whenever Start returns from an app/page.
    val returnProgress = remember { Animatable(1f) }
    LaunchedEffect(launchRevision, slowMoFactor) {
        isExiting = false
        tappedTileId = null
        exitElapsedMs.snapTo(0f)
        returnProgress.snapTo(0f)
        val totalReturnMs = (420f * slowMoFactor).toInt().coerceAtLeast(180)
        returnProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = totalReturnMs, easing = LinearEasing),
        )
    }

    // Staggered live-tile flip states (0 = front, 1 = back)
    var flipTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3600)
            flipTrigger++
        }
    }

    // Compute last non-tapped departure start time so tapped tile lingers 80 ms alone.
    fun triggerLaunch(tile: TileItem) {
        if (isExiting) return
        isExiting = true
        tappedTileId = tile.id

        var lastNonTappedStart = 0f
        for (other in tiles) {
            if (other.id == tile.id) continue
            val d = WpMotion.computeTileExitDelayMs(
                row = other.row,
                col = other.col,
                isSmall = other.span == TileSpan.SMALL,
                isTopLeft = other.col == 0 && other.row == 0,
                isTapped = false,
                maxRow = maxRow,
                maxCol = maxCol,
                lastNonTappedStartMs = 0f,
                idHash = other.id.hashCode(),
            )
            if (d > lastNonTappedStart) lastNonTappedStart = d
        }
        val tappedStart = lastNonTappedStart + WpMotion.TILE_TAPPED_WAIT_MS
        val totalExitMs = tappedStart + WpMotion.TILE_TAPPED_LIFE_MS + WpMotion.TURN_GAP_MS

        scope.launch {
            exitElapsedMs.snapTo(0f)
            exitElapsedMs.animateTo(
                targetValue = totalExitMs,
                animationSpec = tween(
                    durationMillis = (totalExitMs * slowMoFactor).toInt().coerceAtLeast(120),
                    easing = LinearEasing,
                ),
            )
            onTileLaunched(tile)
        }
    }

    // Precompute non-tapped max departure delay for render frame calculations.
    val lastNonTappedStartMs = remember(tiles, tappedTileId, maxRow) {
        var maxStart = 0f
        for (other in tiles) {
            if (other.id == tappedTileId) continue
            val d = WpMotion.computeTileExitDelayMs(
                row = other.row,
                col = other.col,
                isSmall = other.span == TileSpan.SMALL,
                isTopLeft = other.col == 0 && other.row == 0,
                isTapped = false,
                maxRow = maxRow,
                maxCol = maxCol,
                lastNonTappedStartMs = 0f,
                idHash = other.id.hashCode(),
            )
            if (d > maxStart) maxStart = d
        }
        maxStart
    }

    val scrollState = rememberScrollState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    // Quick downward pull from top opens Action Center preview
                    if (scrollState.value == 0 && dragAmount > 28f) {
                        onOpenActionCenter()
                    }
                }
            },
    ) {
        val outerPad = scale.wp(12f) // WP 8.1 Start left/right margin = 12 units
        val gap = scale.tileGap      // WP 8.1 tile gap = 12 units
        val gridWidthDp = maxWidth - outerPad * 2
        val cellDp = (gridWidthDp - gap * 5f) / 6f
        val viewportHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(800f)
        val viewportWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(480f)
        val camDist = WpMotion.cameraDistanceDp(viewportHeightPx, density)
        val totalHeightDp = cellDp * (maxRow + 1) + gap * maxRow + scale.wp(96f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = outerPad)
                .padding(top = scale.wp(10f), bottom = scale.wp(24f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeightDp),
            ) {
                for (tile in tiles) {
                    val xDp = (cellDp + gap) * tile.col
                    val yDp = (cellDp + gap) * tile.row
                    val wDp = cellDp * tile.span.colSpan + gap * (tile.span.colSpan - 1)
                    val hDp = cellDp * tile.span.rowSpan + gap * (tile.span.rowSpan - 1)

                    // Compute exit transform (ztOS left-edge 88 deg swing + depth pull + sweep)
                    val delayMs = WpMotion.computeTileExitDelayMs(
                        row = tile.row,
                        col = tile.col,
                        isSmall = tile.span == TileSpan.SMALL,
                        isTopLeft = tile.col == 0 && tile.row == 0,
                        isTapped = tile.id == tappedTileId,
                        maxRow = maxRow,
                        maxCol = maxCol,
                        lastNonTappedStartMs = lastNonTappedStartMs,
                        idHash = tile.id.hashCode(),
                    )
                    val lifeMs = if (tile.id == tappedTileId) {
                        WpMotion.TILE_TAPPED_LIFE_MS
                    } else {
                        WpMotion.TILE_OUT_LIFE_MS
                    }

                    val exitT = if (isExiting) {
                        ((exitElapsedMs.value - delayMs) / lifeMs).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val exitEased = WpMotion.expEaseIn(exitT)

                    // Return entrance transform (reverse: starts at 69.8 deg away behind screen)
                    val retDelayNorm = (max(0, maxRow - tile.row) * 0.055f + (5 - tile.col) * 0.025f)
                        .coerceAtMost(0.45f)
                    val retLocal = ((returnProgress.value - retDelayNorm) / (1f - retDelayNorm))
                        .coerceIn(0f, 1f)
                    val retEased = WpMotion.launchBezier(retLocal)
                    val retRemaining = 1f - retEased

                    val sweepShare = WpMotion.TILE_OUT_SWEEP_L +
                        (WpMotion.TILE_OUT_SWEEP_R - WpMotion.TILE_OUT_SWEEP_L) * (tile.col / 5f)

                    val rotY = if (isExiting) {
                        -WpMotion.TILE_OUT_DEG * exitEased
                    } else {
                        WpMotion.TILE_IN_DEG * retRemaining
                    }
                    val shiftX = if (isExiting) {
                        -viewportWidthPx * sweepShare * exitEased
                    } else {
                        -viewportWidthPx * 0.04f * retRemaining
                    }
                    val tileScale = if (isExiting) {
                        1f + WpMotion.TILE_OUT_DEPTH * exitEased
                    } else {
                        1f - WpMotion.TILE_IN_DEPTH * retRemaining
                    }
                    val alpha = if (isExiting) {
                        if (exitT >= 0.98f) 0f else (1f - exitEased * 0.65f)
                    } else {
                        (0.25f + 0.75f * retEased).coerceIn(0f, 1f)
                    }

                    StartTileCell(
                        tile = tile,
                        widthDp = wDp,
                        heightDp = hDp,
                        flipTrigger = flipTrigger,
                        slowMoFactor = slowMoFactor,
                        onTap = { triggerLaunch(tile) },
                        modifier = Modifier
                            .offset(x = xDp, y = yDp)
                            .graphicsLayer {
                                rotationY = rotY
                                translationX = shiftX
                                scaleX = tileScale
                                scaleY = tileScale
                                this.alpha = alpha
                                // Crucial ztOS secret: swing around each tile's OWN left edge!
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                cameraDistance = camDist
                            },
                    )
                }

                // Right-edge WP 8.1 All Apps arrow button below the grid
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = scale.wp(4f), bottom = scale.wp(12f))
                        .size(scale.wp(56f))
                        .border(scale.wp(2.2f), theme.foreground)
                        .clickable { onOpenAllApps() },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(scale.wp(24f))) {
                        val s = size.minDimension
                        val st = (s * 0.14f).coerceAtLeast(2f)
                        drawLine(
                            color = theme.foreground,
                            start = Offset(s * 0.15f, s * 0.5f),
                            end = Offset(s * 0.85f, s * 0.5f),
                            strokeWidth = st,
                            cap = StrokeCap.Square,
                        )
                        val tip = Path().apply {
                            moveTo(s * 0.52f, s * 0.2f)
                            lineTo(s * 0.85f, s * 0.5f)
                            lineTo(s * 0.52f, s * 0.8f)
                        }
                        drawPath(tip, theme.foreground, style = Stroke(st, cap = StrokeCap.Square, join = StrokeJoin.Miter))
                    }
                }
            }
        }
    }
}

@Composable
private fun StartTileCell(
    tile: TileItem,
    widthDp: Dp,
    heightDp: Dp,
    flipTrigger: Int,
    slowMoFactor: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val density = LocalDensity.current.density
    val bgColor = tile.customColor ?: theme.accent

    // Live-tile X-axis flip animation staggered by idHash
    val flipAnim = remember { Animatable(0f) }
    LaunchedEffect(flipTrigger, tile.isLiveFlip, slowMoFactor) {
        if (!tile.isLiveFlip || tile.liveBackLines.isEmpty()) return@LaunchedEffect
        val staggerMs = (kotlin.math.abs(tile.id.hashCode()) % 5) * 480L
        delay(staggerMs)
        val target = if (flipAnim.value > 90f) 0f else 180f
        flipAnim.animateTo(
            targetValue = target,
            animationSpec = tween(
                durationMillis = (680f * slowMoFactor).toInt().coerceAtLeast(280),
            ) { t -> WpMotion.backEaseOut(t, overshoot = 0.04f) },
        )
    }

    val angle = flipAnim.value
    val showBack = angle > 90f

    WpTiltContainer(
        slowMoFactor = slowMoFactor,
        onTap = onTap,
        modifier = modifier
            .width(widthDp)
            .height(heightDp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = if (showBack) angle - 180f else angle
                    cameraDistance = 18f * density
                }
                .background(bgColor), // Sharp 0dp corners per WP 8.1 [S]
        ) {
            if (!showBack) {
                // FRONT FACE
                Box(modifier = Modifier.fillMaxSize()) {
                    val glyphFraction = when (tile.span) {
                        TileSpan.SMALL -> 0.56f
                        TileSpan.MEDIUM -> 0.44f
                        TileSpan.WIDE -> 0.42f
                    }
                    OriginalTileGlyph(
                        glyph = tile.glyph,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxSize(glyphFraction),
                    )

                    if (tile.count > 0) {
                        Text(
                            text = tile.count.toString(),
                            color = Color.White,
                            fontFamily = SelawikSemilight,
                            fontSize = if (tile.span == TileSpan.SMALL) scale.fontMedium else scale.fontLarge,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = scale.wp(6f), end = scale.wp(10f)),
                        )
                    }

                    if (tile.span != TileSpan.SMALL) {
                        Text(
                            text = tile.label.lowercase(Locale.getDefault()),
                            color = Color.White,
                            fontFamily = SelawikRegular,
                            fontSize = scale.fontSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = scale.wp(10f), bottom = scale.wp(6f)),
                        )
                    }
                }
            } else {
                // LIVE-TILE BACK FACE
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(scale.wp(10f)),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        tile.liveBackLines.forEachIndexed { idx, line ->
                            Text(
                                text = line,
                                color = Color.White.copy(alpha = if (idx == 0) 1f else 0.85f),
                                fontFamily = if (idx == 0) SelawikLight else SelawikRegular,
                                fontSize = if (idx == 0) scale.fontMediumLarge else scale.fontSmall,
                                maxLines = if (idx == 0) 1 else 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Text(
                        text = (tile.liveBackTitle ?: tile.label).lowercase(Locale.getDefault()),
                        color = Color.White.copy(alpha = 0.9f),
                        fontFamily = SelawikRegular,
                        fontSize = scale.fontSmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * WP 8.1 Alphabetical All Apps list with accent square glyphs & letter group headers.
 */
@Composable
fun AllAppsScreen(
    apps: List<InstalledAppEntry>,
    slowMoFactor: Float,
    onLaunchApp: (InstalledAppEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current

    val grouped = remember(apps) {
        apps.sortedBy { it.label.lowercase(Locale.getDefault()) }
            .groupBy {
                val ch = it.label.firstOrNull()?.lowercaseChar() ?: '#'
                if (ch in 'a'..'z') ch.toString() else "#"
            }
            .toSortedMap()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .padding(horizontal = scale.marginOuter),
    ) {
        item {
            Spacer(modifier = Modifier.height(scale.wp(16f)))
            Text(
                text = "← start",
                color = theme.accent,
                fontFamily = SelawikRegular,
                fontSize = scale.fontMedium,
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(vertical = scale.wp(8f)),
            )
            Spacer(modifier = Modifier.height(scale.wp(8f)))
        }

        grouped.forEach { (letter, groupApps) ->
            item(key = "hdr_$letter") {
                Box(
                    modifier = Modifier
                        .padding(top = scale.wp(14f), bottom = scale.wp(6f))
                        .size(scale.wp(56f))
                        .border(scale.wp(2f), theme.accent),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(
                        text = letter,
                        color = theme.accent,
                        fontFamily = SelawikSemilight,
                        fontSize = scale.fontLarge,
                        modifier = Modifier.padding(start = scale.wp(8f), bottom = scale.wp(2f)),
                    )
                }
            }
            items(groupApps, key = { it.packageName }) { app ->
                WpTiltContainer(
                    slowMoFactor = slowMoFactor,
                    onTap = { onLaunchApp(app) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = scale.wp(8f)),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(scale.wp(56f))
                                .background(theme.accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = app.label.take(1).uppercase(Locale.getDefault()),
                                color = Color.White,
                                fontFamily = SelawikLight,
                                fontSize = scale.fontLarge,
                            )
                        }
                        Spacer(modifier = Modifier.width(scale.wp(16f)))
                        Text(
                            text = app.label.lowercase(Locale.getDefault()),
                            color = theme.foreground,
                            fontFamily = SelawikSemilight,
                            fontSize = scale.fontMediumLarge,
                            fontWeight = FontWeight.Light,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(scale.scrollBottomPadding))
        }
    }
}

/**
 * In-launcher WP 8.1 bottom navigation bar (Back, original Start mark, Search).
 */
@Composable
fun WpNavigationBar(
    onBack: () -> Unit,
    onStart: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(scale.navBarHeight)
            .background(theme.background),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clickable { onBack() },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(scale.wp(24f))) {
                val s = size.minDimension
                val st = (s * 0.13f).coerceAtLeast(2f)
                drawLine(theme.foreground, Offset(s * 0.85f, s * 0.5f), Offset(s * 0.15f, s * 0.5f), st, cap = StrokeCap.Square)
                val tip = Path().apply {
                    moveTo(s * 0.48f, s * 0.2f)
                    lineTo(s * 0.15f, s * 0.5f)
                    lineTo(s * 0.48f, s * 0.8f)
                }
                drawPath(tip, theme.foreground, style = Stroke(st, cap = StrokeCap.Square, join = StrokeJoin.Miter))
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clickable { onStart() },
            contentAlignment = Alignment.Center,
        ) {
            OriginalStartGlyph(color = theme.foreground, modifier = Modifier.size(scale.wp(26f)))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .clickable { onSearch() },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(scale.wp(24f))) {
                val s = size.minDimension
                val st = (s * 0.13f).coerceAtLeast(2f)
                drawCircle(theme.foreground, s * 0.28f, Offset(s * 0.4f, s * 0.4f), style = Stroke(st))
                drawLine(theme.foreground, Offset(s * 0.61f, s * 0.61f), Offset(s * 0.86f, s * 0.86f), st, cap = StrokeCap.Square)
            }
        }
    }
}
