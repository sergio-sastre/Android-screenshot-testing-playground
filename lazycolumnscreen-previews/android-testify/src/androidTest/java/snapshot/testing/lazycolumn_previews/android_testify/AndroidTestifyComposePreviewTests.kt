package snapshot.testing.lazycolumn_previews.android_testify

import android.app.Activity
import android.content.res.Configuration.*
import android.graphics.Color
import android.view.View
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry.getInstrumentation
import com.google.testing.junit.testparameterinjector.TestParameter
import com.google.testing.junit.testparameterinjector.TestParameterInjector
import com.google.testing.junit.testparameterinjector.TestParameterValuesProvider
import dev.testify.annotation.ScreenshotInstrumentation
import dev.testify.core.TestifyConfiguration
import dev.testify.core.processor.capture.pixelCopyCapture
import dev.testify.scenario.ScreenshotScenarioRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import sergio.sastre.composable.preview.scanner.android.AndroidComposablePreviewScanner
import sergio.sastre.composable.preview.scanner.android.AndroidPreviewInfo
import sergio.sastre.composable.preview.scanner.android.device.DevicePreviewInfoParser
import sergio.sastre.composable.preview.scanner.android.device.domain.Navigation.BUTTONS
import sergio.sastre.composable.preview.scanner.android.device.domain.Navigation.GESTURE
import sergio.sastre.composable.preview.scanner.android.device.domain.Orientation
import sergio.sastre.composable.preview.scanner.android.screenshotid.AndroidPreviewScreenshotIdBuilder
import sergio.sastre.composable.preview.scanner.core.preview.ComposablePreview
import sergio.sastre.composable.preview.scanner.core.preview.getAnnotation
import sergio.sastre.composable.preview.scanner.core.scanner.config.classpath.Classpath
import sergio.sastre.composable.preview.scanner.core.scanner.config.classpath.SourceSet
import sergio.sastre.uitesting.android_testify.screenshotscenario.assertSame
import sergio.sastre.uitesting.android_testify.screenshotscenario.generateDiffs
import sergio.sastre.uitesting.android_testify.screenshotscenario.setContent
import sergio.sastre.uitesting.android_testify.screenshotscenario.waitForIdleSync
import sergio.sastre.uitesting.utils.activityscenario.ActivityScenarioForComposableRule
import sergio.sastre.uitesting.utils.activityscenario.ComposableConfigItem
import sergio.sastre.uitesting.utils.common.FontSizeScale
import sergio.sastre.uitesting.utils.common.UiMode
import sergio.sastre.uitesting.utils.testrules.animations.DisableAnimationsRule
import sergio.sastre.uitesting.utils.testrules.systemui.NavigationConfig
import sergio.sastre.uitesting.utils.testrules.systemui.StatusBarConfig
import sergio.sastre.uitesting.utils.testrules.systemui.SystemUiTestRule
import sergio.sastre.uitesting.utils.testrules.systemui.navigation.Navigation
import sergio.sastre.uitesting.utils.testrules.systemui.statusbar.ClockTime
import snapshot.testing.lazycolumn_previews.android_testify.utils.AndroidTestifyConfig
import sergio.sastre.uitesting.utils.common.Orientation as ComposableConfigOrientation

/**
 * Previews under "main" are automatically dumped into JSON files in androidTest assets before
 * running instrumentation tests via the Gradle task:
 *    ./gradlew :lazycolumnscreen-previews:android-testify:dumpPreviews
 *
 * Record or verify accordingly:
 * 1. Record:
 *    ./gradlew :lazycolumnscreen-previews:android-testify:screenshotRecord
 * 2. Verify:
 *    ./gradlew :lazycolumnscreen-previews:android-testify:screenshotTest
 *
 * With Gradle Managed Devices (API 27+)
 * 1. Record (saved under this module's build/outputs/managed_device_android_test_additional_output/...):
 *    ./gradlew :lazycolumnscreen-previews:android-testify:pixel3api30DebugAndroidTest -PuseTestStorage -PrecordModeGmd -Pandroid.testoptions.manageddevices.emulator.gpu=host
 * 2. Verify (copy recorded screenshots + assert):
 *  - Copy recorded screenshots in androidTest/assets -> https://ndtp.github.io/android-testify/docs/recipes/gmd
 *    ./gradlew :lazycolumnscreen-previews:android-testify:copyScreenshots -Pdevices=pixel3api30
 *  - Assert
 *    ./gradlew :lazycolumnscreen-previews:android-testify:pixel3api30DebugAndroidTest -PuseTestStorage -Pandroid.testoptions.manageddevices.emulator.gpu=host
 *
 * INFO: It uses emulator.gpu=host to avoid it fails when verifying screenshots with elevation on the same machine
 *
 * To run them using Android Orchestrator, add the following at the end of the command:
 * -PuseOrchestrator
 */

object ComposablePreviewProvider : TestParameterValuesProvider() {
    override fun provideValues(context: Context?): List<ComposablePreview<AndroidPreviewInfo>> =
        AndroidComposablePreviewScanner()
            .setTargetSourceSet(Classpath(SourceSet.MAIN))
            // The names of these files must match the ones dumped by the `dumpPreviews` Gradle task
            .scanFile(
                targetInputStream = getInstrumentation().context.assets.open("scan_result.json"),
                customPreviewsInfoInputStream = getInstrumentation().context.assets.open("custom_previews.json")
            )
            .includeAnnotationInfoForAllOf(AndroidTestifyConfig::class.java)
            .getPreviews()
}

object SystemUiPreviewRule {
    fun createFor(preview: ComposablePreview<AndroidPreviewInfo>): SystemUiTestRule {
        val navigation =
            when (DevicePreviewInfoParser.parse(preview.previewInfo.device)?.navigation) {
                BUTTONS -> Navigation.THREE_BUTTON
                GESTURE -> Navigation.GESTURAL
                null -> Navigation.GESTURAL
            }
        return SystemUiTestRule(
            navigationConfig = NavigationConfig(mode = navigation),
            statusBarConfig = StatusBarConfig(clockTime = ClockTime.from("10:00"))
        )
    }
}

object ActivityScenarioForComposablePreviewRule {
    fun createFor(preview: ComposablePreview<AndroidPreviewInfo>): ActivityScenarioForComposableRule {
        val uiMode = when (preview.previewInfo.uiMode and UI_MODE_NIGHT_MASK == UI_MODE_NIGHT_YES) {
            true -> UiMode.NIGHT
            false -> UiMode.DAY
        }

        val orientation =
            when (DevicePreviewInfoParser.parse(preview.previewInfo.device)?.orientation == Orientation.LANDSCAPE) {
                true -> ComposableConfigOrientation.LANDSCAPE
                false -> ComposableConfigOrientation.PORTRAIT
            }

        val locale = preview.previewInfo.locale
            .removePrefix("b+")
            .replace("+", "-")
            .replace("-r", "-")
            .ifBlank { "en" }

        val showSystemUi = preview.previewInfo.showSystemUi
        val backgroundColor = when (preview.previewInfo.showBackground) {
            true -> when (preview.previewInfo.backgroundColor != 0L) {
                true -> preview.previewInfo.backgroundColor.toInt()
                false -> Color.WHITE
            }
            false -> Color.TRANSPARENT
        }

        return ActivityScenarioForComposableRule(
            backgroundColor = backgroundColor,
            showStatusBar = showSystemUi,
            config = ComposableConfigItem(
                uiMode = uiMode,
                fontSize = FontSizeScale.Value(preview.previewInfo.fontScale),
                orientation = orientation,
                locale = locale
            )
        )
    }
}

object ScreenshotScenarioPreviewRule {
    fun createFor(preview: ComposablePreview<AndroidPreviewInfo>): ScreenshotScenarioRule =
        preview.getAnnotation<AndroidTestifyConfig>()?.let { config ->
            ScreenshotScenarioRule(configuration = TestifyConfiguration(exactness = config.exactness))
        } ?: ScreenshotScenarioRule()
}

/**
 * TestParameterInjector requires API 24+ to run with instrumented tests.
 * It throws java.lang.NoClassDefFoundError: com.google.common.cache.CacheBuilder in lower APIs.
 * Parameterized Runner is compatible with instrumented test of any API level
 */
@SdkSuppress(minSdkVersion = 24)
@RunWith(TestParameterInjector::class)
class AndroidTestifyComposePreviewTests(
    @TestParameter(valuesProvider = ComposablePreviewProvider::class)
    val preview: ComposablePreview<AndroidPreviewInfo>,
) {

    @get:Rule(order = 0)
    var disableAnimationsRule = DisableAnimationsRule()

    @get:Rule(order = 1)
    val systemUiRule = SystemUiPreviewRule.createFor(preview)

    @get:Rule(order = 2)
    val composableRule = ActivityScenarioForComposablePreviewRule.createFor(preview)

    @get:Rule(order = 3)
    var screenshotRule = ScreenshotScenarioPreviewRule.createFor(preview)

    @ScreenshotInstrumentation
    @Test
    fun snapPreview() {
        screenshotRule
            .withScenario(composableRule.activityScenario)
            .setScreenshotViewProvider {
                composableRule.setContent { preview() }.composeView
            }.configure {
                captureMethod = when (preview.previewInfo.showSystemUi) {
                    true -> { _: Activity, _: View? -> systemUiRule.drawFullScreenToBitmap() }
                    false -> { activity: Activity, targetView: View? -> pixelCopyCapture(activity, targetView) }
                }
            }
            .generateDiffs(true)
            .waitForIdleSync()
            .assertSame(
                name = AndroidPreviewScreenshotIdBuilder(preview)
                    .encodeUnsafeCharacters()
                    .build()
            )
    }
}
