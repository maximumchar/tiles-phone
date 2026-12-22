package com.tiles.launcher

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.Shader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.zIndex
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
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure Windows Phone 8.1 Start Screen with ztOS-verified 3D motion:
 * - Unified viewport perspective camera (FOV = 34 deg) so tiles never fisheye-warp
 * - 6 small cells across (= 3 medium columns, Lumia 1520/930 large-screen layout)
 * - 14 deg press tilt toward touch point with Log(10) release
 * - Staggered live-tile 3D flips with crisp perspective
 * - Exact ztOS launch exit (88 deg left-edge swing, bottom-up, right-before-left,
 *   80 ms tapped-tile linger, black beat)
 * - Exact ztOS return entrance (per-tile staggered swing-in from 69.8 deg away
 *   with TILE_IN_DEPTH = 0.182, organic jitter, and subtle left sweep)
 */
@Composable
fun StartScreen(
    tiles: List<TileItem>,
    slowMoFactor: Float,
    launchRevision: Int,
    parallaxEnabled: Boolean,
    wallpaperBitmap: Bitmap?,
    editingTileId: String?,
    onEditingTileChange: (String?) -> Unit,
    onResizeTile: (String) -> Unit,
    onMoveTileRow: (String, Int) -> Unit,
    onDropTile: (String, Int, Int) -> Unit,
    onUnpinTile: (String) -> Unit,
    onTileLaunched: (TileItem) -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenActionCenter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val density = LocalDensity.current.density
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val maxRow = remember(tiles) { tiles.maxOfOrNull { it.row + it.span.rowSpan - 1 } ?: 0 }
    val maxCol = 5 // 6 small cells: 0..5

    var tappedTileId by remember { mutableStateOf<String?>(null) }
    val exitElapsedMs = remember { Animatable(0f) }
    var isExiting by remember { mutableStateOf(false) }

    // Per-tile millisecond return clock (replicates ztOS reverse launch choreography!)
    val returnElapsedMs = remember { Animatable(10000f) }
    val totalReturnDurationMs = remember(maxRow) {
        val maxDelay = maxRow * 32f + maxCol * 16f + WpMotion.TILE_JITTER_MS
        maxDelay + 260f
    }

    LaunchedEffect(launchRevision, slowMoFactor) {
        isExiting = false
        tappedTileId = null
        exitElapsedMs.snapTo(0f)
        if (launchRevision == 0) {
            // Very first cold app open: fast subtle entrance
            returnElapsedMs.snapTo(0f)
            returnElapsedMs.animateTo(
                targetValue = totalReturnDurationMs,
                animationSpec = tween(
                    durationMillis = (totalReturnDurationMs * slowMoFactor).toInt().coerceAtLeast(220),
                    easing = LinearEasing,
                ),
            )
        } else {
            // Returning from Back / Home: exact ztOS reverse swing-in
            returnElapsedMs.snapTo(0f)
            returnElapsedMs.animateTo(
                targetValue = totalReturnDurationMs,
                animationSpec = tween(
                    durationMillis = (totalReturnDurationMs * slowMoFactor).toInt().coerceAtLeast(260),
                    easing = LinearEasing,
                ),
            )
        }
    }

    // Staggered live-tile flip trigger
    var flipTrigger by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3800)
            flipTrigger++
        }
    }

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
                    durationMillis = (totalExitMs * slowMoFactor).toInt().coerceAtLeast(160),
                    easing = LinearEasing,
                ),
            )
            onTileLaunched(tile)
        }
    }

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
    var isDraggingTile by remember { mutableStateOf(false) }
    var dragTileId by remember { mutableStateOf<String?>(null) }
    var dragOffsetX by remember { mutableStateOf(0f) }
    var dragOffsetY by remember { mutableStateOf(0f) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (scrollState.value == 0 && dragAmount > 26f) {
                        onOpenActionCenter()
                    }
                }
            },
    ) {
        val outerPad = scale.wp(12f)
        val gap = scale.tileGap
        val gridWidthDp = maxWidth - outerPad * 2
        val cellDp = (gridWidthDp - gap * 5f) / 6f
        val viewportHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1600f)
        val viewportWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(480f)
        val outerPadPx = with(LocalDensity.current) { outerPad.toPx() }
        val topPadPx = with(LocalDensity.current) { scale.wp(8f).toPx() }
        val stepPx = with(LocalDensity.current) { (cellDp + gap).toPx() }
        val camDist = WpMotion.cameraDistanceDp(viewportHeightPx, density)
        val totalHeightDp = cellDp * (maxRow + 1) + gap * maxRow + scale.wp(92f)
        val parallaxImage: ImageBitmap? = remember(parallaxEnabled, wallpaperBitmap, theme.accent) {
            if (!parallaxEnabled) {
                null
            } else {
                (wallpaperBitmap ?: generateDefaultWp81Wallpaper(
                    accent = theme.accent,
                    width = 1080,
                    height = 2400,
                )).asImageBitmap()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(editingTileId) {
                    if (editingTileId != null) {
                        detectTapGestures { onEditingTileChange(null) }
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState, enabled = !isDraggingTile)
                    .padding(horizontal = outerPad)
                    .padding(top = scale.wp(8f), bottom = scale.wp(20f)),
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
                    val idHash = tile.id.hashCode()

                    // EXIT transform (left-edge 88 deg swing out toward viewer)
                    val exitDelayMs = WpMotion.computeTileExitDelayMs(
                        row = tile.row,
                        col = tile.col,
                        isSmall = tile.span == TileSpan.SMALL,
                        isTopLeft = tile.col == 0 && tile.row == 0,
                        isTapped = tile.id == tappedTileId,
                        maxRow = maxRow,
                        maxCol = maxCol,
                        lastNonTappedStartMs = lastNonTappedStartMs,
                        idHash = idHash,
                    )
                    val exitLifeMs = if (tile.id == tappedTileId) {
                        WpMotion.TILE_TAPPED_LIFE_MS
                    } else {
                        WpMotion.TILE_OUT_LIFE_MS
                    }
                    val exitT = if (isExiting) {
                        ((exitElapsedMs.value - exitDelayMs) / exitLifeMs).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val exitEased = WpMotion.expEaseIn(exitT)

                    // RETURN transform (ztOS reverse: per-tile staggered swing-in from behind!)
                    val retJitter = WpMotion.tileJitter(idHash, salt = 53) * WpMotion.TILE_JITTER_MS
                    val retSpeedMul = 1f + WpMotion.tileJitter(idHash, salt = 71) * WpMotion.TILE_JITTER_SPEED
                    val retDelayMs = max(
                        0f,
                        (maxRow - tile.row) * 32f +
                            (maxCol - tile.col) * 16f +
                            (if (tile.span == TileSpan.SMALL) -16f else 0f) +
                            retJitter,
                    )
                    val retLifeMs = 240f * retSpeedMul
                    val retT = ((returnElapsedMs.value - retDelayMs) / retLifeMs).coerceIn(0f, 1f)
                    // Log(10) decelerating curve gives the signature Lumia snappy-settle snap!
                    val retEased = WpMotion.wpLog(retT, 10f)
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
                        -viewportWidthPx * 0.05f * retRemaining
                    }
                    val tileScale = if (isExiting) {
                        1f + WpMotion.TILE_OUT_DEPTH * exitEased
                    } else {
                        1f - WpMotion.TILE_IN_DEPTH * retRemaining
                    }
                    val alpha = if (isExiting) {
                        if (exitT >= 0.96f) 0f else (1f - exitEased * 0.7f)
                    } else {
                        if (retT <= 0.01f) 0f else (0.18f + 0.82f * retEased).coerceIn(0f, 1f)
                    }

                    val isEditingAny = editingTileId != null
                    val isSelectedEdit = editingTileId == tile.id
                    val isThisDragging = isDraggingTile && dragTileId == tile.id
                    val editScale = when {
                        isThisDragging -> 1.02f
                        isSelectedEdit -> 0.94f
                        isEditingAny -> 0.84f
                        else -> 1f
                    }
                    val editAlpha = when {
                        isSelectedEdit -> 1f
                        isEditingAny -> 0.40f
                        else -> 1f
                    }
                    val tileLeftPx = outerPadPx + stepPx * tile.col
                    val tileTopPx = topPadPx + stepPx * tile.row
                    val dragMod = if (isSelectedEdit) {
                        Modifier.pointerInput(tile.id, stepPx) {
                            detectDragGestures(
                                onDragStart = {
                                    isDraggingTile = true
                                    dragTileId = tile.id
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                },
                                onDragEnd = {
                                    val newCol = (tile.col + (dragOffsetX / stepPx).roundToInt())
                                    val newRow = (tile.row + (dragOffsetY / stepPx).roundToInt())
                                    isDraggingTile = false
                                    dragTileId = null
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                    onDropTile(tile.id, newCol, newRow)
                                },
                                onDragCancel = {
                                    isDraggingTile = false
                                    dragTileId = null
                                    dragOffsetX = 0f
                                    dragOffsetY = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffsetX += dragAmount.x
                                    dragOffsetY += dragAmount.y
                                },
                            )
                        }
                    } else {
                        Modifier
                    }

                    StartTileCell(
                        tile = tile,
                        widthDp = wDp,
                        heightDp = hDp,
                        viewportWidthPx = viewportWidthPx,
                        viewportHeightPx = viewportHeightPx,
                        tileLeftPx = tileLeftPx,
                        tileTopPx = tileTopPx,
                        scrollOffsetPx = scrollState.value.toFloat(),
                        parallaxImage = parallaxImage,
                        flipTrigger = flipTrigger,
                        slowMoFactor = slowMoFactor,
                        isSelectedEdit = isSelectedEdit,
                        onTap = {
                            if (isEditingAny) {
                                onEditingTileChange(if (isSelectedEdit) null else tile.id)
                            } else {
                                triggerLaunch(tile)
                            }
                        },
                        onLongPress = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEditingTileChange(tile.id)
                        },
                        onResize = { onResizeTile(tile.id) },
                        onMoveUp = { onMoveTileRow(tile.id, -1) },
                        onMoveDown = { onMoveTileRow(tile.id, 1) },
                        onUnpin = { onUnpinTile(tile.id) },
                        modifier = Modifier
                            .offset(x = xDp, y = yDp)
                            .zIndex(if (isThisDragging) 20f else if (isSelectedEdit) 10f else 0f)
                            .then(dragMod)
                            .graphicsLayer {
                                rotationY = rotY
                                translationX = shiftX + (if (isThisDragging) dragOffsetX else 0f)
                                translationY = if (isThisDragging) dragOffsetY else 0f
                                scaleX = tileScale * editScale
                                scaleY = tileScale * editScale
                                this.alpha = alpha * editAlpha
                                // Swing around each tile's OWN left edge (ztOS secret!)
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                cameraDistance = camDist
                            },
                    )
                }

                // Right-edge WP 8.1 All Apps arrow button below the grid
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = scale.wp(4f), bottom = scale.wp(10f))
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
            if (editingTileId != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = scale.wp(12f))
                        .background(Color.Black.copy(alpha = 0.88f))
                        .border(scale.wp(2f), theme.foreground)
                        .clickable { onEditingTileChange(null) }
                        .padding(horizontal = scale.wp(18f), vertical = scale.wp(8f)),
                ) {
                    Text(
                        text = "done editing",
                        color = theme.foreground,
                        fontFamily = SelawikRegular,
                        fontSize = scale.fontSmall,
                    )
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
    viewportWidthPx: Float,
    viewportHeightPx: Float,
    tileLeftPx: Float,
    tileTopPx: Float,
    scrollOffsetPx: Float,
    parallaxImage: ImageBitmap?,
    flipTrigger: Int,
    slowMoFactor: Float,
    isSelectedEdit: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onResize: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val density = LocalDensity.current.density
    val bgColor = tile.customColor ?: theme.accent
    val unifiedCamDist = WpMotion.cameraDistanceDp(viewportHeightPx, density)

    // Live-tile X-axis flip animation staggered by idHash
    val flipAnim = remember { Animatable(0f) }
    LaunchedEffect(flipTrigger, tile.isLiveFlip, slowMoFactor) {
        if (!tile.isLiveFlip || tile.liveBackLines.isEmpty()) return@LaunchedEffect
        val staggerMs = (abs(tile.id.hashCode()) % 6) * 520L
        delay(staggerMs)
        val target = if (flipAnim.value > 90f) 0f else 180f
        flipAnim.animateTo(
            targetValue = target,
            animationSpec = tween(
                durationMillis = (620f * slowMoFactor).toInt().coerceAtLeast(260),
            ) { t -> WpMotion.backEaseOut(t, overshoot = 0.03f) },
        )
    }

    val angle = flipAnim.value
    // Force front face while editing so live-tile back text never collides with corner controls.
    val showBack = angle > 90f && !isSelectedEdit
    val useParallaxFace = parallaxImage != null

    WpTiltContainer(
        slowMoFactor = slowMoFactor,
        onTap = onTap,
        onLongPress = onLongPress,
        modifier = modifier
            .width(widthDp)
            .height(heightDp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = if (isSelectedEdit) 0f else if (showBack) angle - 180f else angle
                    // Fixed unified FOV camera eliminates trapezoid fisheye warp on wide tiles!
                    cameraDistance = unifiedCamDist * 1.15f
                }
                .clipToBounds()
                .then(
                    if (useParallaxFace && parallaxImage != null) {
                        Modifier.drawBehind {
                            // True WP 8.1 Start photo parallax (0.52x scroll depth, viewport-locked!)
                            val drawW = viewportWidthPx.roundToInt().coerceAtLeast(1)
                            val drawH = (viewportHeightPx * 1.38f).roundToInt().coerceAtLeast(1)
                            val offX = (-tileLeftPx).roundToInt()
                            val offY = (-tileTopPx + scrollOffsetPx * 0.48f).roundToInt()
                            drawImage(
                                image = parallaxImage,
                                dstOffset = IntOffset(offX, offY),
                                dstSize = IntSize(drawW, drawH),
                            )
                            // Subtle tint preserves WP 8.1 legibility on bright photos
                            drawRect(color = Color.Black.copy(alpha = 0.18f))
                        }
                    } else {
                        Modifier.background(bgColor) // Sharp 0dp corners per WP 8.1 [S]
                    },
                )
                .then(
                    if (isSelectedEdit) Modifier.border(scale.wp(2.5f), Color.White) else Modifier,
                ),
        ) {
            if (!showBack) {
                // FRONT FACE
                Box(modifier = Modifier.fillMaxSize()) {
                    val hasSmallBadge = tile.span == TileSpan.SMALL && tile.count > 0
                    val glyphFraction = when {
                        hasSmallBadge -> 0.44f
                        tile.span == TileSpan.SMALL -> 0.56f
                        tile.span == TileSpan.MEDIUM -> 0.44f
                        else -> 0.42f
                    }
                    OriginalTileGlyph(
                        glyph = tile.glyph,
                        color = Color.White,
                        modifier = Modifier
                            .align(if (hasSmallBadge) Alignment.BottomStart else Alignment.Center)
                            .then(
                                if (hasSmallBadge) {
                                    Modifier.padding(start = scale.wp(10f), bottom = scale.wp(10f))
                                } else {
                                    Modifier
                                },
                            )
                            .fillMaxSize(glyphFraction),
                    )

                    if (tile.count > 0) {
                        Text(
                            text = tile.count.toString(),
                            color = Color.White,
                            fontFamily = SelawikSemilight,
                            fontSize = if (tile.span == TileSpan.SMALL) scale.fontSmall else scale.fontLarge,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(
                                    top = if (tile.span == TileSpan.SMALL) scale.wp(3f) else scale.wp(6f),
                                    end = if (tile.span == TileSpan.SMALL) scale.wp(6f) else scale.wp(10f),
                                ),
                        )
                    }

                    if (tile.span != TileSpan.SMALL && !isSelectedEdit) {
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

            if (isSelectedEdit) {
                val ctrlSize = scale.wp(28f)
                EditTileControlButton(
                    glyph = "✕",
                    size = ctrlSize,
                    onClick = onUnpin,
                    modifier = Modifier.align(Alignment.TopEnd),
                )
                EditTileControlButton(
                    glyph = "⤢",
                    size = ctrlSize,
                    onClick = onResize,
                    modifier = Modifier.align(Alignment.BottomEnd),
                )
                Row(modifier = Modifier.align(Alignment.TopStart)) {
                    EditTileControlButton(glyph = "↑", size = ctrlSize, onClick = onMoveUp)
                    EditTileControlButton(glyph = "↓", size = ctrlSize, onClick = onMoveDown)
                }
            }
        }
    }
}

/**
 * Original procedural WP 8.1 geometric ribbon wallpaper used when Start photo parallax
 * is enabled without a custom user photo (zero external/copyrighted assets).
 */
private fun generateDefaultWp81Wallpaper(accent: Color, width: Int, height: Int): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val w = width.toFloat()
    val h = height.toFloat()
    val base = accent.toArgb()

    val bgPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f,
            0f,
            w,
            h,
            intArrayOf(
                android.graphics.Color.rgb(6, 22, 68),
                base,
                android.graphics.Color.rgb(0, 152, 204),
                android.graphics.Color.rgb(18, 12, 58),
            ),
            floatArrayOf(0f, 0.38f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, w, h, bgPaint)

    // Crisp translucent Lumia-style angled light ribbons
    val p1 = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(62, 120, 210, 255)
        style = AndroidPaint.Style.FILL
    }
    val ribbon1 = AndroidPath().apply {
        moveTo(0f, h * 0.22f)
        lineTo(w, h * 0.04f)
        lineTo(w, h * 0.34f)
        lineTo(0f, h * 0.56f)
        close()
    }
    canvas.drawPath(ribbon1, p1)

    val p2 = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(54, 255, 118, 40)
        style = AndroidPaint.Style.FILL
    }
    val ribbon2 = AndroidPath().apply {
        moveTo(0f, h * 0.62f)
        lineTo(w, h * 0.44f)
        lineTo(w, h * 0.68f)
        lineTo(0f, h * 0.88f)
        close()
    }
    canvas.drawPath(ribbon2, p2)

    val p3 = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(46, 255, 255, 255)
        style = AndroidPaint.Style.FILL
    }
    val ribbon3 = AndroidPath().apply {
        moveTo(w * 0.28f, 0f)
        lineTo(w * 0.78f, 0f)
        lineTo(w * 0.42f, h)
        lineTo(0f, h)
        close()
    }
    canvas.drawPath(ribbon3, p3)

    return bmp
}

@Composable
private fun EditTileControlButton(
    glyph: String,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = LocalWpScale.current
    Box(
        modifier = modifier
            .size(size)
            .background(Color.Black)
            .border(scale.wp(1.5f), Color.White)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            color = Color.White,
            fontFamily = SelawikRegular,
            fontSize = scale.fontSmall,
        )
    }
}

/**
 * WP 8.1 Alphabetical All Apps list with accent square glyphs, crisp letter group headers,
 * full-screen 4-column A–Z jump grid, and long-press "pin to start".
 */
@Composable
fun AllAppsScreen(
    apps: List<InstalledAppEntry>,
    slowMoFactor: Float,
    onLaunchApp: (InstalledAppEntry) -> Unit,
    onPinApp: (InstalledAppEntry) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var showJumpGrid by remember { mutableStateOf(false) }

    val grouped = remember(apps) {
        apps.sortedBy { it.label.lowercase(Locale.getDefault()) }
            .groupBy {
                val ch = it.label.firstOrNull()?.lowercaseChar() ?: '#'
                if (ch in 'a'..'z') ch.toString() else "#"
            }
            .toSortedMap()
    }
    val headerIndices = remember(grouped) {
        val map = HashMap<String, Int>()
        var idx = 1
        grouped.forEach { (letter, groupApps) ->
            map[letter] = idx
            idx += 1 + groupApps.size
        }
        map
    }

    Box(modifier = modifier.fillMaxSize().background(theme.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = scale.marginOuter),
        ) {
            item {
                Spacer(modifier = Modifier.height(scale.wp(12f)))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "← start",
                        color = theme.accent,
                        fontFamily = SelawikRegular,
                        fontSize = scale.fontMedium,
                        modifier = Modifier
                            .clickable { onBack() }
                            .padding(vertical = scale.wp(8f)),
                    )
                    Text(
                        text = "hold app to pin",
                        color = theme.subtle,
                        fontFamily = SelawikLight,
                        fontSize = scale.fontSmall,
                    )
                }
                Spacer(modifier = Modifier.height(scale.wp(6f)))
            }

            grouped.forEach { (letter, groupApps) ->
                item(key = "hdr_$letter") {
                    Box(
                        modifier = Modifier
                            .padding(top = scale.wp(14f), bottom = scale.wp(6f))
                            .size(scale.wp(60f))
                            .border(scale.wp(2f), theme.accent)
                            .clickable { showJumpGrid = true },
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Text(
                            text = letter,
                            color = theme.accent,
                            fontFamily = SelawikSemilight,
                            fontSize = scale.fontLarge,
                            modifier = Modifier.padding(start = scale.wp(9f), bottom = scale.wp(6f)),
                        )
                    }
                }
                items(groupApps, key = { it.packageName }) { app ->
                    WpTiltContainer(
                        slowMoFactor = slowMoFactor,
                        onTap = { onLaunchApp(app) },
                        onLongPress = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onPinApp(app)
                        },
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

        if (showJumpGrid) {
            val allKeys = remember { listOf("#") + ('a'..'z').map { it.toString() } }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.96f))
                    .clickable { showJumpGrid = false }
                    .padding(horizontal = scale.marginOuter, vertical = scale.wp(24f)),
                verticalArrangement = Arrangement.spacedBy(scale.wp(10f)),
            ) {
                allKeys.chunked(4).forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(scale.wp(10f)),
                    ) {
                        rowKeys.forEach { key ->
                            val hasApps = headerIndices.containsKey(key)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(scale.wp(68f))
                                    .background(if (hasApps) theme.accent else Color(0xFF1A1A1A))
                                    .clickable(enabled = hasApps) {
                                        showJumpGrid = false
                                        val target = headerIndices[key] ?: return@clickable
                                        scope.launch { listState.scrollToItem(target) }
                                    }
                                    .padding(start = scale.wp(10f), bottom = scale.wp(8f)),
                                contentAlignment = Alignment.BottomStart,
                            ) {
                                Text(
                                    text = key,
                                    color = if (hasApps) Color.White else Color(0xFF555555),
                                    fontFamily = SelawikSemilight,
                                    fontSize = scale.fontLarge,
                                )
                            }
                        }
                        repeat(4 - rowKeys.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * WP 8.1 bottom navigation bar (Back, approved private WP 8.1 Start mark, Search).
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
            OriginalStartGlyph(color = theme.foreground, modifier = Modifier.size(scale.wp(28f)))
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
