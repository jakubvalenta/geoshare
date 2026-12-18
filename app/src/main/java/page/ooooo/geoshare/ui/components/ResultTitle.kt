package page.ooooo.geoshare.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.billing.AutomationFeature
import page.ooooo.geoshare.data.billing.BillingProduct
import page.ooooo.geoshare.data.billing.BillingStatus
import page.ooooo.geoshare.data.billing.CustomLinkFeature
import page.ooooo.geoshare.data.billing.Feature
import page.ooooo.geoshare.data.di.getFakeAppDetails
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Geometries
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.ActionResult
import page.ooooo.geoshare.data.outputs.OpenDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput
import page.ooooo.geoshare.data.outputs.OutputCategory
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import page.ooooo.geoshare.data.state.ActionAutomationFailed
import page.ooooo.geoshare.data.state.ActionAutomationSucceeded
import page.ooooo.geoshare.data.state.ActionCompleted
import page.ooooo.geoshare.data.state.ActionFailed
import page.ooooo.geoshare.data.state.ActionRan
import page.ooooo.geoshare.data.state.ActionReady
import page.ooooo.geoshare.data.state.ActionState
import page.ooooo.geoshare.data.state.ActionSucceeded
import page.ooooo.geoshare.data.state.ActionWaiting
import page.ooooo.geoshare.data.state.ActivityFinishingRequested
import page.ooooo.geoshare.data.state.AutomationRequested
import page.ooooo.geoshare.data.state.BasicActionReady
import page.ooooo.geoshare.data.state.FileActionReady
import page.ooooo.geoshare.data.state.FileUriRequested
import page.ooooo.geoshare.data.state.LocationActionReady
import page.ooooo.geoshare.data.state.LocationFindingFailed
import page.ooooo.geoshare.data.state.LocationPermissionReceived
import page.ooooo.geoshare.data.state.LocationRationaleConfirmed
import page.ooooo.geoshare.data.state.LocationRationaleRequested
import page.ooooo.geoshare.data.state.LocationRationaleShown
import page.ooooo.geoshare.data.state.LocationReceived
import page.ooooo.geoshare.data.uri.DefaultUriQuote
import page.ooooo.geoshare.ui.UserPreferenceGroupId
import page.ooooo.geoshare.ui.components.ResultTitleState.*
import page.ooooo.geoshare.ui.theme.AppTheme
import page.ooooo.geoshare.ui.theme.LocalSpacing
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

private sealed interface ResultTitleState {
    data class Failed(val message: String) : ResultTitleState
    data class Loading(val message: String) : ResultTitleState
    data class Succeeded(val message: String) : ResultTitleState
    data class Waiting(val delay: Duration, val message: String) : ResultTitleState
}

@Composable
private fun ActionState.toResultTitleState(appDetails: AppDetails, counter: Duration): ResultTitleState? =
    when (this) {
        ActionState.Initial -> null
        ActivityFinishingRequested -> null
        is ActionCompleted -> null
        is ActionFailed -> this.getMessage(appDetails)?.let { message -> Failed(message) }
        is ActionSucceeded -> this.getMessage()?.let { message -> Succeeded(message) }
        is ActionAutomationFailed -> this.getMessage(appDetails)?.let { message -> Failed(message) }
        is ActionAutomationSucceeded -> this.getMessage()?.let { message -> Succeeded(message) }
        is ActionRan -> null
        is ActionReady -> null
        is ActionWaiting -> this.getMessage(appDetails, counter)?.let { message -> Waiting(this.delay, message) }
        is AutomationRequested -> null
        is BasicActionReady -> null
        is FileActionReady -> null
        is FileUriRequested -> null
        is LocationActionReady -> null
        is LocationFindingFailed -> Failed(stringResource(R.string.conversion_succeeded_location_failed))
        is LocationPermissionReceived -> Loading(stringResource(R.string.conversion_succeeded_location_loading_indicator_title))
        is LocationRationaleConfirmed -> null
        is LocationRationaleRequested -> null
        is LocationRationaleShown -> null
        is LocationReceived -> null
    }

@Composable
private fun ActionSucceeded.getMessage(): String? =
    when (action.output.category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> stringResource(R.string.copying_finished)
        OutputCategory.OPEN_APP -> null
        OutputCategory.SAVE_TO_CONTACT -> null
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_succeeded_save_gpx_succeeded)
        OutputCategory.SHARE_FILE, OutputCategory.SHARE_URI -> null
    }

@Composable
private fun ActionFailed.getMessage(appDetails: AppDetails): String? =
    when (action.output.category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP ->
            stringResource(
                R.string.conversion_succeeded_open_app_failed,
                action.output.activity?.let { activity -> appDetails[activity.packageName]?.label }.orEmpty(),
            )
        OutputCategory.SAVE_TO_CONTACT -> stringResource(R.string.output_save_to_contact_failed)
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_succeeded_save_gpx_failed)
        OutputCategory.SHARE_FILE -> stringResource(R.string.output_gpx_route_share_failed)
        OutputCategory.SHARE_URI -> stringResource(R.string.conversion_succeeded_apps_not_found)
    }

@Composable
private fun ActionAutomationSucceeded.getMessage(): String? =
    when (action.output.category) {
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
private fun ActionAutomationFailed.getMessage(appDetails: AppDetails): String? =
    when (action.output.category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP ->
            stringResource(
                R.string.conversion_automation_open_app_failed,
                action.output.activity?.let { activity -> appDetails[activity.packageName]?.label }.orEmpty(),
            )

        OutputCategory.SAVE_TO_CONTACT -> stringResource(R.string.output_save_to_contact_automation_failed)
        OutputCategory.SAVE_FILE -> stringResource(R.string.conversion_succeeded_save_gpx_failed)
        OutputCategory.SHARE_FILE -> stringResource(R.string.output_gpx_route_share_automation_failed)
        OutputCategory.SHARE_URI -> stringResource(R.string.conversion_automation_share_failed)
    }

@Composable
private fun ActionWaiting.getMessage(appDetails: AppDetails, counter: Duration): String? {
    val counterSec = counter.toInt(DurationUnit.SECONDS)
    return when (action.output.category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP ->
            pluralStringResource(
                R.plurals.conversion_automation_open_app_waiting,
                counterSec,
                action.output.activity?.let { activity -> appDetails[activity.packageName]?.label }.orEmpty(),
                counterSec,
            )

        OutputCategory.SAVE_TO_CONTACT -> null

        OutputCategory.SAVE_FILE ->
            pluralStringResource(R.plurals.conversion_automation_save_gpx_waiting, counterSec, counterSec)

        OutputCategory.SHARE_FILE ->
            pluralStringResource(R.plurals.output_gpx_route_share_automation_waiting, counterSec, counterSec)

        OutputCategory.SHARE_URI ->
            pluralStringResource(R.plurals.conversion_automation_share_waiting, counterSec, counterSec)
    }
}

@Composable
fun ResultTitle(
    actionState: StateFlow<ActionState>,
    appDetails: StateFlow<AppDetails>,
    billingFeatures: List<Feature>,
    billingStatus: StateFlow<BillingStatus>,
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = true,
    onCancelAction: () -> Unit,
    onNavigateToUserPreferencesScreen: (groupId: UserPreferenceGroupId?) -> Unit,
) {
    var counter by retain { mutableStateOf(Duration.ZERO) }

    val appDetails by appDetails.collectAsStateWithLifecycle()
    val billingStatus by billingStatus.collectAsStateWithLifecycle()
    val actionState by actionState.collectAsStateWithLifecycle()

    AnimatedMessage(
        state = actionState.toResultTitleState(appDetails, counter),
        isMessageShown = { state -> state != null },
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        animationsEnabled = animationsEnabled,
    ) { targetState ->
        when (targetState) {
            is Failed -> ResultMessageRow {
                ResultMessageText(
                    targetState.message,
                    Modifier.testTag("geoShareResultMessageError"),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                )
            }

            is Loading -> ResultMessageRow {
                ResultMessageText(
                    targetState.message,
                    Modifier.testTag("geoShareResultSmallLoadingIndicatorMessage"),
                )
                FilledIconButton(
                    onCancelAction,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                ) {
                    Icon(
                        Icons.Default.Close,
                        stringResource(R.string.conversion_loading_indicator_cancel),
                    )
                }
            }

            is Succeeded -> ResultMessageRow {
                ResultMessageText(
                    targetState.message,
                    Modifier.testTag("geoShareResultMessageSuccess"),
                )
            }

            is Waiting -> ResultMessageRow {
                LaunchedEffect(Unit) {
                    counter = targetState.delay
                    while (counter.isPositive()) {
                        delay(1.seconds)
                        counter -= 1.seconds
                    }
                }
                ResultMessageText(
                    targetState.message,
                    Modifier.testTag("geoShareResultAutomationCounter"),
                )
                FilledIconButton(
                    onCancelAction,
                    Modifier.testTag("geoShareResultAutomationCancel"),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                ) {
                    Icon(
                        Icons.Default.Close,
                        stringResource(R.string.conversion_loading_indicator_cancel),
                    )
                }
            }

            null -> ResultMessageRow {
                val notPurchased = AutomationFeature in billingFeatures &&
                    billingStatus !is BillingStatus.Loading &&
                    billingStatus !is BillingStatus.Purchased
                Text(
                    stringResource(R.string.open_with),
                    style = MaterialTheme.typography.headlineSmall,
                )
                FeatureBadged(
                    enabled = notPurchased,
                    badge = { modifier ->
                        FeatureBadgeSmall(
                            { onNavigateToUserPreferencesScreen(UserPreferenceGroupId.AUTOMATION) },
                            modifier.testTag("geoShareAutomationFeatureBadge")
                        )
                    },
                ) { modifier ->
                    Button(
                        { onNavigateToUserPreferencesScreen(UserPreferenceGroupId.AUTOMATION) },
                        modifier.testTag("geoShareResultAutomationButton"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Text(stringResource(R.string.user_preferences_automation_title))
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMessageRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxHeight(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun RowScope.ResultMessageText(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = contentColorFor(containerColor),
) {
    val spacing = LocalSpacing.current

    Row(
        modifier
            .weight(1f)
            .background(containerColor, MaterialTheme.shapes.extraSmall)
            .fillMaxHeight()
            .padding(horizontal = spacing.small), verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
        )
    }
}

// Previews

@Preview(showBackground = true)
@Composable
private fun ActionCompletedPreview() {
    AppTheme {
        Surface {
            ResultTitle(
                actionState = MutableStateFlow(ActionState.Initial),
                appDetails = MutableStateFlow(emptyMap()),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkActionCompletedPreview() {
    AppTheme {
        Surface {
            ResultTitle(
                actionState = MutableStateFlow(ActionState.Initial),
                appDetails = MutableStateFlow(emptyMap()),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionCompletedFeatureNotAvailablePreview() {
    AppTheme {
        Surface {
            Column {
                ResultTitle(
                    actionState = MutableStateFlow(ActionState.Initial),
                    appDetails = MutableStateFlow(emptyMap()),
                    billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                    billingStatus = MutableStateFlow(BillingStatus.NotPurchased),
                    animationsEnabled = false,
                    onCancelAction = {},
                    onNavigateToUserPreferencesScreen = {},
                )
                Spacer(Modifier.height(15.dp))
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkActionCompletedFeatureNotAvailablePreview() {
    AppTheme {
        Surface {
            Column {
                ResultTitle(
                    actionState = MutableStateFlow(ActionState.Initial),
                    appDetails = MutableStateFlow(emptyMap()),
                    billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                    billingStatus = MutableStateFlow(BillingStatus.NotPurchased),
                    animationsEnabled = false,
                    onCancelAction = {},
                    onNavigateToUserPreferencesScreen = {},
                )
                Spacer(Modifier.height(15.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionWaitingPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val uriQuote = DefaultUriQuote
            val output = OpenDisplayGeoUriOutput(
                UriActivity(PackageNames.OSMAND_PLUS, UriScheme.GEO),
                coordinateConverter,
                uriQuote,
            )
            val action = output.toAction(WGS84Point(NaivePoint.example))
            ResultTitle(
                actionState = MutableStateFlow(ActionWaiting(action, isAutomation = true, delay = 3.seconds)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkActionWaitingPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val uriQuote = DefaultUriQuote
            val output = OpenDisplayGeoUriOutput(
                UriActivity(PackageNames.OSMAND_PLUS, UriScheme.GEO),
                coordinateConverter,
                uriQuote,
            )
            val action = output.toAction(WGS84Point(NaivePoint.example))
            ResultTitle(
                actionState = MutableStateFlow(ActionWaiting(action, isAutomation = false, delay = 3.seconds)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationPermissionReceivedPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val output = OpenRouteOnePointGpxOutput(
                FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                coordinateConverter,
                FakeLog,
            )
            val action = output.toAction(WGS84Point(NaivePoint.example))
            ResultTitle(
                actionState = MutableStateFlow(LocationPermissionReceived(action, isAutomation = false)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkLocationPermissionReceivedPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val output = OpenRouteOnePointGpxOutput(
                FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                coordinateConverter,
                FakeLog,
            )
            val action = output.toAction(WGS84Point(NaivePoint.example))
            ResultTitle(
                actionState = MutableStateFlow(LocationPermissionReceived(action, isAutomation = false)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SucceededPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val output = SavePointsGpxOutput(coordinateConverter)
            val action = output.toAction(persistentListOf(WGS84Point(NaivePoint.example)))
            ResultTitle(
                actionState = MutableStateFlow(ActionSucceeded(action, ActionResult.SUCCEEDED)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkSucceededPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val output = SavePointsGpxOutput(coordinateConverter)
            val action = output.toAction(persistentListOf(WGS84Point(NaivePoint.example)))
            ResultTitle(
                actionState = MutableStateFlow(ActionSucceeded(action, ActionResult.SUCCEEDED)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FailedPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val output = SavePointsGpxOutput(coordinateConverter)
            val action = output.toAction(persistentListOf(WGS84Point(NaivePoint.example)))
            ResultTitle(
                actionState = MutableStateFlow(ActionFailed(action)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkFailedPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val output = SavePointsGpxOutput(coordinateConverter)
            val action = output.toAction(persistentListOf(WGS84Point(NaivePoint.example)))
            ResultTitle(
                actionState = MutableStateFlow(ActionFailed(action)),
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                billingStatus = MutableStateFlow(
                    BillingStatus.Purchased(
                        BillingProduct("test", BillingProduct.Type.DONATION),
                        expired = false,
                        refundable = true,
                        token = "test_purchased",
                    )
                ),
                animationsEnabled = false,
                onCancelAction = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}
