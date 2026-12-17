package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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
    override val activity: FileActivity,
    private val coordinateConverter: CoordinateConverter,
    private val log: Log,
) : PointOutput.WithLocation, Output.HasActivity<FileActivity>, Output.HasErrorText, Output.HasAutomationDelay,
    Output.HasAutomationErrorText {

    override val id = "OpenRouteOnePointGpxOutput(activity=$activity)"

    fun write(location: Point, value: Point, writer: Appendable) {
        GpxFormatter.writeGpxRoute(coordinateConverter.toWGS84(persistentListOf(location, value)), writer)
    }

    override suspend fun execute(location: Point?, value: Point, context: Context) =
        location?.let { location ->
            File(context.filesDir, "routes")
                // Don't use a .gpx extension but use .xml instead, because that's what TomTom requires
                .deleteAllAndWriteFile("${System.currentTimeMillis()}.xml") {
                    write(location, value, this)
                }?.let { file -> context.openFileInApp(file, activity.packageName, log) }
        }.toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) = stringResource(R.string.output_open_navigation)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    override fun getMenuIcon(appDetails: AppDetails) = ResourceIconDescriptor(R.drawable.navigation_24px)

    @Composable
    override fun permissionText() = stringResource(
        R.string.output_gpx_location_permission,
        stringResource(R.string.app_name),
    )

    @Composable
    override fun errorText(appDetails: AppDetails) = stringResource(
        R.string.conversion_succeeded_open_app_failed,
        appDetails[activity.packageName]?.label.orEmpty(),
    )

    @Composable
    override fun automationLabel(appDetails: AppDetails) = stringResource(
        R.string.conversion_succeeded_open_app_navigate_to, appDetails[activity.packageName]?.label.orEmpty()
    )

    @Composable
    override fun automationErrorText(appDetails: AppDetails) = stringResource(
        R.string.conversion_automation_open_app_failed, appDetails[activity.packageName]?.label.orEmpty()
    )

    @Composable
    override fun automationWaitingText(counterSec: Int, appDetails: AppDetails) = pluralStringResource(
        R.plurals.conversion_automation_open_app_waiting,
        counterSec,
        appDetails[activity.packageName]?.label.orEmpty(),
        counterSec,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenRouteOnePointGpxOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
