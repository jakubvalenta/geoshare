package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.formatters.CoordinateFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

class CopyCoordsDecOutput @Inject constructor(
    override val value: Point,
    private val coordinateConverter: CoordinateConverter,
) : BasicOutput<Point> {
    override val id = "CopyCoordsDecOutput(value=$value)"
    override val category = OutputCategory.COPY_COORDS
    override val smallIcon = ResourceIconDescriptor(R.drawable.content_copy_24px)

    fun getText(value: Point) =
        CoordinateFormatter.formatDecCoords(coordinateConverter.toWGS84(value))

    override suspend fun execute(context: Context) =
        context.copyToClipboard(getText(value)).toOutputResult()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_coordinates)

    override fun getDescription() =
        getText(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as CopyCoordsDecOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
