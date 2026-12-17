package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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
    override val activity: TextActivity,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) :
    PointOutput.WithoutLocation,
    Output.HasActivity<TextActivity>,
    Output.HasErrorText,
    Output.HasAutomationDelay,
    Output.HasAutomationErrorText {

    override val id = "SendPointOutput(activity=$activity)"

    fun getUriString(value: Point): String? =
        GoogleMapsUriFormatter.formatDisplayUriString(
            coordinateConverter.toSrs(value, Srs.GCJ02_MAINLAND_CHINA),
            activity.packageName.packageNameToGoogleMapsUriFlavor(),
            uriQuote,
        )

    override fun isEnabled(value: Point) =
        !getUriString(value).isNullOrEmpty()

    override suspend fun execute(value: Point, context: Context) =
        getUriString(value)
            ?.let { text -> context.sendTextViaApp(text, activity.packageName, activity.mimeType) }
            .toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_send)

    override fun getMenuIcon(appDetails: AppDetails) =
        ImageVectorIconDescriptor(Icons.AutoMirrored.Default.Send)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    @Composable
    override fun errorText(appDetails: AppDetails) =
        stringResource(R.string.conversion_succeeded_open_app_failed, appDetails[activity.packageName]?.label.orEmpty())

    @Composable
    override fun automationLabel(appDetails: AppDetails) =
        stringResource(R.string.output_send_via, appDetails[activity.packageName]?.label.orEmpty())

    @Composable
    override fun automationErrorText(appDetails: AppDetails) =
        stringResource(
            R.string.conversion_automation_open_app_failed,
            appDetails[activity.packageName]?.label.orEmpty()
        )

    @Composable
    override fun automationWaitingText(counterSec: Int, appDetails: AppDetails) =
        pluralStringResource(
            R.plurals.conversion_automation_open_app_waiting,
            counterSec,
            appDetails[activity.packageName]?.label.orEmpty(),
            counterSec,
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SendPointOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
