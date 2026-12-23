package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.DefaultIntentBuilder
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.IntentBuilder
import page.ooooo.geoshare.data.android.startActivityOrFalse
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

/**
 * Creates an explicit Intent for the Igo app and launches it in [activity].
 */
class OpenIgoOutput @Inject constructor(
    override val value: Point,
    override val activity: IgoActivity,
    private val coordinateConverter: CoordinateConverter,
) : ActivityOutput<Point> {
    override val id = "OpenIgoOutput(value=$value, activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val smallIcon = ResourceIconDescriptor(R.drawable.navigation_24px)

    fun setIntentProperties(builder: IntentBuilder): IntentBuilder? =
        coordinateConverter.toWGS84(value).let { wgs84Point ->
            wgs84Point.lat?.let { wgs84Lat ->
                wgs84Point.lon?.let { wgs84Lon ->
                    builder.apply {
                        action = "com.navngo.igo.javaclient.NAVIGATE_TO"
                        `package` = activity.packageName
                        setClassName(activity.packageName, "com.navngo.igo.javaclient.MainActivity")
                        addCategory(Intent.CATEGORY_DEFAULT)
                        type = "vnd.navngo.igo.item/address"
                        putExtra("com.navngo.igo.address.LATITUDE", wgs84Lat)
                        putExtra("com.navngo.igo.address.LONGITUDE", wgs84Lon)
                    }
                }
            }
        }

    override suspend fun execute(context: Context) =
        setIntentProperties(DefaultIntentBuilder())
            ?.let { builder -> context.startActivityOrFalse(builder.build()) }
            .toOutputResult(openedApp = true)

    override fun isEnabled(): Boolean =
        value.hasCoordinates()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_navigation)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenIgoOutput
        return value == other.value && activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
