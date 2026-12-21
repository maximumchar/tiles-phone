package com.tiles.launcher

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.tiles.design.TileAccent

enum class TileSpan(val colSpan: Int, val rowSpan: Int) {
    SMALL(1, 1),   // 1x1 cell on 6-cell grid
    MEDIUM(2, 2),  // 2x2 cells (3 across in WP 8.1 mode)
    WIDE(4, 2),    // 4x2 cells
}

enum class TileGlyph {
    PHONE,
    MESSAGING,
    BROWSER,
    MAIL,
    PEOPLE,
    PHOTOS,
    CALENDAR,
    CAMERA,
    MUSIC,
    SETTINGS,
    CLOCK,
    STORE,
    MAPS,
    NOTES,
    CALCULATOR,
    FILES,
}

@Immutable
data class TileItem(
    val id: String,
    val label: String,
    val span: TileSpan,
    val col: Int,
    val row: Int,
    val glyph: TileGlyph,
    val customColor: Color? = null,
    val count: Int = 0,
    val liveBackTitle: String? = null,
    val liveBackLines: List<String> = emptyList(),
    val targetScreen: String = "settings",
    val androidPackage: String? = null,
    val isLiveFlip: Boolean = false,
)

/**
 * Default WP 8.1 6-small-cell (3 medium columns) Start screen layout,
 * tuned for the CMF Phone 1's 1080×2400 (20:9) tall AMOLED screen.
 * Names are lowercase per WP 8.1 convention [R, verified against reference].
 */
fun defaultWp81Tiles(): List<TileItem> = listOf(
    // Row 0–1 (6 cells across = 2+2+2)
    TileItem(
        id = "phone",
        label = "phone",
        span = TileSpan.MEDIUM,
        col = 0,
        row = 0,
        glyph = TileGlyph.PHONE,
        count = 2,
        targetScreen = "demo:phone",
    ),
    TileItem(
        id = "messaging",
        label = "messaging",
        span = TileSpan.MEDIUM,
        col = 2,
        row = 0,
        glyph = TileGlyph.MESSAGING,
        count = 4,
        liveBackTitle = "messaging",
        liveBackLines = listOf("arjun", "are we testing the 8.1 build tonight?"),
        isLiveFlip = true,
        targetScreen = "demo:messaging",
    ),
    TileItem(
        id = "browser",
        label = "browser",
        span = TileSpan.SMALL,
        col = 4,
        row = 0,
        glyph = TileGlyph.BROWSER,
        targetScreen = "demo:browser",
    ),
    TileItem(
        id = "mail",
        label = "mail",
        span = TileSpan.SMALL,
        col = 5,
        row = 0,
        glyph = TileGlyph.MAIL,
        count = 1,
        targetScreen = "demo:mail",
    ),
    TileItem(
        id = "camera",
        label = "camera",
        span = TileSpan.SMALL,
        col = 4,
        row = 1,
        glyph = TileGlyph.CAMERA,
        androidPackage = "com.nothing.camera",
        targetScreen = "app:com.nothing.camera",
    ),
    TileItem(
        id = "clock",
        label = "alarms",
        span = TileSpan.SMALL,
        col = 5,
        row = 1,
        glyph = TileGlyph.CLOCK,
        targetScreen = "demo:alarms",
    ),

    // Row 2–3 (wide calendar + people)
    TileItem(
        id = "calendar",
        label = "calendar",
        span = TileSpan.WIDE,
        col = 0,
        row = 2,
        glyph = TileGlyph.CALENDAR,
        liveBackTitle = "calendar",
        liveBackLines = listOf("Monday 21", "10:00  build prototype"),
        isLiveFlip = true,
        targetScreen = "demo:calendar",
    ),
    TileItem(
        id = "people",
        label = "people",
        span = TileSpan.MEDIUM,
        col = 4,
        row = 2,
        glyph = TileGlyph.PEOPLE,
        liveBackTitle = "people",
        liveBackLines = listOf("what's new", "4 contacts active"),
        isLiveFlip = true,
        targetScreen = "demo:people",
    ),

    // Row 4–5 (photos + settings + music)
    TileItem(
        id = "photos",
        label = "photos",
        span = TileSpan.MEDIUM,
        col = 0,
        row = 4,
        glyph = TileGlyph.PHOTOS,
        customColor = TileAccent.STEEL.color,
        liveBackTitle = "photos",
        liveBackLines = listOf("camera roll", "128 recent shots"),
        isLiveFlip = true,
        targetScreen = "demo:photos",
    ),
    TileItem(
        id = "music",
        label = "music",
        span = TileSpan.MEDIUM,
        col = 2,
        row = 4,
        glyph = TileGlyph.MUSIC,
        customColor = TileAccent.ORANGE.color,
        liveBackTitle = "now playing",
        liveBackLines = listOf("night drive", "synth collective"),
        isLiveFlip = true,
        targetScreen = "demo:music",
    ),
    TileItem(
        id = "settings",
        label = "settings",
        span = TileSpan.MEDIUM,
        col = 4,
        row = 4,
        glyph = TileGlyph.SETTINGS,
        targetScreen = "settings",
    ),

    // Row 6–7 (wide maps + utility tiles — fills 20:9 tall screen naturally)
    TileItem(
        id = "maps",
        label = "maps",
        span = TileSpan.WIDE,
        col = 0,
        row = 6,
        glyph = TileGlyph.MAPS,
        customColor = TileAccent.EMERALD.color,
        liveBackTitle = "maps",
        liveBackLines = listOf("nearby", "clear traffic"),
        isLiveFlip = false,
        targetScreen = "demo:maps",
    ),
    TileItem(
        id = "store",
        label = "apps",
        span = TileSpan.MEDIUM,
        col = 4,
        row = 6,
        glyph = TileGlyph.STORE,
        customColor = TileAccent.GREEN.color,
        targetScreen = "all_apps",
    ),

    // Row 8–9 (fill full 6-col width cleanly — zero empty holes)
    TileItem(
        id = "notes",
        label = "notes",
        span = TileSpan.MEDIUM,
        col = 0,
        row = 8,
        glyph = TileGlyph.NOTES,
        customColor = TileAccent.MAUVE.color,
        targetScreen = "demo:notes",
    ),
    TileItem(
        id = "calculator",
        label = "calculator",
        span = TileSpan.SMALL,
        col = 2,
        row = 8,
        glyph = TileGlyph.CALCULATOR,
        targetScreen = "demo:calculator",
    ),
    TileItem(
        id = "files",
        label = "files",
        span = TileSpan.SMALL,
        col = 3,
        row = 8,
        glyph = TileGlyph.FILES,
        customColor = TileAccent.AMBER.color,
        targetScreen = "demo:files",
    ),
    TileItem(
        id = "recorder",
        label = "recorder",
        span = TileSpan.SMALL,
        col = 2,
        row = 9,
        glyph = TileGlyph.MUSIC,
        customColor = TileAccent.CRIMSON.color,
        targetScreen = "demo:recorder",
    ),
    TileItem(
        id = "games",
        label = "games",
        span = TileSpan.SMALL,
        col = 3,
        row = 9,
        glyph = TileGlyph.STORE,
        customColor = TileAccent.GREEN.color,
        targetScreen = "demo:games",
    ),
    TileItem(
        id = "weather",
        label = "weather",
        span = TileSpan.MEDIUM,
        col = 4,
        row = 8,
        glyph = TileGlyph.BROWSER,
        customColor = TileAccent.CYAN.color,
        liveBackTitle = "weather",
        liveBackLines = listOf("26°", "partly cloudy"),
        isLiveFlip = true,
        targetScreen = "demo:weather",
    ),
)

@Immutable
data class InstalledAppEntry(
    val label: String,
    val packageName: String,
)
