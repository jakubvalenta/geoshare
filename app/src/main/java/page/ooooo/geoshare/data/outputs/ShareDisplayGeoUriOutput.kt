package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.openUriWithChooser
import page.ooooo.geoshare.data.formatters.GeoUriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class ShareDisplayGeoUriOutput @Inject constructor(
    override val value: Point,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : BasicOutput<Point> {
    override val id = "ShareDisplayGeoUriOutput(value=$value)"
    override val category = OutputCategory.SHARE_URI
    override val smallIcon = ResourceIconDescriptor(R.drawable.location_on_24px)

    fun getUriString() =
        GeoUriFormatter.formatGeoUriString(coordinateConverter.toWGS84(value), uriQuote = uriQuote)

    override suspend fun execute(context: Context) =
        context.openUriWithChooser(getUriString()).toOutputResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.share)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ShareDisplayGeoUriOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
