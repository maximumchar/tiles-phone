package com.tiles.app

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.tiles.design.LocalTileTheme
import com.tiles.design.LocalWpScale
import com.tiles.design.PageTitle
import com.tiles.design.SectionTitle
import com.tiles.design.SelawikLight
import com.tiles.design.SelawikRegular
import com.tiles.design.SelawikSemilight
import com.tiles.design.TileAccent
import com.tiles.design.WpGridDebugOverlay
import com.tiles.design.WpMotion
import com.tiles.design.WpProgressDots
import com.tiles.design.WpTiltContainer
import com.tiles.design.WpToggle
import com.tiles.design.rememberWpScale
import com.tiles.design.wpDarkTheme
import com.tiles.launcher.AllAppsScreen
import com.tiles.launcher.InstalledAppEntry
import com.tiles.launcher.StartScreen
import com.tiles.launcher.TileStore
import com.tiles.launcher.WpNavigationBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface ShellRoute {
    data object Start : ShellRoute
    data object AllApps : ShellRoute
    data object Settings : ShellRoute
    data object ActionCenter : ShellRoute
    data class DemoPage(val name: String) : ShellRoute
}

class MainActivity : ComponentActivity() {
    private val pendingRoute = mutableStateOf<ShellRoute?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        when {
            intent.action == Intent.ACTION_SEARCH || intent.getBooleanExtra("open_search", false) -> {
                pendingRoute.value = ShellRoute.AllApps
            }
            intent.hasCategory(Intent.CATEGORY_HOME) -> {
                pendingRoute.value = ShellRoute.Start
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val installedApps = queryLaunchableApps()
        val initialRoute = if (
            intent?.action == Intent.ACTION_SEARCH ||
            intent?.getBooleanExtra("open_search", false) == true
        ) {
            ShellRoute.AllApps
        } else {
            ShellRoute.Start
        }

        setContent {
            val initialAccent = remember { TileStore.loadAccent(this@MainActivity) }
            val initialTiles = remember { TileStore.loadTiles(this@MainActivity) }
            val initialParallax = remember { TileStore.loadParallaxEnabled(this@MainActivity) }
            val initialWallpaper = remember { TileStore.loadWallpaperBitmap(this@MainActivity) }
            var accent by remember { mutableStateOf(initialAccent) }
            var parallaxEnabled by remember { mutableStateOf(initialParallax) }
            var wallpaperBitmap by remember { mutableStateOf<Bitmap?>(initialWallpaper) }
            var showGridOverlay by remember { mutableStateOf(false) }
            var slowMotion by remember { mutableStateOf(false) }
            var route by remember { mutableStateOf<ShellRoute>(initialRoute) }
            val incomingRoute = pendingRoute.value
            LaunchedEffect(incomingRoute) {
                if (incomingRoute != null) {
                    route = incomingRoute
                    pendingRoute.value = null
                }
            }
            var launchRevision by remember { mutableIntStateOf(0) }
            var isReturningToStart by remember { mutableStateOf(false) }
            var editingTileId by remember { mutableStateOf<String?>(null) }
            var statusBanner by remember { mutableStateOf<String?>(null) }
            val pageExitProgress = remember { Animatable(0f) } // 0 = visible, 1 = swung away
            val scope = rememberCoroutineScope()

            val pickPhotoLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia(),
            ) { uri ->
                if (uri != null) {
                    val saved = TileStore.saveWallpaperFromUri(this@MainActivity, uri)
                    if (saved != null) {
                        wallpaperBitmap = saved
                        parallaxEnabled = true
                        TileStore.saveParallaxEnabled(this@MainActivity, true)
                        statusBanner = "start photo updated"
                    }
                }
            }

            val slowMoFactor = if (slowMotion) 4.0f else 1.0f
            val theme = remember(accent) { wpDarkTheme(accent.color) }
            val scale = rememberWpScale()
            var tiles by remember { mutableStateOf(initialTiles) }
            val density = LocalDensity.current.density
            val screenHeightPx = with(LocalDensity.current) {
                LocalConfiguration.current.screenHeightDp.dp.toPx()
            }

            LaunchedEffect(statusBanner) {
                if (statusBanner != null) {
                    delay(1800)
                    statusBanner = null
                }
            }

            fun updateTiles(next: List<com.tiles.launcher.TileItem>) {
                tiles = next
                TileStore.saveTiles(this@MainActivity, next)
            }

            /**
             * Exact ztOS Back / Home sequence:
             * 1. Current page swings away around its left edge (80 deg, APP_OUT_MS = 230 ms)
             * 2. Brief pure-black beat (BACK_GAP_MS = 110 ms)
             * 3. Start tiles swing back in from behind (69.8 deg -> 0 deg, per-tile stagger)
             */
            fun navigateBackToStart() {
                if (route == ShellRoute.Start || isReturningToStart) return
                isReturningToStart = true
                scope.launch {
                    pageExitProgress.snapTo(0f)
                    pageExitProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = (WpMotion.APP_OUT_MS * slowMoFactor).toInt().coerceAtLeast(120),
                            easing = LinearEasing,
                        ),
                    )
                    // Black gap between outgoing page and returning tiles
                    delay((WpMotion.BACK_GAP_MS * slowMoFactor).toLong().coerceAtLeast(40L))
                    route = ShellRoute.Start
                    launchRevision++
                    pageExitProgress.snapTo(0f)
                    isReturningToStart = false
                }
            }

            BackHandler(enabled = route != ShellRoute.Start || editingTileId != null) {
                if (editingTileId != null) {
                    editingTileId = null
                } else {
                    navigateBackToStart()
                }
            }

            CompositionLocalProvider(
                LocalTileTheme provides theme,
                LocalWpScale provides scale,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(theme.background)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        WpCompactHeader(
                            showGridOverlay = showGridOverlay,
                            slowMotion = slowMotion,
                            onOpenActionCenter = {
                                if (!isReturningToStart) route = ShellRoute.ActionCenter
                            },
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            when (val current = route) {
                                ShellRoute.Start -> {
                                    StartScreen(
                                        tiles = tiles,
                                        slowMoFactor = slowMoFactor,
                                        launchRevision = launchRevision,
                                        parallaxEnabled = parallaxEnabled,
                                        wallpaperBitmap = wallpaperBitmap,
                                        editingTileId = editingTileId,
                                        onEditingTileChange = { editingTileId = it },
                                        onResizeTile = { id -> updateTiles(TileStore.cycleTileSpan(tiles, id)) },
                                        onMoveTileRow = { id, delta -> updateTiles(TileStore.moveTileRow(tiles, id, delta)) },
                                        onDropTile = { id, col, row -> updateTiles(TileStore.moveTileTo(tiles, id, col, row)) },
                                        onUnpinTile = { id ->
                                            updateTiles(TileStore.unpinTile(tiles, id))
                                            editingTileId = null
                                        },
                                        onTileLaunched = { tile ->
                                            when {
                                                tile.androidPackage != null -> launchPackage(tile.androidPackage!!)
                                                tile.targetScreen == "settings" -> route = ShellRoute.Settings
                                                tile.targetScreen == "all_apps" -> route = ShellRoute.AllApps
                                                tile.targetScreen.startsWith("demo:") -> {
                                                    route = ShellRoute.DemoPage(tile.targetScreen.removePrefix("demo:"))
                                                }
                                                else -> route = ShellRoute.Settings
                                            }
                                        },
                                        onOpenAllApps = { route = ShellRoute.AllApps },
                                        onOpenActionCenter = { route = ShellRoute.ActionCenter },
                                    )
                                }

                                ShellRoute.AllApps -> {
                                    TurnstilePageContainer(
                                        slowMoFactor = slowMoFactor,
                                        exitProgress = pageExitProgress.value,
                                        screenHeightPx = screenHeightPx,
                                        density = density,
                                    ) {
                                        AllAppsScreen(
                                            apps = installedApps,
                                            slowMoFactor = slowMoFactor,
                                            onLaunchApp = { launchPackage(it.packageName) },
                                            onPinApp = { app ->
                                                val (next, added) = TileStore.pinAppToStart(tiles, app)
                                                if (added) {
                                                    updateTiles(next)
                                                    statusBanner = "pinned ${app.label.lowercase()} to start"
                                                } else {
                                                    statusBanner = "${app.label.lowercase()} is already pinned"
                                                }
                                            },
                                            onBack = { navigateBackToStart() },
                                        )
                                    }
                                }

                                ShellRoute.Settings -> {
                                    TurnstilePageContainer(
                                        slowMoFactor = slowMoFactor,
                                        exitProgress = pageExitProgress.value,
                                        screenHeightPx = screenHeightPx,
                                        density = density,
                                    ) {
                                        WpSettingsPivotScreen(
                                            selectedAccent = accent,
                                            onSelectAccent = {
                                                accent = it
                                                TileStore.saveAccent(this@MainActivity, it)
                                            },
                                            parallaxEnabled = parallaxEnabled,
                                            hasCustomPhoto = wallpaperBitmap != null,
                                            onToggleParallax = {
                                                parallaxEnabled = it
                                                TileStore.saveParallaxEnabled(this@MainActivity, it)
                                            },
                                            onChoosePhoto = {
                                                pickPhotoLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                                )
                                            },
                                            onClearPhoto = {
                                                TileStore.clearWallpaper(this@MainActivity)
                                                wallpaperBitmap = null
                                                statusBanner = "using default lumia wallpaper"
                                            },
                                            showGridOverlay = showGridOverlay,
                                            onToggleGrid = { showGridOverlay = it },
                                            slowMotion = slowMotion,
                                            onToggleSlowMotion = { slowMotion = it },
                                            onResetLayout = {
                                                updateTiles(TileStore.resetTiles(this@MainActivity))
                                                statusBanner = "start layout reset"
                                            },
                                        )
                                    }
                                }

                                ShellRoute.ActionCenter -> {
                                    ActionCenterPreviewScreen(
                                        slowMoFactor = slowMoFactor,
                                        exitProgress = pageExitProgress.value,
                                        onOpenSettings = { route = ShellRoute.Settings },
                                        onDismiss = { navigateBackToStart() },
                                    )
                                }

                                is ShellRoute.DemoPage -> {
                                    TurnstilePageContainer(
                                        slowMoFactor = slowMoFactor,
                                        exitProgress = pageExitProgress.value,
                                        screenHeightPx = screenHeightPx,
                                        density = density,
                                    ) {
                                        DemoTurnstileScreen(
                                            title = current.name,
                                            slowMoFactor = slowMoFactor,
                                            onBack = { navigateBackToStart() },
                                        )
                                    }
                                }
                            }

                            if (statusBanner != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = scale.wp(14f))
                                        .background(theme.accent)
                                        .padding(horizontal = scale.wp(18f), vertical = scale.wp(10f)),
                                ) {
                                    Text(
                                        text = statusBanner ?: "",
                                        color = Color.White,
                                        fontFamily = SelawikRegular,
                                        fontSize = scale.fontSmall,
                                    )
                                }
                            }

                            if (showGridOverlay) {
                                WpGridDebugOverlay()
                            }
                        }

                        // Show in-app WP 8.1 nav bar only when Android gesture nav is active (mode == 2).
                        // When Android 3-button nav (mode == 0) is active, avoid stacking two nav bars;
                        // LSPosed :system-hooks styles the real SystemUI nav bar with the WP 8.1 Start emblem.
                        val navMode = remember {
                            runCatching {
                                android.provider.Settings.Secure.getInt(
                                    this@MainActivity.contentResolver,
                                    "navigation_mode",
                                    2,
                                )
                            }.getOrDefault(2)
                        }
                        if (navMode != 0) {
                            WpNavigationBar(
                                onBack = { navigateBackToStart() },
                                onStart = { navigateBackToStart() },
                                onSearch = {
                                    if (!isReturningToStart) route = ShellRoute.AllApps
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    private fun queryLaunchableApps(): List<InstalledAppEntry> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val pm = packageManager
        val list = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return list
            .map { info ->
                InstalledAppEntry(
                    label = info.loadLabel(pm).toString(),
                    packageName = info.activityInfo.packageName,
                )
            }
            .distinctBy { it.packageName }
            .filter { it.packageName != packageName }
    }

    private fun launchPackage(pkg: String) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
    }
}

@Composable
private fun WpCompactHeader(
    showGridOverlay: Boolean,
    slowMotion: Boolean,
    onOpenActionCenter: () -> Unit,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(scale.wp(34f))
            .clickable { onOpenActionCenter() }
            .padding(horizontal = scale.wp(12f)),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = buildString {
                append("TILES PREVIEW")
                if (slowMotion) append("  •  0.25x MOTION")
                if (showGridOverlay) append("  •  GRID")
            },
            color = theme.subtle,
            fontFamily = SelawikRegular,
            fontSize = scale.wpSp(14f),
        )
        Text(
            text = "action center ▾",
            color = theme.subtle,
            fontFamily = SelawikRegular,
            fontSize = scale.wpSp(14f),
        )
    }
}

/**
 * Full bi-directional Turnstile page container matching ztOS:
 * - Enter: swings in from behind on left edge (80 deg -> 0 deg, Log(10) snap settle)
 * - Exit: swings away around left edge (0 deg -> 80 deg, Exp ease-in)
 */
@Composable
private fun TurnstilePageContainer(
    slowMoFactor: Float,
    exitProgress: Float,
    screenHeightPx: Float,
    density: Float,
    content: @Composable () -> Unit,
) {
    val enterProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        enterProgress.snapTo(0f)
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (WpMotion.APP_IN_MS * slowMoFactor).toInt().coerceAtLeast(160),
                easing = LinearEasing,
            ),
        )
    }

    val enterEased = WpMotion.wpLog(enterProgress.value, 10f)
    val enterRem = 1f - enterEased
    val exitEased = WpMotion.expEaseIn(exitProgress)

    val rotY = if (exitProgress > 0f) {
        WpMotion.TURN_OUT_DEG * exitEased
    } else {
        WpMotion.TURN_IN_DEG * enterRem
    }
    val sc = if (exitProgress > 0f) {
        1f - 0.16f * exitEased
    } else {
        1f - 0.16f * enterRem
    }
    val alpha = if (exitProgress > 0f) {
        if (exitProgress >= 0.96f) 0f else (1f - exitEased * 0.85f)
    } else {
        (0.15f + 0.85f * enterEased).coerceIn(0f, 1f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotY
                scaleX = sc
                scaleY = sc
                this.alpha = alpha
                transformOrigin = TransformOrigin(0f, 0.5f)
                cameraDistance = WpMotion.cameraDistanceDp(screenHeightPx, density)
            },
    ) {
        content()
    }
}

@Composable
private fun WpSettingsPivotScreen(
    selectedAccent: TileAccent,
    onSelectAccent: (TileAccent) -> Unit,
    parallaxEnabled: Boolean,
    hasCustomPhoto: Boolean,
    onToggleParallax: (Boolean) -> Unit,
    onChoosePhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    showGridOverlay: Boolean,
    onToggleGrid: (Boolean) -> Unit,
    slowMotion: Boolean,
    onToggleSlowMotion: (Boolean) -> Unit,
    onResetLayout: () -> Unit,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    var activeTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = scale.marginOuter),
    ) {
        Spacer(modifier = Modifier.height(scale.wp(12f)))
        SectionTitle("SETTINGS")
        Spacer(modifier = Modifier.height(scale.wp(4f)))

        Row(
            horizontalArrangement = Arrangement.spacedBy(scale.wp(26f)),
            verticalAlignment = Alignment.Bottom,
        ) {
            PageTitle(
                text = "system",
                color = if (activeTab == 0) theme.foreground else theme.disabled,
                modifier = Modifier.clickable { activeTab = 0 },
            )
            PageTitle(
                text = "apps",
                color = if (activeTab == 1) theme.foreground else theme.disabled,
                modifier = Modifier.clickable { activeTab = 1 },
            )
        }
        Spacer(modifier = Modifier.height(scale.wp(16f)))

        if (activeTab == 0) {
            WpToggle(
                title = "Start photo parallax",
                checked = parallaxEnabled,
                onCheckedChange = onToggleParallax,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(scale.wp(10f)),
                modifier = Modifier.padding(bottom = scale.wp(8f)),
            ) {
                Box(
                    modifier = Modifier
                        .border(scale.wp(2f), theme.foreground)
                        .clickable { onChoosePhoto() }
                        .padding(horizontal = scale.wp(14f), vertical = scale.wp(8f)),
                ) {
                    Text(
                        text = "choose photo",
                        color = theme.foreground,
                        fontFamily = SelawikRegular,
                        fontSize = scale.fontSmall,
                    )
                }
                if (hasCustomPhoto) {
                    Box(
                        modifier = Modifier
                            .border(scale.wp(2f), theme.subtle)
                            .clickable { onClearPhoto() }
                            .padding(horizontal = scale.wp(14f), vertical = scale.wp(8f)),
                    ) {
                        Text(
                            text = "clear photo",
                            color = theme.subtle,
                            fontFamily = SelawikRegular,
                            fontSize = scale.fontSmall,
                        )
                    }
                }
            }
            WpToggle(
                title = "Motion slow-mo (0.25x)",
                checked = slowMotion,
                onCheckedChange = onToggleSlowMotion,
            )
            WpToggle(
                title = "MetroGridHelper overlay",
                checked = showGridOverlay,
                onCheckedChange = onToggleGrid,
            )
            Spacer(modifier = Modifier.height(scale.wp(16f)))
            SectionTitle("ACCENT COLOR", color = theme.accent)
            Spacer(modifier = Modifier.height(scale.wp(10f)))

            TileAccent.entries.chunked(5).forEach { rowAccents ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = scale.wp(10f)),
                    horizontalArrangement = Arrangement.spacedBy(scale.wp(10f)),
                ) {
                    rowAccents.forEach { item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(scale.wp(48f))
                                .background(item.color)
                                .then(
                                    if (item == selectedAccent) {
                                        Modifier.border(scale.wp(3f), theme.foreground)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { onSelectAccent(item) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(scale.wp(16f)))
            Text(
                text = "active accent: ${selectedAccent.label}",
                color = theme.subtle,
                fontFamily = SelawikLight,
                fontSize = scale.fontNormal,
            )
            Spacer(modifier = Modifier.height(scale.wp(20f)))
            Box(
                modifier = Modifier
                    .border(scale.wp(2f), theme.foreground)
                    .clickable { onResetLayout() }
                    .padding(horizontal = scale.wp(16f), vertical = scale.wp(10f)),
            ) {
                Text(
                    text = "reset start layout",
                    color = theme.foreground,
                    fontFamily = SelawikRegular,
                    fontSize = scale.fontNormal,
                )
            }
            Spacer(modifier = Modifier.height(scale.wp(24f)))
        } else {
            SectionTitle("TARGET DEVICE", color = theme.accent)
            Spacer(modifier = Modifier.height(scale.wp(8f)))
            Text(
                text = "CMF Phone 1 (TetrisIND)\nNothing OS 4.1 • Android 16 (API 36)\n1080×2400 • 420 dpi • 120 Hz\nGrid: 3 medium cols (6 small cells)",
                color = theme.foreground,
                fontFamily = SelawikSemilight,
                fontSize = scale.fontMedium,
            )
            Spacer(modifier = Modifier.height(scale.wp(18f)))
            SectionTitle("MOTION ENGINE", color = theme.accent)
            Spacer(modifier = Modifier.height(scale.wp(8f)))
            Text(
                text = "FOV: 34° unified camera • Tilt: 14° (Log 10)\nTile exit: 88° left-edge swing\nPage exit: 80° swing + 110 ms black beat\nReturn: staggered 69.8° -> 0° (Log 10)\nTurnstile: 128 / 180 ms (33 ms stagger)",
                color = theme.foreground,
                fontFamily = SelawikSemilight,
                fontSize = scale.fontMedium,
            )
        }
        Spacer(modifier = Modifier.height(scale.scrollBottomPadding))
    }
}

@Composable
private fun DemoTurnstileScreen(
    title: String,
    slowMoFactor: Float,
    onBack: () -> Unit,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val density = LocalDensity.current.density
    val screenHeightPx = with(LocalDensity.current) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .padding(horizontal = scale.marginOuter),
    ) {
        Spacer(modifier = Modifier.height(scale.wp(12f)))
        WpProgressDots()
        Spacer(modifier = Modifier.height(scale.wp(12f)))
        SectionTitle("WP 8.1 PREVIEW")
        PageTitle(title)
        Spacer(modifier = Modifier.height(scale.wp(24f)))

        val rows = listOf(
            "turnstile arrival" to "swings in from behind on left edge (80° → 0°)",
            "press tilt test" to "tap and hold any row to lean toward finger",
            "bi-directional exit" to "tap back or start: page swings away, black beat, tiles return",
        )
        rows.forEachIndexed { idx, (head, sub) ->
            val rowAnim = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                delay((idx * WpMotion.ROW_STAGGER_MS * slowMoFactor).toLong())
                rowAnim.animateTo(
                    1f,
                    tween((WpMotion.ROW_IN_MS * slowMoFactor).toInt().coerceAtLeast(100)),
                )
            }
            val e = WpMotion.wpLog(rowAnim.value, 10f)
            WpTiltContainer(
                slowMoFactor = slowMoFactor,
                onTap = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = WpMotion.ROW_TURN_IN_DEG * (1f - e)
                        alpha = e
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        cameraDistance = WpMotion.cameraDistanceDp(screenHeightPx, density)
                    }
                    .padding(vertical = scale.wp(12f)),
            ) {
                Column {
                    Text(
                        text = head,
                        color = theme.foreground,
                        fontFamily = SelawikLight,
                        fontSize = scale.fontLarge,
                    )
                    Text(
                        text = sub,
                        color = theme.subtle,
                        fontFamily = SelawikRegular,
                        fontSize = scale.fontNormal,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionCenterPreviewScreen(
    slowMoFactor: Float,
    exitProgress: Float,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = LocalTileTheme.current
    val scale = LocalWpScale.current
    val shadeAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        shadeAnim.animateTo(
            1f,
            tween((WpMotion.SHADE_MS * slowMoFactor).toInt().coerceAtLeast(120)) { WpMotion.wpLog(it, 6f) },
        )
    }

    val vis = (shadeAnim.value * (1f - WpMotion.expEaseIn(exitProgress))).coerceIn(0f, 1f)
    val quickActions = listOf("wi-fi", "bluetooth", "rotate", "all settings")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141414))
            .graphicsLayer {
                translationY = -220f * (1f - vis)
                alpha = vis
            }
            .padding(horizontal = scale.wp(12f), vertical = scale.wp(16f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(scale.wp(8f)),
        ) {
            quickActions.forEach { label ->
                WpTiltContainer(
                    slowMoFactor = slowMoFactor,
                    onTap = { if (label == "all settings") onOpenSettings() },
                    modifier = Modifier
                        .weight(1f)
                        .height(scale.wp(86f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (label == "wi-fi" || label == "bluetooth") theme.accent else Color(0xFF2B2B2B))
                            .padding(scale.wp(8f)),
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontFamily = SelawikRegular,
                            fontSize = scale.wpSp(14f),
                            modifier = Modifier.align(Alignment.BottomStart),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(scale.wp(28f)))
        Text(
            text = "No notifications",
            color = theme.subtle,
            fontFamily = SelawikSemilight,
            fontSize = scale.fontMediumLarge,
            modifier = Modifier.padding(horizontal = scale.wp(8f)),
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(scale.wp(52f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "⌃  close action center",
                color = theme.accent,
                fontFamily = SelawikRegular,
                fontSize = scale.fontNormal,
            )
        }
    }
}
