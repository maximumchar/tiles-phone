package com.tiles.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.tiles.design.TileAccent
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * Lightweight local persistence for WP 8.1 Start layout, accent color & parallax wallpaper.
 * Uses SharedPreferences + org.json + filesDir JPEG; zero extra dependencies.
 */
object TileStore {
    private const val PREFS = "tiles_launcher_prefs"
    private const val KEY_TILES = "start_tiles_json"
    private const val KEY_ACCENT = "accent_name"
    private const val KEY_PARALLAX = "start_parallax_enabled"
    private const val WALLPAPER_FILE = "start_wallpaper.jpg"
    private const val COLS = 6

    fun loadParallaxEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_PARALLAX, false)

    fun saveParallaxEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PARALLAX, enabled)
            .apply()
    }

    fun getWallpaperFile(context: Context): File = File(context.filesDir, WALLPAPER_FILE)

    fun loadWallpaperBitmap(context: Context): Bitmap? {
        val file = getWallpaperFile(context)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun saveWallpaperFromUri(context: Context, uri: Uri): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > 1200) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return null
            FileOutputStream(getWallpaperFile(context)).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            bmp
        }.getOrNull()
    }

    fun clearWallpaper(context: Context) {
        runCatching { getWallpaperFile(context).delete() }
    }

    fun loadAccent(context: Context): TileAccent {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ACCENT, null)
        return TileAccent.entries.firstOrNull { it.name == name } ?: TileAccent.COBALT
    }

    fun saveAccent(context: Context, accent: TileAccent) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACCENT, accent.name)
            .apply()
    }

    fun loadTiles(context: Context): List<TileItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TILES, null) ?: return defaultWp81Tiles()
        return runCatching {
            val arr = JSONArray(raw)
            val result = ArrayList<TileItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val span = runCatching { TileSpan.valueOf(obj.getString("span")) }.getOrDefault(TileSpan.MEDIUM)
                val glyph = runCatching { TileGlyph.valueOf(obj.getString("glyph")) }.getOrDefault(TileGlyph.STORE)
                val color = if (obj.has("customColor") && !obj.isNull("customColor")) {
                    Color(obj.getInt("customColor"))
                } else {
                    null
                }
                val linesArr = obj.optJSONArray("liveBackLines")
                val lines = buildList {
                    if (linesArr != null) {
                        for (j in 0 until linesArr.length()) add(linesArr.getString(j))
                    }
                }
                result.add(
                    TileItem(
                        id = obj.getString("id"),
                        label = obj.getString("label"),
                        span = span,
                        col = obj.getInt("col"),
                        row = obj.getInt("row"),
                        glyph = glyph,
                        customColor = color,
                        count = obj.optInt("count", 0),
                        liveBackTitle = obj.optString("liveBackTitle").takeIf { it.isNotEmpty() },
                        liveBackLines = lines,
                        targetScreen = obj.optString("targetScreen", "settings"),
                        androidPackage = obj.optString("androidPackage").takeIf { it.isNotEmpty() },
                        isLiveFlip = obj.optBoolean("isLiveFlip", false),
                    ),
                )
            }
            if (result.isEmpty()) defaultWp81Tiles() else result
        }.getOrElse { defaultWp81Tiles() }
    }

    fun saveTiles(context: Context, tiles: List<TileItem>) {
        val arr = JSONArray()
        for (t in tiles) {
            val obj = JSONObject().apply {
                put("id", t.id)
                put("label", t.label)
                put("span", t.span.name)
                put("col", t.col)
                put("row", t.row)
                put("glyph", t.glyph.name)
                if (t.customColor != null) put("customColor", t.customColor.toArgb())
                put("count", t.count)
                if (t.liveBackTitle != null) put("liveBackTitle", t.liveBackTitle)
                put("liveBackLines", JSONArray(t.liveBackLines))
                put("targetScreen", t.targetScreen)
                if (t.androidPackage != null) put("androidPackage", t.androidPackage)
                put("isLiveFlip", t.isLiveFlip)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TILES, arr.toString())
            .apply()
    }

    fun resetTiles(context: Context): List<TileItem> {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_TILES)
            .apply()
        return defaultWp81Tiles()
    }

    fun cycleTileSpan(tiles: List<TileItem>, tileId: String): List<TileItem> {
        val updated = tiles.map { tile ->
            if (tile.id != tileId) {
                tile
            } else {
                val next = when (tile.span) {
                    TileSpan.SMALL -> TileSpan.MEDIUM
                    TileSpan.MEDIUM -> TileSpan.WIDE
                    TileSpan.WIDE -> TileSpan.SMALL
                }
                val clampedCol = tile.col.coerceIn(0, COLS - next.colSpan)
                tile.copy(span = next, col = clampedCol)
            }
        }
        return packCollisionFree(updated, priorityId = tileId)
    }

    fun moveTileRow(tiles: List<TileItem>, tileId: String, deltaRow: Int): List<TileItem> {
        val target = tiles.firstOrNull { it.id == tileId } ?: return tiles
        val nextRow = (target.row + deltaRow).coerceAtLeast(0)
        val updated = tiles.map {
            if (it.id == tileId) it.copy(row = nextRow) else it
        }
        return packCollisionFree(updated, priorityId = tileId)
    }

    fun moveTileTo(tiles: List<TileItem>, tileId: String, targetCol: Int, targetRow: Int): List<TileItem> {
        val updated = tiles.map { tile ->
            if (tile.id != tileId) {
                tile
            } else {
                val clampedCol = targetCol.coerceIn(0, COLS - tile.span.colSpan)
                val clampedRow = targetRow.coerceAtLeast(0)
                tile.copy(col = clampedCol, row = clampedRow)
            }
        }
        return packCollisionFree(updated, priorityId = tileId)
    }

    fun unpinTile(tiles: List<TileItem>, tileId: String): List<TileItem> {
        val remaining = tiles.filterNot { it.id == tileId }
        return packCollisionFree(remaining)
    }

    fun pinAppToStart(tiles: List<TileItem>, app: InstalledAppEntry): Pair<List<TileItem>, Boolean> {
        if (tiles.any { it.androidPackage == app.packageName }) {
            return tiles to false
        }
        val nextRow = (tiles.maxOfOrNull { it.row + it.span.rowSpan } ?: 0)
        val newTile = TileItem(
            id = "pkg_${app.packageName}",
            label = app.label.lowercase(),
            span = TileSpan.MEDIUM,
            col = 0,
            row = nextRow,
            glyph = TileGlyph.STORE,
            targetScreen = "app:${app.packageName}",
            androidPackage = app.packageName,
        )
        return packCollisionFree(tiles + newTile, priorityId = newTile.id) to true
    }

    /**
     * Resolves overlaps while preserving the user's intended placement as closely as possible.
     */
    fun packCollisionFree(tiles: List<TileItem>, priorityId: String? = null): List<TileItem> {
        val occupied = HashSet<Int>() // encoded row * COLS + col
        fun fits(row: Int, col: Int, span: TileSpan): Boolean {
            if (col < 0 || col + span.colSpan > COLS || row < 0) return false
            for (r in row until row + span.rowSpan) {
                for (c in col until col + span.colSpan) {
                    if (occupied.contains(r * COLS + c)) return false
                }
            }
            return true
        }
        fun mark(row: Int, col: Int, span: TileSpan) {
            for (r in row until row + span.rowSpan) {
                for (c in col until col + span.colSpan) {
                    occupied.add(r * COLS + c)
                }
            }
        }

        val sorted = tiles.sortedWith(
            compareBy<TileItem> { if (it.id == priorityId) 0 else 1 }
                .thenBy { it.row }
                .thenBy { it.col },
        )
        val placed = HashMap<String, TileItem>(sorted.size)
        for (tile in sorted) {
            val startCol = tile.col.coerceIn(0, COLS - tile.span.colSpan)
            var row = tile.row.coerceAtLeast(0)
            var col = startCol
            if (!fits(row, col, tile.span)) {
                var found = false
                // Try sliding right/left on the same row first, then drop down rows.
                for (tryRow in row until row + 40) {
                    for (tryCol in 0..(COLS - tile.span.colSpan)) {
                        if (fits(tryRow, tryCol, tile.span)) {
                            row = tryRow
                            col = tryCol
                            found = true
                            break
                        }
                    }
                    if (found) break
                }
            }
            mark(row, col, tile.span)
            placed[tile.id] = tile.copy(row = row, col = col)
        }
        return tiles.mapNotNull { placed[it.id] }
            .sortedWith(compareBy<TileItem> { it.row }.thenBy { it.col })
    }
}
