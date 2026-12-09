package snapshot.testing.lazycolumn_previews.roborazzi.utils.dynamiccolor

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Wallpapers
import com.materialkolor.PaletteStyle

/**
 * Holds the active dynamic color scheme for Roborazzi tests and composes API-level mappers
 * for the current Robolectric SDK level.
 */
object DynamicColorRegistry {
    private data class CacheKey(
        val sdkInt: Int,
        val seedColor: Color,
        val style: PaletteStyle,
    )

    private val mappers: List<DynamicColorMapper> = listOf(
        Api31DynamicColorMapper,
        Api34DynamicColorMapper,
        Api35DynamicColorMapper,
    )

    private val cache = mutableMapOf<CacheKey, Map<Int, Int>>()
    private var activeColorMap: Map<Int, Int> = emptyMap()

    var activeWallpaper: Int = Wallpapers.NONE
        set(value) {
            field = value
            val seedColor = when (value) {
                Wallpapers.RED_DOMINATED_EXAMPLE -> Color.Red
                Wallpapers.GREEN_DOMINATED_EXAMPLE -> Color.Green
                Wallpapers.BLUE_DOMINATED_EXAMPLE -> Color.Blue
                Wallpapers.YELLOW_DOMINATED_EXAMPLE -> Color.Yellow
                else -> null
            }
            setSeedColor(seedColor)
        }

    fun setSeedColor(seedColor: Color?, style: PaletteStyle = PaletteStyle.TonalSpot) {
        if (seedColor == null) {
            activeColorMap = emptyMap()
            return
        }
        val sdkInt = Build.VERSION.SDK_INT
        activeColorMap = cache.getOrPut(CacheKey(sdkInt, seedColor, style)) {
            val activeMappers = mappers.filter { sdkInt >= it.minSdk }
            if (activeMappers.isEmpty()) {
                emptyMap()
            } else {
                val schemes = DynamicSchemes(seedColor, style)
                buildMap {
                    activeMappers.forEach { putAll(it.mapColors(schemes)) }
                }
            }
        }
    }

    fun reset() {
        activeWallpaper = Wallpapers.NONE
    }

    fun getColor(id: Int): Int? = activeColorMap[id]
}
