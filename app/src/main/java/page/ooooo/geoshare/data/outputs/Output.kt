package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import android.net.Uri
import page.ooooo.geoshare.data.android.AppActivity
import page.ooooo.geoshare.data.android.AppDetails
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

enum class OutputResult {
    SUCCEEDED,
    SUCCEEDED_AND_OPENED_APP,
    FAILED,
}

fun Boolean?.toOutputResult(openedApp: Boolean = false): OutputResult =
    if (this == true) {
        if (openedApp) {
            OutputResult.SUCCEEDED_AND_OPENED_APP
        } else {
            OutputResult.SUCCEEDED
        }
    } else {
        OutputResult.FAILED
    }

/**
 * Output describes an action that can be executed on a value ([Point] or [Points]).
 *
 * Example: copy decimal coordinates, open geo: URI in an app, save GPX file.
 *
 * The sub-interfaces [BasicOutput], [ActivityOutput], [FileOutput], [LocationActivityOutput], etc. describe which
 * additional data is required for the execution. For example [FileOutput] requires a `content:` URI of a file, and
 * [LocationActivityOutput] requires the current device location.
 */
sealed interface Output<V> {
    /**
     * A unique id of the output and its parameters. It is used as a LazyList key, testTag, etc.
     */
    val id: String

    /**
     * The category of the output. It is used to choose success and error messages.
     */
    val category: OutputCategory

    /**
     * The icon of the output when it appears in a context menu.
     */
    val smallIcon: IconDescriptor?

    /**
     * The value to execute the output on, such as a [Point] or [Points].
     */
    val value: V

    /**
     * Returns true if the output can be executed on its value and should thus be visible in the UI.
     */
    @Suppress("SameReturnValue")
    fun isEnabled(): Boolean = true

    fun getLabel(appDetails: AppDetails, resources: Resources): String

    fun getDescription(): String? = null

    fun getLargeIcon(appDetails: AppDetails): IconDescriptor? = smallIcon
}

/**
 * An [Output] that doesn't require any additional data.
 *
 * Example: Copy decimal coordinates
 */
interface BasicOutput<V> : Output<V> {
    suspend fun execute(context: Context): OutputResult
}

/**
 * An [Output] that requires an [AppActivity].
 *
 * Example: Open geo: URI in an installed map app
 */
interface ActivityOutput<V> : Output<V> {
    suspend fun execute(context: Context): OutputResult

    val activity: AppActivity

    override fun getLargeIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.icon?.let { DrawableIconDescriptor(it) }
}

/**
 * An [Output] that requires a `content:` [Uri] of a file.
 *
 * Example: Save GPX file
 */
interface FileOutput<V> : Output<V> {
    suspend fun execute(uri: Uri, context: Context): OutputResult

    val mimeType: String

    fun getFilename(resources: Resources): String
}

/**
 * An [Output] that requires the current device location as a [Point] and a [AppActivity]
 *
 * Example: Open a route from the current location to a point in an installed map app
 */
interface LocationActivityOutput<V> : Output<V> {
    suspend fun execute(location: Point, context: Context): OutputResult

    val activity: AppActivity

    fun getPermissionText(resources: Resources): String

    override fun getLargeIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.icon?.let { DrawableIconDescriptor(it) }
}
