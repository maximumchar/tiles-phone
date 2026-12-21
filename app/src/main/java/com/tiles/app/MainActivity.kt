package com.tiles.app

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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
import com.tiles.launcher.defaultWp81Tiles
import com.tiles.launcher.WpNavigationBar

sealed interface ShellRoute {
    data object Start : ShellRoute
    data object AllApps : ShellRoute
    data object Settings : ShellRoute
    data object ActionCenter : ShellRoute
    data class DemoPage(val name: String) : ShellRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val installedApps = queryLaunchableApps()

        setContent {
            var accent by remember { mutableStateOf(TileAccent.COBALT) }
            var showGridOverlay by remember { mutableStateOf(false) }
            var slowMotion by remember { mutableStateOf(false) }
            var route by remember { mutableStateOf<ShellRoute>(ShellRoute.Start) }
            var launchRevision by remember { mutableIntStateOf(0) }

            val slowMoFactor = if (slowMotion) 4.0f else 1.0f
            val theme = remember(accent) { wpDarkTheme(accent.color) }
            val scale = rememberWpScale()
            val tiles = remember { defaultWp81Tiles() }

            fun goStart() {
                if (route != ShellRoute.Start) {
                    route = ShellRoute.Start
                    launchRevision++
                }
            }

            BackHandler(enabled = route != ShellRoute.Start) { goStart() }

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
                        // Top WP 8.1 compact status strip (real system status bar stays above in Layer A)
                        WpCompactHeader(
                            showGridOverlay = showGridOverlay,
                            slowMotion = slowMotion,
                            onOpenActionCenter = { route = ShellRoute.ActionCenter },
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
                                    TurnstilePageContainer(slowMoFactor = slowMoFactor) {
                                        AllAppsScreen(
                                            apps = installedApps,
                                            slowMoFactor = slowMoFactor,
                                            onLaunchApp = { launchPackage(it.packageName) },
                                            onBack = { goStart() },
                                        )
                                    }
                                }

                                ShellRoute.Settings -> {
                                    TurnstilePageContainer(slowMoFactor = slowMoFactor) {
                                        WpSettingsPivotScreen(
                                            selectedAccent = accent,
                                            onSelectAccent = { accent = it },
                                            showGridOverlay = showGridOverlay,
                                            onToggleGrid = { showGridOverlay = it },
                                            slowMotion = slowMotion,
                                            onToggleSlowMotion = { slowMotion = it },
                                        )
                                    }
                                }

                                ShellRoute.ActionCenter -> {
                                    ActionCenterPreviewScreen(
                                        slowMoFactor = slowMoFactor,
                                        onOpenSettings = { route = ShellRoute.Settings },
                                        onDismiss = { goStart() },
                                    )
                                }

                                is ShellRoute.DemoPage -> {
                                    TurnstilePageContainer(slowMoFactor = slowMoFactor) {
                                        DemoTurnstileScreen(
                                            title = current.name,
                                            slowMoFactor = slowMoFactor,
                                            onBack = { goStart() },
                                        )
                                    }
                                }
                            }

                            if (showGridOverlay) {
                                WpGridDebugOverlay()
                            }
                        }

                        WpNavigationBar(
                            onBack = { goStart() },
                            onStart = { goStart() },
                            onSearch = { route = ShellRoute.AllApps },
                        )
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
            .clickable { onOpenActionCenter() }
            .padding(horizontal = scale.wp(12f), vertical = scale.wp(4f)),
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
            fontSize = scale.wpSp(13f),
        )
        Text(
            text = "action center ▾",
            color = theme.subtle,
            fontFamily = SelawikRegular,
            fontSize = scale.wpSp(13f),
        )
    }
}

/**
 * Turnstile page arrival matching ztOS (swings in from behind on left edge, 80 deg -> 0 deg).
 */
@Composable
private fun TurnstilePageContainer(
    slowMoFactor: Float,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current.density
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (WpMotion.APP_IN_MS * slowMoFactor).toInt().coerceAtLeast(180),
                easing = LinearEasing,
            ),
        )
    }

    val eased = WpMotion.launchBezier(progress.value)
    val rem = 1f - eased

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = WpMotion.TURN_IN_DEG * rem
                scaleX = 1f - 0.14f * rem
                scaleY = 1f - 0.14f * rem
                alpha = (0.15f + 0.85f * eased).coerceIn(0f, 1f)
                transformOrigin = TransformOrigin(0f, 0.5f)
                cameraDistance = WpMotion.cameraDistanceDp(1800f, density)
            },
    ) {
        content()
    }
}

/**
 * WP 8.1 Settings Pivot ("system" / "applications") with Accent Picker,
 * MetroGridHelper debug overlay switch, and ztOS-style Slow Motion toggle.
 */
@Composable
private fun WpSettingsPivotScreen(
    selectedAccent: TileAccent,
    onSelectAccent: (TileAccent) -> Unit,
    showGridOverlay: Boolean,
    onToggleGrid: (Boolean) -> Unit,
    slowMotion: Boolean,
    onToggleSlowMotion: (Boolean) -> Unit,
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

        // Pivot header row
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

            // 5×4 official WP 8 20-accent swatch grid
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
                text = "FOV: 34° • Tilt: 14° (Log 10 release)\nTile exit: 88° left-edge swing\nRow stagger: 50 ms bottom-up\nTapped tile linger: 80 ms\nTurnstile: 128 / 180 ms (33 ms stagger)",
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
            "live-tile exit" to "tap back or start to reverse the tile swing",
        )
        rows.forEachIndexed { idx, (head, sub) ->
            val rowAnim = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay((idx * WpMotion.ROW_STAGGER_MS * slowMoFactor).toLong())
                rowAnim.animateTo(
                    1f,
                    tween((WpMotion.ROW_IN_MS * slowMoFactor).toInt().coerceAtLeast(100)),
                )
            }
            val e = WpMotion.launchBezier(rowAnim.value)
            WpTiltContainer(
                slowMoFactor = slowMoFactor,
                onTap = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = WpMotion.ROW_TURN_IN_DEG * (1f - e)
                        alpha = e
                        transformOrigin = TransformOrigin(0f, 0.5f)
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

    val quickActions = listOf("wi-fi", "bluetooth", "rotate", "all settings")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141414))
            .graphicsLayer {
                translationY = -120f * (1f - shadeAnim.value)
                alpha = shadeAnim.value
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
                .height(scale.wp(48f))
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
