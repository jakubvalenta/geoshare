package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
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
 * Creates a 'google.streetview:' URI, which some apps support to launch street view, and opens it in [activity].
 */
class OpenStreetViewGoogleUriOutput @Inject constructor(
    override val activity: UriActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput.WithoutLocation, Output.HasActivity<UriActivity> {
    override val category = OutputCategory.OPEN_APP
    override val id = "OpenStreetViewGoogleUriOutput(activity=$activity)"

    fun getUriString(value: Point) =
        GoogleMapsUriFormatter.formatStreetViewUriString(
            coordinateConverter.toSrs(value, activity.packageName.packageNameToSrs()),
            uriQuote,
        )

    override suspend fun execute(value: Point, context: Context) =
        context.openUriInApp(getUriString(value), activity.packageName).toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_open_street_view)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.streetview_24px)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    @Composable
    override fun automationLabel(appDetails: AppDetails) =
        stringResource(R.string.conversion_succeeded_open_app_street_view, appDetails[activity.packageName]?.label.orEmpty())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenStreetViewGoogleUriOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
