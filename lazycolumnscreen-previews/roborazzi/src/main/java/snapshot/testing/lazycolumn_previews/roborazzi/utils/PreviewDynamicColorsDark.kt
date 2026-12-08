package snapshot.testing.lazycolumn_previews.roborazzi.utils

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers

@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Red Dark", wallpaper = Wallpapers.RED_DOMINATED_EXAMPLE, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Blue Dark", wallpaper = Wallpapers.BLUE_DOMINATED_EXAMPLE, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Green Dark", wallpaper = Wallpapers.GREEN_DOMINATED_EXAMPLE, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "Yellow Dark", wallpaper = Wallpapers.YELLOW_DOMINATED_EXAMPLE, uiMode = UI_MODE_NIGHT_YES)
annotation class PreviewDynamicColorsDark
