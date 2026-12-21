package com.tiles.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Windows Phone 8.1 design tokens.
 * Source tags match docs/DESIGN_SPEC.md: [S] sourced, [M] measured, [R] recalled.
 */
enum class TileAccent(val label: String, val color: Color) {
    // Official WP 8 20-accent palette [S]
    LIME("lime", Color(0xFFA4C400)),
    GREEN("green", Color(0xFF60A917)),
    EMERALD("emerald", Color(0xFF008A00)),
    TEAL("teal", Color(0xFF00ABA9)),
    CYAN("cyan", Color(0xFF1BA1E2)),
    COBALT("cobalt", Color(0xFF0050EF)),
    INDIGO("indigo", Color(0xFF6A00FF)),
    VIOLET("violet", Color(0xFFAA00FF)),
    PINK("pink", Color(0xFFF472D0)),
    MAGENTA("magenta", Color(0xFFD80073)),
    CRIMSON("crimson", Color(0xFFA20025)),
    RED("red", Color(0xFFE51400)),
    ORANGE("orange", Color(0xFFFA6800)),
    AMBER("amber", Color(0xFFF0A30A)),
    YELLOW("yellow", Color(0xFFE3C800)),
    BROWN("brown", Color(0xFF825A2C)),
    OLIVE("olive", Color(0xFF6D8764)),
    STEEL("steel", Color(0xFF647687)),
    MAUVE("mauve", Color(0xFF76608A)),
    TAUPE("taupe", Color(0xFF87794E)),
}

@Immutable
data class TileThemeColors(
    val isDark: Boolean,
    val background: Color,
    val foreground: Color,
    val chrome: Color,
    val subtle: Color,
    val contrastBackground: Color,
    val contrastForeground: Color,
    val accent: Color,
    val disabled: Color,
    val semitransparent: Color,
)

fun wpDarkTheme(accent: Color = TileAccent.COBALT.color): TileThemeColors = TileThemeColors(
    isDark = true,
    // AMOLED black base [S: plan §2]; tile backgrounds use accent/brand, never pure #000000 [S]
    background = Color(0xFF000000),
    foreground = Color(0xFFFFFFFF),
    chrome = Color(0xFF1F1F1F),
    subtle = Color(0x99FFFFFF),
    contrastBackground = Color(0xFFFFFFFF),
    contrastForeground = Color(0xFF000000),
    accent = accent,
    disabled = Color(0x66FFFFFF),
    semitransparent = Color(0xAA000000),
)

fun wpLightTheme(accent: Color = TileAccent.COBALT.color): TileThemeColors = TileThemeColors(
    isDark = false,
    background = Color(0xFFFFFFFF),
    foreground = Color(0xFF000000),
    chrome = Color(0xFFDDDDDD),
    subtle = Color(0x66000000),
    contrastBackground = Color(0xFF000000),
    contrastForeground = Color(0xFFFFFFFF),
    accent = accent,
    disabled = Color(0x4C000000),
    semitransparent = Color(0xAAFFFFFF),
)

/**
 * Selawik font family (SIL OFL 1.1) — open-source Segoe-metric-compatible typeface.
 */
val SelawikFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.selawkl, weight = FontWeight.Light),
    Font(resId = R.font.selawksl, weight = FontWeight.W300),
    Font(resId = R.font.selawk, weight = FontWeight.Normal),
    Font(resId = R.font.selawksb, weight = FontWeight.SemiBold),
    Font(resId = R.font.selawkb, weight = FontWeight.Bold),
)

// Explicit named weight families so Light vs Semilight match WP 8.1 hierarchy cleanly.
val SelawikLight = FontFamily(Font(resId = R.font.selawkl, weight = FontWeight.Normal))
val SelawikSemilight = FontFamily(Font(resId = R.font.selawksl, weight = FontWeight.Normal))
val SelawikRegular = FontFamily(Font(resId = R.font.selawk, weight = FontWeight.Normal))
val SelawikSemibold = FontFamily(Font(resId = R.font.selawksb, weight = FontWeight.Normal))

/**
 * Fit-width 480-unit scaling helper [M-derived: 1080 / 480 = 2.25 px/unit on CMF Phone 1].
 */
@Immutable
class WpScale(val pxPerUnit: Float, private val dpPerPx: Float) {
    fun wp(units: Float): Dp = (units * pxPerUnit * dpPerPx).dp
    fun wpPx(units: Float): Float = units * pxPerUnit
    fun wpSp(units: Float): TextUnit = (units * pxPerUnit * dpPerPx).sp

    // Official WP 8.1 font size resources [S: docs/DESIGN_SPEC.md §3]
    val fontSmall: TextUnit get() = wpSp(18.667f)       // 14 pt
    val fontNormal: TextUnit get() = wpSp(20f)          // 15 pt (min body)
    val fontMedium: TextUnit get() = wpSp(22.667f)      // 17 pt
    val fontMediumLarge: TextUnit get() = wpSp(25.333f) // 19 pt
    val fontLarge: TextUnit get() = wpSp(32f)           // 24 pt
    val fontExtraLarge: TextUnit get() = wpSp(42.667f)  // 32 pt
    val fontExtraExtraLarge: TextUnit get() = wpSp(72f) // 54 pt (Title1)
    val fontHuge: TextUnit get() = wpSp(186.667f)       // 140 pt

    // Official grid & spacing tokens [S / R]
    val marginOuter: Dp get() = wp(24f)
    val marginInner: Dp get() = wp(12f)
    val scrollBottomPadding: Dp get() = wp(95f)
    val tileGap: Dp get() = wp(12f)
    val statusBarHeight: Dp get() = wp(32f)
    val navBarHeight: Dp get() = wp(56f)
}

@Composable
fun rememberWpScale(): WpScale {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    return remember(configuration.screenWidthDp, density.density) {
        val screenWidthPx = configuration.screenWidthDp * density.density
        val pxPerUnit = screenWidthPx / 480f
        WpScale(pxPerUnit = pxPerUnit, dpPerPx = 1f / density.density)
    }
}

val LocalTileTheme = staticCompositionLocalOf { wpDarkTheme() }
val LocalWpScale = staticCompositionLocalOf { WpScale(pxPerUnit = 2.25f, dpPerPx = 1f / 2.625f) }
