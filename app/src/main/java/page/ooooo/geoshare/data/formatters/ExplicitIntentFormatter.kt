package page.ooooo.geoshare.data.formatters

import android.content.Intent
import page.ooooo.geoshare.data.android.MimeType
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point

// TODO Replace with serializable ExplicitIntentSpec
object ExplicitIntentFormatter {
    fun formatExplicitIntent(
        value: Point,
        packageName: String,
        action: String,
        mimeType: MimeType,
        coordinateConverter: CoordinateConverter,
    ): Intent? =
        when {
            action == "com.navngo.igo.javaclient.NAVIGATE_TO" && mimeType == MimeType.IGO_ADDRESS ->
                coordinateConverter.toWGS84(value).let { wgs84Point ->
                    wgs84Point.lat?.let { wgs84Lat ->
                        wgs84Point.lon?.let { wgs84Lon ->
                            Intent(action).apply {
                                setPackage(packageName)
                                setClassName(packageName, "com.navngo.igo.javaclient.MainActivity")
                                addCategory(Intent.CATEGORY_DEFAULT)
                                type = mimeType.value
                                putExtra("com.navngo.igo.address.LATITUDE", wgs84Lat)
                                putExtra("com.navngo.igo.address.LONGITUDE", wgs84Lon)
                            }
                        }
                    }
                }

            else -> null
        }

    fun isEnabled(
        value: Point,
        action: String,
        mimeType: MimeType,
    ): Boolean =
        when {
            action == "com.navngo.igo.javaclient.NAVIGATE_TO" && mimeType == MimeType.IGO_ADDRESS -> value.hasCoordinates()
            else -> false
        }
}
