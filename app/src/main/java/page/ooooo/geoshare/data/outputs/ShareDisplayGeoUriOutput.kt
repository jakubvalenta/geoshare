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
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput.WithoutLocation {
    override val id = "ShareDisplayGeoUriOutput"
    override val category = OutputCategory.SHARE_URI
    override val icon = ResourceIconDescriptor(R.drawable.location_on_24px)

    fun getUriString(value: Point) =
        GeoUriFormatter.formatGeoUriString(coordinateConverter.toWGS84(value), uriQuote = uriQuote)

    override suspend fun execute(value: Point, context: Context) =
        context.openUriWithChooser(getUriString(value)).toActionResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.share)

    override fun getAutomationLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.share)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is ShareDisplayGeoUriOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
