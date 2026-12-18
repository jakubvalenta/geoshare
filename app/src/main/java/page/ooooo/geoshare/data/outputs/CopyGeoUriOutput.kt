package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.formatters.GeoUriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class CopyGeoUriOutput @Inject constructor(
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput.WithoutLocation {
    override val category = OutputCategory.COPY_LINK
    override val id = "CopyGeoUriOutput"

    fun getText(value: Point) =
        GeoUriFormatter.formatGeoUriString(coordinateConverter.toWGS84(value), uriQuote = uriQuote)

    override suspend fun execute(value: Point, context: Context) =
        context.copyToClipboard(getText(value)).toActionResult()

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.conversion_succeeded_copy_link, stringResource(R.string.converter_geo_name))

    override fun getDescription(value: Point) =
        getText(value)

    override fun getIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.language_24px)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.location_on_24px)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is CopyGeoUriOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
