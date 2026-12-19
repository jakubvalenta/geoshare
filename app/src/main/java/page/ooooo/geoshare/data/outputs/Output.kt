package page.ooooo.geoshare.data.outputs

import android.content.res.Resources
import page.ooooo.geoshare.data.android.AppActivity
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points

enum class OutputCategory {
    NOOP,
    COPY_COORDS,
    COPY_LINK,
    COPY_NAME,
    OPEN_APP,
    SAVE_FILE,
    SAVE_TO_CONTACT,
    SHARE_FILE,
    SHARE_URI,
}

/**
 * Output describes an action that can be performed on a conversion result [T] ([Point] or [Points]).
 *
 * Example outputs:
 * - Copy decimal coordinates ([CopyCoordsDecOutput])
 * - Open geo: URI in an installed map app ([OpenDisplayGeoUriOutput])
 * - Save GPX file ([SavePointsGpxOutput])
 */
sealed interface Output<T> {
    /**
     * A unique id of the output and its parameters. It is used as a LazyList key, testTag, etc.
     */
    val id: String

    /**
     * The category of the output. It is used to choose success and error messages.
     */
    val category: OutputCategory

    /**
     * The icon of the output when it appears in a sheet or context menu.
     */
    val icon: IconDescriptor?

    val param: OutputParam get() = NoneOutputParam

    fun toAction(value: T): Action

    /**
     * Returns true if the output can be executed for the given [value] and should be visible in the UI.
     */
    @Suppress("SameReturnValue")
    fun isEnabled(value: T): Boolean = true

    fun getLabel(appDetails: AppDetails, resources: Resources): String

    fun getDescription(value: T): String? = null

    fun getAutomationLabel(appDetails: AppDetails, resources: Resources): String = getLabel(appDetails, resources)

    fun getAutomationDescription(resources: Resources): String? = null
}

sealed interface OutputParam

data class ActivityOutputParam(val activity: AppActivity) : OutputParam

data class LinkOutputParam(val link: Link) : OutputParam

object NoneOutputParam : OutputParam

interface PointOutput : Output<Point>

interface PointsOutput : Output<Points>

interface StringOutput : Output<String>
