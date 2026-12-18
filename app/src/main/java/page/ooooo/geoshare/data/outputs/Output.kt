package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import android.net.Uri
import androidx.compose.runtime.Composable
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

sealed interface Output<T> {
    /**
     * A unique id of the output and its parameters. Used as a LazyList key, testTag, etc.
     */
    val id: String

    val category: OutputCategory

    fun toAction(value: T): Action<T>

    /**
     * Returns true if the output can be executed for the given [value] and should be visible in the UI.
     */
    @Suppress("SameReturnValue")
    fun isEnabled(value: T): Boolean = true

    @Composable
    fun label(appDetails: AppDetails): String

    fun getDescription(value: T): String? = null

    fun getMenuIcon(appDetails: AppDetails): IconDescriptor?

    fun getIcon(appDetails: AppDetails): IconDescriptor? = getMenuIcon(appDetails)

    @Composable
    fun automationLabel(appDetails: AppDetails): String = label(appDetails)

    @Composable
    fun automationDescription(): String? = null

    interface HasActivity<T : AppActivity> {
        @Suppress("EmptyMethod")
        val activity: T
    }
}

sealed interface PointOutput : Output<Point> {
    /**
     * Output that takes a single [Point].
     *
     * Example: Copy point coordinates, Open point in an app
     */
    sealed interface WithoutLocation : PointOutput {
        suspend fun execute(value: Point, context: Context): ActionResult

        override fun toAction(value: Point) = BasicAction.WithPoint(value, this)
    }

    /**
     * Output that takes a single [Point] and a file writer.
     *
     * Example: Save a route from current location to a point as GPX
     */
    sealed interface WithFile : PointOutput {
        fun getFilename(resources: Resources): String

        val mimeType: String

        @Suppress("SameReturnValue")
        suspend fun execute(uri: Uri, value: Point, context: Context): ActionResult

        override fun toAction(value: Point) = FileAction.WithPoint(value, this)
    }

    /**
     * Output that takes a single [Point] and current device location.
     *
     * Example: Share a route from current location to a point
     */
    sealed interface WithLocation : PointOutput {
        suspend fun execute(location: Point?, value: Point, context: Context): ActionResult

        override fun toAction(value: Point) = LocationAction.WithPoint(value, this)

        @Composable
        fun permissionText(): String
    }
}

sealed interface PointsOutput : Output<Points> {
    /**
     * Output that takes a [Point] list.
     *
     * Example: Open GPX route in an app
     */
    sealed interface WithoutLocation : PointsOutput {
        suspend fun execute(value: Points, context: Context): ActionResult

        override fun toAction(value: Points) = BasicAction.WithPoints(value, this)
    }

    /**
     * Output that takes a [Point] list and a file writer.
     *
     * Example: Save points as GPX
     */
    sealed interface WithFile : PointsOutput {
        fun getFilename(resources: Resources): String

        val mimeType: String

        @Suppress("SameReturnValue")
        suspend fun execute(uri: Uri, value: Points, context: Context): ActionResult

        override fun toAction(value: Points) = FileAction.WithPoints(value, this)
    }

    /**
     * Output that takes a [Point] list and current device location.
     *
     * Example: Share route from current location to last point
     */
    sealed interface WithLocation : PointsOutput {
        suspend fun execute(location: Point?, value: Points, context: Context): ActionResult

        override fun toAction(value: Points) = LocationAction.WithPoints(value, this)

        @Composable
        fun permissionText(): String
    }
}

sealed interface StringOutput : Output<String> {
    override fun toAction(value: String) = BasicAction.WithString(value, this)

    suspend fun execute(value: String, context: Context): ActionResult
}

fun Output<*>.toAction(point: Point, points: Points, source: String): Action<*> =
    when (this) {
        is PointOutput -> toAction(point)
        is PointsOutput -> toAction(points)
        is StringOutput -> toAction(source)
    }

fun Output<*>.isEnabled(point: Point, points: Points, source: String): Boolean =
    when (this) {
        is PointOutput -> isEnabled(point)
        is PointsOutput -> isEnabled(points)
        is StringOutput -> isEnabled(source)
    }
