package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.openFileInApp
import page.ooooo.geoshare.data.formatters.GpxFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.log.Log
import java.io.File
import javax.inject.Inject

/**
 * Creates a GPX route starting at current device location and opens it in [activity].
 *
 * It's only useful for TomTom, because TomTom doesn't support geo: URIs.
 */
class OpenRouteOnePointGpxOutput @Inject constructor(
    override val value: Point,
    override val activity: FileActivity,
    private val coordinateConverter: CoordinateConverter,
    private val log: Log,
) : LocationActivityOutput<Point> {
    override val id = "OpenRouteOnePointGpxOutput(value=$value, activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val smallIcon = ResourceIconDescriptor(R.drawable.navigation_24px)

    fun write(location: Point, value: Point, writer: Appendable) {
        GpxFormatter.writeGpxRoute(coordinateConverter.toWGS84(persistentListOf(location, value)), writer)
    }

    override suspend fun execute(location: Point, context: Context) =
        File(context.filesDir, "routes").run {
            deleteRecursively()
            // Don't use a .gpx extension but use .xml instead, because that's what TomTom requires
            writeFile("${System.currentTimeMillis()}.xml") { write(location, value, this) }
                ?.let { file -> context.openFileInApp(file, activity.packageName, log) }
        }.toOutputResult(openedApp = true)

    override fun getPermissionText(resources: Resources) =
        resources.getString(
            R.string.output_gpx_location_permission,
            resources.getString(R.string.app_name),
        )

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_navigation)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenRouteOnePointGpxOutput
        return value == other.value && activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
