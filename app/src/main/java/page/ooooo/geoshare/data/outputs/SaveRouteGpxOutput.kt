package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.writeToContentProvider
import page.ooooo.geoshare.data.formatters.GpxFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Points
import javax.inject.Inject

class SaveRouteGpxOutput @Inject constructor(
    private val coordinateConverter: CoordinateConverter,
) : PointsOutput.WithFile {
    override val category = OutputCategory.SAVE_FILE
    override val id = "SaveRouteGpxOutput"

    override fun getFilename(resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_save_gpx_filename,
            resources.getString(R.string.app_name),
            getTimestamp(),
        )

    override val mimeType = "text/xml"

    fun write(value: Points, writer: Appendable) {
        GpxFormatter.writeGpxRoute(coordinateConverter.toWGS84(value), writer)
    }

    override suspend fun execute(uri: Uri, value: Points, context: Context) = withContext(Dispatchers.IO) {
        context.writeToContentProvider(uri) {
            write(value, this)
        }
            .toActionResult()
    }

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_gpx_route_save)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.download_24px)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is SaveRouteGpxOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
