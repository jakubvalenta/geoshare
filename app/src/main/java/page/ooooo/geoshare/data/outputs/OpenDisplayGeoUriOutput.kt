package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.openUriInApp
import page.ooooo.geoshare.data.formatters.GeoUriFormatter
import page.ooooo.geoshare.data.formatters.packageNameToGeoUriFlavor
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.packageNameToSrs
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

/**
 * Creates a geo: URI and opens it in [activity]. It's the most important of all outputs.
 */
class OpenDisplayGeoUriOutput @Inject constructor(
    override val value: Point,
    override val activity: UriActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : ActivityOutput<Point> {
    override val id = "OpenDisplayGeoUriOutput(value=$value, activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val smallIcon = ResourceIconDescriptor(R.drawable.location_on_24px)

    fun getUriString() =
        GeoUriFormatter.formatGeoUriString(
            coordinateConverter.toSrs(value, activity.packageName.packageNameToSrs()),
            activity.packageName.packageNameToGeoUriFlavor(),
            uriQuote,
        )

    override suspend fun execute(context: Context) =
        context.openUriInApp(getUriString(), activity.packageName).toOutputResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_display)

    override fun getLargeIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.icon?.let { DrawableIconDescriptor(it) }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenDisplayGeoUriOutput
        return value == other.value && activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
