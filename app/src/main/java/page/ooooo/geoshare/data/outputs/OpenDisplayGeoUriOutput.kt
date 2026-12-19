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
    activity: UriActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput {
    override val id = "OpenDisplayGeoUriOutput(activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val icon = ResourceIconDescriptor(R.drawable.location_on_24px)
    override val param = ActivityOutputParam(activity)

    fun getUriString(value: Point) =
        GeoUriFormatter.formatGeoUriString(
            coordinateConverter.toSrs(value, param.activity.packageName.packageNameToSrs()),
            param.activity.packageName.packageNameToGeoUriFlavor(),
            uriQuote,
        )

    override fun toAction(value: Point) = object : BasicAction {
        override suspend fun execute(context: Context) =
            context.openUriInApp(getUriString(value), param.activity.packageName).toActionResult(openedApp = true)
    }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_display)

    override fun getAutomationLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_display,
            appDetails[param.activity.packageName]?.label.orEmpty()
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenDisplayGeoUriOutput
        return param == other.param
    }

    override fun hashCode() = param.hashCode()
}
