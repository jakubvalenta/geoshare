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
import androidx.compose.runtime.getValue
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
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
import page.ooooo.geoshare.data.outputs.ActivityOutput
import page.ooooo.geoshare.data.outputs.BasicOutput
import page.ooooo.geoshare.data.outputs.FileOutput
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.OutputCategory
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import page.ooooo.geoshare.data.state.OutputMessage
import page.ooooo.geoshare.data.uri.DefaultUriQuote
import page.ooooo.geoshare.ui.UserPreferenceGroupId
import page.ooooo.geoshare.ui.theme.AppTheme
import page.ooooo.geoshare.ui.theme.LocalSpacing
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

@Composable
fun ResultTitle(
    outputMessage: StateFlow<OutputMessage?>,
    appDetails: StateFlow<AppDetails>,
    billingFeatures: List<Feature>,
    billingStatus: StateFlow<BillingStatus>,
    modifier: Modifier = Modifier,
    animationsEnabled: Boolean = true,
    onCancelOutput: () -> Unit,
    onDismissMessage: () -> Unit,
    onNavigateToUserPreferencesScreen: (groupId: UserPreferenceGroupId?) -> Unit,
) {
    val appDetails by appDetails.collectAsStateWithLifecycle()
    val billingStatus by billingStatus.collectAsStateWithLifecycle()
    val outputMessage by outputMessage.collectAsStateWithLifecycle()

    AnimatedMessage(
        state = outputMessage?.toResultMessage(),
        isMessageShown = { state -> state != null },
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        animationsEnabled = animationsEnabled,
    ) { targetState ->
        when (targetState) {
            is ResultMessage.Error -> ResultMessageRow {
                Counter(3.seconds, step = (-1).seconds, onFinish = onDismissMessage) {
                    ResultMessageText(
                        targetState.getText(appDetails),
                        Modifier.testTag("geoShareResultMessageError"),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    )
                }
            }

            is ResultMessage.Loading -> ResultMessageRow {
                ResultMessageText(
                    targetState.getText(appDetails),
                    Modifier.testTag("geoShareResultMessageLoading"),
                )
                FilledIconButton(onCancelOutput) {
                    Icon(
                        Icons.Default.Close,
                        stringResource(R.string.conversion_loading_indicator_cancel),
                    )
                }
            }

            is ResultMessage.Success -> ResultMessageRow {
                Counter(3.seconds, step = (-1).seconds, onFinish = onDismissMessage) {
                    ResultMessageText(
                        targetState.getText(appDetails),
                        Modifier.testTag("geoShareResultMessageSuccess"),
                    )
                }
            }

            is ResultMessage.Waiting -> ResultMessageRow {
                Counter(targetState.delay, step = (-1).seconds, onFinish = {}) { counter ->
                    ResultMessageText(
                        targetState.getText(appDetails, counter),
                        Modifier.testTag("geoShareResultMessageWaiting"),
                    )
                    FilledIconButton(
                        onCancelOutput,
                        Modifier.testTag("geoShareResultMessageCancel"),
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

private sealed interface ResultMessage {
    fun interface Error : ResultMessage {
        @Composable
        fun getText(appDetails: AppDetails): String
    }

    fun interface Loading : ResultMessage {
        @Composable
        fun getText(appDetails: AppDetails): String
    }

    fun interface Success : ResultMessage {
        @Composable
        fun getText(appDetails: AppDetails): String
    }

    interface Waiting : ResultMessage {
        val delay: Duration

        @Composable
        fun getText(appDetails: AppDetails, counter: Duration): String
    }
}

private fun OutputMessage.toResultMessage(): ResultMessage? =
    when (this) {
        is OutputMessage.AutomationError -> output.automationErrorMessage()
        is OutputMessage.AutomationSuccess -> output.automationSuccessMessage()
        is OutputMessage.AutomationWaiting -> output.automationWaitingMessage(delay)
        is OutputMessage.Error -> output.errorMessage()
        is OutputMessage.Exception -> ResultMessage.Error { text }
        is OutputMessage.Loading -> ResultMessage.Error { text }
        is OutputMessage.Success -> output.successMessage()
    }

private fun Output<*>.successMessage(): ResultMessage.Success? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> ResultMessage.Success {
            stringResource(R.string.copying_finished)
        }

        OutputCategory.OPEN_APP -> null
        OutputCategory.SAVE_TO_CONTACT -> null
        OutputCategory.SAVE_FILE -> ResultMessage.Success {
            stringResource(R.string.conversion_succeeded_save_gpx_succeeded)
        }

        OutputCategory.SHARE_FILE, OutputCategory.SHARE_URI -> null
    }

private fun Output<*>.errorMessage(): ResultMessage.Error? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP -> when (this) {
            is ActivityOutput -> ResultMessage.Error { appDetails ->
                stringResource(
                    R.string.conversion_succeeded_open_app_failed,
                    appDetails[activity.packageName]?.label.orEmpty(),
                )
            }

            is BasicOutput, is FileOutput, is LocationActivityOutput -> null
        }

        OutputCategory.SAVE_TO_CONTACT -> ResultMessage.Error {
            stringResource(R.string.output_save_to_contact_failed)
        }

        OutputCategory.SAVE_FILE -> ResultMessage.Error {
            stringResource(R.string.conversion_succeeded_save_gpx_failed)
        }

        OutputCategory.SHARE_FILE -> ResultMessage.Error {
            stringResource(R.string.output_gpx_route_share_failed)
        }

        OutputCategory.SHARE_URI -> ResultMessage.Error {
            stringResource(R.string.conversion_succeeded_apps_not_found)
        }
    }

private fun Output<*>.automationSuccessMessage(): ResultMessage.Success? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS -> ResultMessage.Success {
            stringResource(R.string.conversion_automation_copy_succeeded)
        }

        OutputCategory.COPY_LINK -> ResultMessage.Success {
            stringResource(R.string.conversion_automation_copy_link_succeeded)
        }

        OutputCategory.COPY_NAME -> ResultMessage.Success {
            stringResource(R.string.conversion_automation_copy_name_succeeded)
        }

        OutputCategory.OPEN_APP -> null
        OutputCategory.SAVE_TO_CONTACT -> null
        OutputCategory.SAVE_FILE -> ResultMessage.Success {
            stringResource(R.string.conversion_automation_save_gpx_succeeded)
        }

        OutputCategory.SHARE_FILE -> ResultMessage.Success {
            stringResource(R.string.output_gpx_route_share_automation_succeeded)
        }

        OutputCategory.SHARE_URI -> ResultMessage.Success {
            stringResource(R.string.conversion_succeeded_apps_not_found)
        }
    }

private fun Output<*>.automationErrorMessage(): ResultMessage.Error? =
    when (category) {
        OutputCategory.NOOP -> null
        OutputCategory.COPY_COORDS, OutputCategory.COPY_LINK, OutputCategory.COPY_NAME -> null
        OutputCategory.OPEN_APP -> when (this) {
            is ActivityOutput -> ResultMessage.Error { appDetails ->
                stringResource(
                    R.string.conversion_automation_open_app_failed,
                    appDetails[activity.packageName]?.label.orEmpty(),
                )
            }

            is BasicOutput, is FileOutput, is LocationActivityOutput -> null
        }

        OutputCategory.SAVE_TO_CONTACT -> ResultMessage.Error {
            stringResource(R.string.output_save_to_contact_automation_failed)
        }

        OutputCategory.SAVE_FILE -> ResultMessage.Error {
            stringResource(R.string.conversion_succeeded_save_gpx_failed)
        }

        OutputCategory.SHARE_FILE -> ResultMessage.Error {
            stringResource(R.string.output_gpx_route_share_automation_failed)
        }

        OutputCategory.SHARE_URI -> ResultMessage.Error {
            stringResource(R.string.conversion_automation_share_failed)
        }
    }

private fun Output<*>.automationWaitingMessage(delay: Duration): ResultMessage.Waiting =
    when (category) {
        OutputCategory.OPEN_APP if this is ActivityOutput -> object: ResultMessage.Waiting {
            override val delay = delay

            @Composable
            override fun getText(appDetails: AppDetails, counter: Duration) =
                counter.toInt(DurationUnit.SECONDS).let { counterSec ->
                    pluralStringResource(
                        R.plurals.conversion_automation_open_app_waiting,
                        counterSec,
                        appDetails[activity.packageName]?.label.orEmpty(),
                        counterSec,
                    )
                }
        }

        OutputCategory.SAVE_FILE -> object : ResultMessage.Waiting {
            override val delay = delay

            @Composable
            override fun getText(appDetails: AppDetails, counter: Duration) =
                counter.toInt(DurationUnit.SECONDS).let { counterSec ->
                    pluralStringResource(R.plurals.conversion_automation_save_gpx_waiting, counterSec, counterSec)
                }
        }

        OutputCategory.SHARE_FILE -> object : ResultMessage.Waiting {
            override val delay = delay

            @Composable
            override fun getText(appDetails: AppDetails, counter: Duration) =
                counter.toInt(DurationUnit.SECONDS).let { counterSec ->
                    pluralStringResource(R.plurals.output_gpx_route_share_automation_waiting, counterSec, counterSec)
                }
        }

        OutputCategory.SHARE_URI -> object : ResultMessage.Waiting {
            override val delay = delay

            @Composable
            override fun getText(appDetails: AppDetails, counter: Duration) =
                counter.toInt(DurationUnit.SECONDS).let { counterSec ->
                    pluralStringResource(R.plurals.conversion_automation_share_waiting, counterSec, counterSec)
                }
        }

        // Fallback message, so that something is shown while waiting for the automation to run. It should never appear,
        // because all automations that have delay should have a category that has a custom waiting message assigned.
        OutputCategory.NOOP,
        OutputCategory.COPY_COORDS,
        OutputCategory.COPY_LINK,
        OutputCategory.COPY_NAME,
        OutputCategory.OPEN_APP,
        OutputCategory.SAVE_TO_CONTACT -> object : ResultMessage.Waiting {
            override val delay = delay

            @Composable
            override fun getText(appDetails: AppDetails, counter: Duration) =
                counter.toInt(DurationUnit.SECONDS).let { counterSec ->
                    pluralStringResource(R.plurals.seconds, counterSec, counterSec)
                }
        }
    }

// Previews

@Preview(showBackground = true)
@Composable
private fun OutputCompletedPreview() {
    AppTheme {
        Surface {
            ResultTitle(
                outputMessage = MutableStateFlow(null),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkOutputCompletedPreview() {
    AppTheme {
        Surface {
            ResultTitle(
                outputMessage = MutableStateFlow(null),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DefaultPreview() {
    AppTheme {
        Surface {
            Column {
                ResultTitle(
                    outputMessage = MutableStateFlow(null),
                    appDetails = MutableStateFlow(emptyMap()),
                    billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                    billingStatus = MutableStateFlow(BillingStatus.NotPurchased),
                    animationsEnabled = false,
                    onCancelOutput = {},
                    onDismissMessage = {},
                    onNavigateToUserPreferencesScreen = {},
                )
                Spacer(Modifier.height(15.dp))
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkPreview() {
    AppTheme {
        Surface {
            Column {
                ResultTitle(
                    outputMessage = MutableStateFlow(null),
                    appDetails = MutableStateFlow(emptyMap()),
                    billingFeatures = listOf(AutomationFeature, CustomLinkFeature),
                    billingStatus = MutableStateFlow(BillingStatus.NotPurchased),
                    animationsEnabled = false,
                    onCancelOutput = {},
                    onDismissMessage = {},
                    onNavigateToUserPreferencesScreen = {},
                )
                Spacer(Modifier.height(15.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AutomationWaitingPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val uriQuote = DefaultUriQuote
            val point = WGS84Point(NaivePoint.example)
            val output = OpenDisplayGeoUriOutput(
                point,
                UriActivity(PackageNames.OSMAND_PLUS, UriScheme.GEO),
                coordinateConverter,
                uriQuote,
            )
            ResultTitle(
                outputMessage = MutableStateFlow(OutputMessage.AutomationWaiting(output, delay = 3.seconds)),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkAutomationWaitingPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val uriQuote = DefaultUriQuote
            val point = WGS84Point(NaivePoint.example)
            val output = OpenDisplayGeoUriOutput(
                point,
                UriActivity(PackageNames.OSMAND_PLUS, UriScheme.GEO),
                coordinateConverter,
                uriQuote,
            )
            ResultTitle(
                outputMessage = MutableStateFlow(OutputMessage.AutomationWaiting(output, delay = 3.seconds)),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            ResultTitle(
                outputMessage = MutableStateFlow(
                    OutputMessage.Loading(
                        stringResource(R.string.conversion_succeeded_location_loading_indicator_title)
                    )
                ),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkLoadingPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            ResultTitle(
                outputMessage = MutableStateFlow(
                    OutputMessage.Loading(
                        stringResource(R.string.conversion_succeeded_location_loading_indicator_title)
                    )
                ),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SuccessPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val points = persistentListOf(WGS84Point(NaivePoint.example))
            val output = SavePointsGpxOutput(points, coordinateConverter)
            ResultTitle(
                outputMessage = MutableStateFlow(OutputMessage.Success(output)),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkSuccessPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val points = persistentListOf(WGS84Point(NaivePoint.example))
            val output = SavePointsGpxOutput(points, coordinateConverter)
            ResultTitle(
                outputMessage = MutableStateFlow(OutputMessage.Success(output)),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val points = persistentListOf(WGS84Point(NaivePoint.example))
            val output = SavePointsGpxOutput(points, coordinateConverter)
            ResultTitle(
                outputMessage = MutableStateFlow(OutputMessage.Error(output)),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkErrorPreview() {
    AppTheme {
        Surface {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val points = persistentListOf(WGS84Point(NaivePoint.example))
            val output = SavePointsGpxOutput(points, coordinateConverter)
            ResultTitle(
                outputMessage = MutableStateFlow(OutputMessage.Error(output)),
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
                onCancelOutput = {},
                onDismissMessage = {},
                onNavigateToUserPreferencesScreen = {},
            )
        }
    }
}
