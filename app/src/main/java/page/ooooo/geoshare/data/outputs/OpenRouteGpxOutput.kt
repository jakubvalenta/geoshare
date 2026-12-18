package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.openFileInApp
import page.ooooo.geoshare.data.formatters.GpxFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.log.Log
import java.io.File
import javax.inject.Inject

class OpenRouteGpxOutput @Inject constructor(
    override val activity: FileActivity,
    private val coordinateConverter: CoordinateConverter,
    private val log: Log,
) : PointsOutput.WithoutLocation, Output.HasActivity<FileActivity> {
    override val category = OutputCategory.OPEN_APP
    override val id = "OpenRouteGpxOutput(activity=$activity)"

    fun write(value: Points, writer: Appendable) {
        GpxFormatter.writeGpxRoute(coordinateConverter.toWGS84(value), writer)
    }

    override suspend fun execute(value: Points, context: Context) =
        File(context.filesDir, "points").run {
            deleteRecursively()
            writeFile("${System.currentTimeMillis()}.gpx") { write(value, this) }
                ?.let { file -> context.openFileInApp(file, activity.packageName, log) }
        }.toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_gpx_route_open)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.route_24px)

    @Composable
    override fun automationLabel(appDetails: AppDetails) =
        stringResource(R.string.output_gpx_route_open_in, appDetails[activity.packageName]?.label.orEmpty())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenRouteGpxOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
