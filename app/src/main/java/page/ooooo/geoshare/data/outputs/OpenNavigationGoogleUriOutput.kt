package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.openUriInApp
import page.ooooo.geoshare.data.formatters.GoogleMapsUriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.packageNameToSrs
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

/**
 * Creates a 'google.navigation:' URI, which many apps support to launch navigation, and opens it in [activity].
 */
class OpenNavigationGoogleUriOutput @Inject constructor(
    override val activity: UriActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput.WithoutLocation {
    override val id = "OpenNavigationGoogleUriOutput(activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val icon = ResourceIconDescriptor(R.drawable.navigation_24px)

    fun getUriString(value: Point) =
        GoogleMapsUriFormatter.formatNavigationUriString(
            coordinateConverter.toSrs(value, activity.packageName.packageNameToSrs()),
            uriQuote,
        )

    override suspend fun execute(value: Point, context: Context) =
        context.openUriInApp(getUriString(value), activity.packageName).toActionResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_navigation)

    override fun getAutomationLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_navigate_to,
            appDetails[activity.packageName]?.label.orEmpty()
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenNavigationGoogleUriOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
