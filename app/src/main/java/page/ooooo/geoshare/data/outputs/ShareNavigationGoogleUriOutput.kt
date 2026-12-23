package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.openUriWithChooser
import page.ooooo.geoshare.data.formatters.GoogleMapsUriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class ShareNavigationGoogleUriOutput @Inject constructor(
    override val value: Point,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : BasicOutput<Point> {
    override val id = "ShareNavigationGoogleUriOutput(value=$value)"
    override val category = OutputCategory.SHARE_URI
    override val smallIcon = ResourceIconDescriptor(R.drawable.navigation_24px)

    fun getUriString() =
        GoogleMapsUriFormatter.formatNavigationUriString(coordinateConverter.toWGS84(value), uriQuote)

    override suspend fun execute(context: Context) =
        context.openUriWithChooser(getUriString()).toOutputResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_navigation)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ShareNavigationGoogleUriOutput
        return value == other.value
    }

    override fun hashCode() = javaClass.hashCode()
}
