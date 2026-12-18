package page.ooooo.geoshare.data.outputs

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import kotlinx.collections.immutable.persistentListOf
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.formatters.GpxFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

class SavePointGpxOutput @Inject constructor(
    private val coordinateConverter: CoordinateConverter,
) : SavePointFileOutput {
    override val category = OutputCategory.SAVE_FILE
    override val id = "SavePointGpxOutput"

    override fun getFilename(resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_save_gpx_filename,
            resources.getString(R.string.app_name),
            getTimestamp(),
        )

    override val mimeType = "text/xml"

    override fun write(value: Point, writer: Appendable) {
        GpxFormatter.writeGpxPoints(coordinateConverter.toWGS84(persistentListOf(value)), writer)
    }

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_gpx_point_save)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.download_24px)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is SavePointGpxOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
