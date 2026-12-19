package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import android.net.Uri
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points

/**
 * Action is an [output] with the [value] ([Point] or [Points]) that's needed to execute it.
 *
 * For example a [CopyCoordsDecOutput] output with a [Point] value is an [Action], which copies the point to clipboard
 * when executed.
 *
 * There are several implementations of this interface which allow executing the [output] with more data than just a
 * [value]. See [BasicAction], [FileAction], [LocationAction], etc.
 */
sealed interface Action

/**
 * An [Action] that doesn't require any additional data.
 *
 * Example: Copy decimal coordinates, Open geo: URI in an installed map app
 */
interface BasicAction : Action {
    suspend fun execute(context: Context): ActionResult
}

/**
 * An [Action] that requires a content: [Uri] of a file to be executed.
 *
 * Example: Save GPX file
 */
interface FileAction : Action {
    val mimeType: String

    suspend fun execute(uri: Uri, context: Context): ActionResult

    fun getFilename(resources: Resources): String
}

/**
 * An [Action] that requires a current device location [Point] to be executed.
 *
 * Example: Share a route from current location to a point
 */
interface LocationAction : Action {
    suspend fun execute(location: Point, context: Context): ActionResult

    fun getPermissionText(resources: Resources): String
}

object NoopAction : BasicAction {
    override suspend fun execute(context: Context) = ActionResult.SUCCEEDED
}
