package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.openUriInApp
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

/**
 * Creates a Cartes IGN URL and opens it in [activity].
 *
 * We need this output, because Cartes IGN doesn't properly support geo: URIs.
 */
class OpenDisplayCartesIGNUrlOutput @Inject constructor(
    override val activity: UriActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput.WithoutLocation {
    override val id = "OpenDisplayCartesIGNUrlOutput(activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val icon = ResourceIconDescriptor(R.drawable.location_on_24px)

    fun getUriString(value: Point) =
        UriFormatter.formatUriString(
            coordinateConverter.toWGS84(value),
            "https://cartes-ign.ign.fr?lng={lon}&lat={lat}&z={z}",
            uriQuote = uriQuote,
        )

    override suspend fun execute(value: Point, context: Context) =
        getUriString(value)
            ?.let { uriString -> context.openUriInApp(uriString, activity.packageName) }
            .toActionResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_display)

    override fun getAutomationLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_display,
            appDetails[activity.packageName]?.label.orEmpty()
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenDisplayCartesIGNUrlOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
