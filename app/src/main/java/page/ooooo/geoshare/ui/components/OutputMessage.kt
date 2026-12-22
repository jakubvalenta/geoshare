package page.ooooo.geoshare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.ActivityOutput
import page.ooooo.geoshare.data.outputs.BasicOutput
import page.ooooo.geoshare.data.outputs.FileOutput
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.outputs.OutputCategory
import kotlin.time.Duration
import kotlin.time.DurationUnit

@Composable
fun Output<*>.successMessage(): String? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> stringResource(R.string.copying_finished)
        OutputCategory.OPEN_APP -> null
        OutputCategory.SAVE_TO_CONTACT -> null
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_succeeded_save_gpx_succeeded)
        OutputCategory.SHARE_FILE, OutputCategory.SHARE_URI -> null
    }

@Composable
fun Output<*>.errorMessage(appDetails: AppDetails): String? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP -> when (this) {
            is ActivityOutput -> stringResource(
                R.string.conversion_succeeded_open_app_failed,
                appDetails[activity.packageName]?.label.orEmpty(),
            )

            is BasicOutput, is FileOutput, is LocationActivityOutput -> null
        }

        OutputCategory.SAVE_TO_CONTACT -> stringResource(R.string.output_save_to_contact_failed)
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_succeeded_save_gpx_failed)
        OutputCategory.SHARE_FILE -> stringResource(R.string.output_gpx_route_share_failed)
        OutputCategory.SHARE_URI -> stringResource(R.string.conversion_succeeded_apps_not_found)
    }

@Composable
fun Output<*>.automationSuccessMessage(): String? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS -> stringResource(R.string.conversion_automation_copy_succeeded)
        OutputCategory.COPY_LINK -> stringResource(R.string.conversion_automation_copy_link_succeeded)
        OutputCategory.COPY_NAME -> stringResource(R.string.conversion_automation_copy_name_succeeded)
        OutputCategory.OPEN_APP -> null
        OutputCategory.SAVE_TO_CONTACT -> null
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_automation_save_gpx_succeeded)
        OutputCategory.SHARE_FILE -> stringResource(R.string.output_gpx_route_share_automation_succeeded)
        OutputCategory.SHARE_URI -> stringResource(R.string.conversion_succeeded_apps_not_found)
    }

@Composable
fun Output<*>.automationErrorMessage(appDetails: AppDetails): String? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP -> when (this) {
            is ActivityOutput -> stringResource(
                R.string.conversion_automation_open_app_failed,
                appDetails[activity.packageName]?.label.orEmpty(),
            )

            is BasicOutput, is FileOutput, is LocationActivityOutput -> null
        }

        OutputCategory.SAVE_TO_CONTACT -> stringResource(R.string.output_save_to_contact_automation_failed)
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_succeeded_save_gpx_failed)
        OutputCategory.SHARE_FILE -> stringResource(R.string.output_gpx_route_share_automation_failed)
        OutputCategory.SHARE_URI -> stringResource(R.string.conversion_automation_share_failed)
    }

@Composable
fun Output<*>.automationWaitingMessage(appDetails: AppDetails, counter: Duration): String? {
    val counterSec = counter.toInt(DurationUnit.SECONDS)
    return when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP -> when (this) {
            is ActivityOutput ->
                pluralStringResource(
                    R.plurals.conversion_automation_open_app_waiting,
                    counterSec,
                    appDetails[activity.packageName]?.label.orEmpty(),
                    counterSec,
                )

            is BasicOutput, is FileOutput, is LocationActivityOutput -> null
        }

        OutputCategory.SAVE_TO_CONTACT -> null

        OutputCategory.SAVE_FILE ->
            pluralStringResource(R.plurals.conversion_automation_save_gpx_waiting, counterSec, counterSec)

        OutputCategory.SHARE_FILE ->
            pluralStringResource(R.plurals.output_gpx_route_share_automation_waiting, counterSec, counterSec)

        OutputCategory.SHARE_URI ->
            pluralStringResource(R.plurals.conversion_automation_share_waiting, counterSec, counterSec)
    }
}
