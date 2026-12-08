package snapshot.testing.lazycolumn_previews.roborazzi.utils.dynamiccolor

import android.content.res.Resources
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.RealObject
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowResources
import org.robolectric.util.ReflectionHelpers.ClassParameter

@Implements(Resources::class)
class ShadowDynamicColorResources : ShadowResources() {

    @RealObject
    lateinit var myRealResources: Resources

    @Implementation
    fun getColor(id: Int, theme: Resources.Theme?): Int {
        DynamicColorRegistry.getColor(id)?.let { return it }
        return Shadow.directlyOn(
            myRealResources,
            Resources::class.java,
            "getColor",
            ClassParameter(Int::class.javaPrimitiveType, id),
            ClassParameter(Resources.Theme::class.java, theme),
        )
    }

    @Implementation
    fun getColor(id: Int): Int {
        DynamicColorRegistry.getColor(id)?.let { return it }
        return Shadow.directlyOn(
            myRealResources,
            Resources::class.java,
            "getColor",
            ClassParameter(Int::class.javaPrimitiveType, id),
        )
    }
}
