package snapshot.testing.lazycolumn_previews.roborazzi.utils.dynamiccolor

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Wallpapers
import com.materialkolor.PaletteStyle
import com.materialkolor.ktx.toDynamicScheme

/**
 * Holds the active dynamic color scheme for Roborazzi tests and composes API-level mappers
 * for the current Robolectric SDK level.
 */
object DynamicColorRegistry {
    private val mappers: List<DynamicColorMapper> = listOf(
        Api31DynamicColorMapper,
        Api34DynamicColorMapper,
        Api35DynamicColorMapper,
    )

    private var colorMap: Map<Int, Int> = emptyMap()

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
        val activeMappers = mappers.filter { Build.VERSION.SDK_INT >= it.minSdk }
        if (seedColor == null || activeMappers.isEmpty()) {
            colorMap = emptyMap()
            return
        }
        val lightScheme = seedColor.toDynamicScheme(isDark = false, style = style)
        val darkScheme = seedColor.toDynamicScheme(isDark = true, style = style)
        colorMap = buildMap {
            activeMappers.forEach { putAll(it.mapColors(lightScheme, darkScheme)) }
        }
    }

    fun reset() {
        activeWallpaper = Wallpapers.NONE
    }

    fun getColor(id: Int): Int? = colorMap[id]
}
