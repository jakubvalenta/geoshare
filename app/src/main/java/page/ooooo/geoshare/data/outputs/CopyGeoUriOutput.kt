package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.formatters.GeoUriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class CopyGeoUriOutput @Inject constructor(
    override val value: Point,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : BasicOutput<Point> {
    override val id = "CopyGeoUriOutput(value=$value)"
    override val category = OutputCategory.COPY_LINK
    override val smallIcon = ResourceIconDescriptor(R.drawable.language_24px)

    fun getText(value: Point) =
        GeoUriFormatter.formatGeoUriString(coordinateConverter.toWGS84(value), uriQuote = uriQuote)

    override suspend fun execute(context: Context) =
        context.copyToClipboard(getText(value)).toOutputResult()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, resources.getString(R.string.converter_geo_name))

    override fun getDescription() =
        getText(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as CopyGeoUriOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
