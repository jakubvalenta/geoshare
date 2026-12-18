package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.formatters.CoordinateFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.WGS84Point
import javax.inject.Inject

class CopyCoordsDegMinSecOutput @Inject constructor(
    private val coordinateConverter: CoordinateConverter,
) : PointOutput.WithoutLocation {
    override val category = OutputCategory.COPY_COORDS
    override val id = "CopyCoordsDegMinSecOutput"

    fun getText(value: Point) =
        CoordinateFormatter.formatDegMinSecCoords(coordinateConverter.toWGS84(value))

    override suspend fun execute(value: Point, context: Context) =
        context.copyToClipboard(getText(value)).toActionResult()

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.conversion_succeeded_copy_coordinates)

    override fun getDescription(value: Point) =
        getText(value)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.content_copy_24px)

    @Composable
    override fun automationDescription() =
        CoordinateFormatter.formatDegMinSecCoords(WGS84Point.Kilimanjaro)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is CopyCoordsDegMinSecOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
