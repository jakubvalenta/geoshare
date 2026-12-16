package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.ExplicitIntentActivity
import page.ooooo.geoshare.data.formatters.ExplicitIntentFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import javax.inject.Inject

/**
 * Creates an explicit Intent for [activity] and launches it in the activity.
 */
class OpenExplicitIntentOutput @Inject constructor(
    override val activity: ExplicitIntentActivity,
    private val coordinateConverter: CoordinateConverter,
) : PointOutput.WithoutLocation,
    Output.HasActivity<ExplicitIntentActivity>,
    Output.HasErrorText,
    Output.HasAutomationDelay,
    Output.HasAutomationErrorText {
    override val id = "OpenExplicitIntentOutput(activity=$activity)"

    override fun isEnabled(value: Point) =
        ExplicitIntentFormatter.isEnabled(value, activity.action, activity.mimeType)

    override suspend fun execute(value: Point, context: Context) =
        ExplicitIntentFormatter.formatExplicitIntent(
            value,
            activity.packageName,
            activity.action,
            activity.mimeType,
            coordinateConverter,
        )
            ?.let { intent -> activity.launch(context, intent) }
            .toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_open_navigation)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.navigation_24px)

    @Composable
    override fun errorText(appDetails: AppDetails) =
        stringResource(
            R.string.conversion_succeeded_open_app_failed,
            appDetails[activity.packageName]?.label.orEmpty(),
        )

    @Composable
    override fun automationErrorText(appDetails: AppDetails) =
        stringResource(
            R.string.conversion_automation_open_app_failed,
            appDetails[activity.packageName]?.label.orEmpty(),
        )

    @Composable
    override fun automationWaitingText(counterSec: Int, appDetails: AppDetails) =
        pluralStringResource(
            R.plurals.conversion_automation_open_app_waiting,
            counterSec,
            appDetails[activity.packageName]?.label.orEmpty(),
            counterSec,
        )

    @Composable
    override fun automationLabel(appDetails: AppDetails) =
        stringResource(
            R.string.conversion_succeeded_open_app_navigate_to,
            appDetails[activity.packageName]?.label.orEmpty()
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as OpenExplicitIntentOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
