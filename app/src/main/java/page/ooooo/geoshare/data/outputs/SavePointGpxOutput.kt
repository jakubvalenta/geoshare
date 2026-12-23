package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import android.net.Uri
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.writeToContentProvider
import page.ooooo.geoshare.data.formatters.GpxFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

class SavePointGpxOutput @Inject constructor(
    override val value: Point,
    private val coordinateConverter: CoordinateConverter,
) : FileOutput<Point> {
    override val id = "SavePointGpxOutput(value=$value)"
    override val category = OutputCategory.SAVE_FILE
    override val smallIcon = ResourceIconDescriptor(R.drawable.download_24px)

    fun write(value: Point, writer: Appendable) {
        GpxFormatter.writeGpxPoints(coordinateConverter.toWGS84(persistentListOf(value)), writer)
    }

    override suspend fun execute(uri: Uri, context: Context) = withContext(Dispatchers.IO) {
        context.writeToContentProvider(uri) {
            write(value, this)
        }
            .toOutputResult()
    }

    override val mimeType = "text/xml"

    override fun getFilename(resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_save_gpx_filename,
            resources.getString(R.string.app_name),
            getTimestamp(),
        )

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_gpx_point_save)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SavePointGpxOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
