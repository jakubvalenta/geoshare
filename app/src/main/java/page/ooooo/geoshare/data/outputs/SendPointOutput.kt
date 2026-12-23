package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.sendTextViaApp
import page.ooooo.geoshare.data.formatters.GoogleMapsUriFormatter
import page.ooooo.geoshare.data.formatters.packageNameToGoogleMapsUriFlavor
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Srs
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

/**
 * Creates a Google Maps display URI and sends it via [activity], which is often a messaging app.
 */
class SendPointOutput @Inject constructor(
    override val value: Point,
    override val activity: TextActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : ActivityOutput<Point> {
    override val id = "SendPointOutput(value=$value, activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val smallIcon = ImageVectorIconDescriptor(Icons.AutoMirrored.Default.Send)

    fun getUriString(): String? =
        GoogleMapsUriFormatter.formatDisplayUriString(
            coordinateConverter.toSrs(value, Srs.GCJ02_MAINLAND_CHINA),
            activity.packageName.packageNameToGoogleMapsUriFlavor(),
            uriQuote,
        )

    override suspend fun execute(context: Context) =
        getUriString()
            ?.let { text -> context.sendTextViaApp(text, activity.packageName, activity.mimeType) }
            .toOutputResult(openedApp = true)

    override fun isEnabled() =
        !getUriString().isNullOrEmpty()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_send)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SendPointOutput
        return value == other.value && activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
