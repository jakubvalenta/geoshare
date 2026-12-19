package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.startActivityOrFalse
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

/**
 * Creates an explicit Intent for the Igo app and launches it in [activity].
 */
class OpenIgoOutput @Inject constructor(
    override val activity: IgoActivity,
    private val coordinateConverter: CoordinateConverter,
) : PointOutput.WithoutLocation {
    override val id = "OpenIgoOutput(activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val icon = ResourceIconDescriptor(R.drawable.navigation_24px)

    override fun isEnabled(value: Point) =
        value.hasCoordinates()

    override suspend fun execute(value: Point, context: Context) =
        coordinateConverter.toWGS84(value).let { wgs84Point ->
            wgs84Point.lat?.let { wgs84Lat ->
                wgs84Point.lon?.let { wgs84Lon ->
                    Intent("com.navngo.igo.javaclient.NAVIGATE_TO").apply {
                        setPackage(activity.packageName)
                        setClassName(activity.packageName, "com.navngo.igo.javaclient.MainActivity")
                        addCategory(Intent.CATEGORY_DEFAULT)
                        type = "vnd.navngo.igo.item/address"
                        putExtra("com.navngo.igo.address.LATITUDE", wgs84Lat)
                        putExtra("com.navngo.igo.address.LONGITUDE", wgs84Lon)
                    }
                        .let { intent -> context.startActivityOrFalse(intent) }
                }
            }
        }
            .toActionResult(openedApp = true)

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
        other as OpenIgoOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
