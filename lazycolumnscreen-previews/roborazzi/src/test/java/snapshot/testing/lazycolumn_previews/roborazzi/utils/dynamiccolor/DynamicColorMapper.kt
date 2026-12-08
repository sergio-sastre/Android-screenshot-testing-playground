package snapshot.testing.lazycolumn_previews.roborazzi.utils.dynamiccolor

import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.DynamicScheme

internal interface DynamicColorMapper {
    val minSdk: Int
    fun mapColors(lightScheme: DynamicScheme, darkScheme: DynamicScheme): Map<Int, Int>
}

private val MATERIAL_TONES = intArrayOf(100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0)

internal fun MutableMap<Int, Int>.putTonalPalette(
    palette: TonalPalette,
    resIds: IntArray,
) {
    for (i in MATERIAL_TONES.indices) {
        put(resIds[i], palette.tone(MATERIAL_TONES[i]))
    }
}
