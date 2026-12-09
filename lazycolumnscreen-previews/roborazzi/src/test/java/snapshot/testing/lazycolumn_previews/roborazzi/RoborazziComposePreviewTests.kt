package snapshot.testing.lazycolumn_previews.roborazzi

import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterValuesProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestParameterInjector
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.GraphicsMode.Mode.NATIVE
import sergio.sastre.composable.preview.scanner.android.AndroidComposablePreviewScanner
import sergio.sastre.composable.preview.scanner.android.AndroidPreviewInfo
import sergio.sastre.composable.preview.scanner.android.screenshotid.AndroidPreviewScreenshotIdBuilder
import sergio.sastre.composable.preview.scanner.core.preview.ComposablePreview
import snapshot.testing.lazycolumn_previews.roborazzi.utils.RoborazziComposeOptionsMapper
import snapshot.testing.lazycolumn_previews.roborazzi.utils.RoborazziConfig
import snapshot.testing.lazycolumn_previews.roborazzi.utils.RoborazziOptionsMapper
import snapshot.testing.lazycolumn_previews.roborazzi.utils.dynamiccolor.DynamicColorRegistry
import snapshot.testing.lazycolumn_previews.roborazzi.utils.dynamiccolor.ShadowDynamicColorResources
import snapshot.testing.lazycolumn_previews.roborazzi.utils.filePath

/**
 * Record: ./gradlew :lazycolumnscreen-previews:roborazzi:recordRoborazziDebug
 * Verify: ./gradlew :lazycolumnscreen-previews:roborazzi:verifyRoborazziDebug
 *
 * AndroidComposablePreviewScanner reads only the previews in the "main" source
 *
 * INFO: You can also configure Roborazzi's plugin to automatically generate
 * screenshot tests out of @Previews without these Parameterized tests.
 * It currently supports Locale, UiMode, FontScale, Device, HeightDp, WidthDp, ShowBackground and BackgroundColor out of the box.
 * Check it here:
 * https://github.com/takahirom/roborazzi#generate-compose-preview-screenshot-tests
 *
 */

private val cachedPreviews: List<ComposablePreview<AndroidPreviewInfo>> by lazy {
    AndroidComposablePreviewScanner()
        .scanPackageTrees("snapshot.testing.lazycolumn_previews.roborazzi")
        .includeAnnotationInfoForAllOf(RoborazziConfig::class.java)
        .getPreviews()
}

object ComposablePreviewProviderApi35 : TestParameterValuesProvider() {
    override fun provideValues(context: Context?): List<ComposablePreview<AndroidPreviewInfo>> =
        // apiLevel default = -1 -> renders with 35
        cachedPreviews.filter { it.previewInfo.apiLevel < 28 || it.previewInfo.apiLevel == 35 }
}

object ComposablePreviewProviderApi31 : TestParameterValuesProvider() {
    override fun provideValues(context: Context?): List<ComposablePreview<AndroidPreviewInfo>> =
        cachedPreviews.filter { it.previewInfo.apiLevel == 31 }
}

object ComposablePreviewProviderApi30 : TestParameterValuesProvider() {
    override fun provideValues(context: Context?): List<ComposablePreview<AndroidPreviewInfo>> =
        cachedPreviews.filter { it.previewInfo.apiLevel == 30 }
}

@RunWith(RobolectricTestParameterInjector::class)
@Config(shadows = [ShadowDynamicColorResources::class])
class RoborazziComposePreviewTests {

    @OptIn(ExperimentalRoborazziApi::class)
    private fun snapshot(preview: ComposablePreview<AndroidPreviewInfo>) {
        DynamicColorRegistry.activeWallpaper = preview.previewInfo.wallpaper
        try {
            captureRoboImage(
                filePath = filePath(AndroidPreviewScreenshotIdBuilder(preview).build()),
                roborazziOptions = RoborazziOptionsMapper.createFor(preview),
                roborazziComposeOptions = RoborazziComposeOptionsMapper.createFor(preview)
            ) {
                preview()
            }
        } finally {
            DynamicColorRegistry.reset()
        }
    }
    
    @GraphicsMode(NATIVE)
    @Config(sdk = [35])
    @Test
    fun snapshotApi35(
        @TestParameter(valuesProvider = ComposablePreviewProviderApi35::class)
        preview: ComposablePreview<AndroidPreviewInfo>,
    ) {
        snapshot(preview)
    }

    @GraphicsMode(NATIVE)
    @Config(sdk = [31])
    @Test
    fun snapshotApi31(
        @TestParameter(valuesProvider = ComposablePreviewProviderApi31::class)
        preview: ComposablePreview<AndroidPreviewInfo>,
    ) {
        snapshot(preview)
    }

    @GraphicsMode(NATIVE)
    @Config(sdk = [30])
    @Test
    fun snapshotApi30(
        @TestParameter(valuesProvider = ComposablePreviewProviderApi30::class)
        preview: ComposablePreview<AndroidPreviewInfo>,
    ) {
        snapshot(preview)
    }
}