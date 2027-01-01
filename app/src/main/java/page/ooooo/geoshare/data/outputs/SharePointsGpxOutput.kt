package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.openFileWithChooser
import page.ooooo.geoshare.data.formatters.GpxFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Points
import java.io.File
import javax.inject.Inject

class SharePointsGpxOutput @Inject constructor(
    override val value: Points,
    private val coordinateConverter: CoordinateConverter,
) : BasicOutput<Points> {
    override val id = "SharePointsGpxOutput(value=$value)"
    override val category = OutputCategory.SHARE_FILE
    override val smallIcon = ResourceIconDescriptor(R.drawable.route_24px)

    fun write(value: Points, writer: Appendable) {
        GpxFormatter.writeGpxPoints(coordinateConverter.toWGS84(value), writer)
    }

    override suspend fun execute(context: Context) =
        File(context.filesDir, "points").run {
            deleteRecursively()
            writeFile("${System.currentTimeMillis()}.gpx") {
                write(value, this)
            }
                ?.let { file -> context.openFileWithChooser(file) }
        }.toOutputResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_gpx_points_share)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SharePointsGpxOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
