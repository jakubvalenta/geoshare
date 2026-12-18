package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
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
    override val activity: UriActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput.WithoutLocation, Output.HasActivity<UriActivity> {
    override val category = OutputCategory.OPEN_APP
    override val id = "OpenDisplayGeoUriOutput(activity=$activity)"

    fun getUriString(value: Point) =
        GeoUriFormatter.formatGeoUriString(
            coordinateConverter.toSrs(value, activity.packageName.packageNameToSrs()),
            activity.packageName.packageNameToGeoUriFlavor(),
            uriQuote,
        )

    override suspend fun execute(value: Point, context: Context) =
        context.openUriInApp(getUriString(value), activity.packageName).toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_open_display)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.location_on_24px)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    @Composable
    override fun automationLabel(appDetails: AppDetails) =
        stringResource(R.string.conversion_succeeded_open_app_display, appDetails[activity.packageName]?.label.orEmpty())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenDisplayGeoUriOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
