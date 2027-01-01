package page.ooooo.geoshare.data.state

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.timeout
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.LinkRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.billing.AutomationFeature
import page.ooooo.geoshare.data.billing.Billing
import page.ooooo.geoshare.data.billing.BillingStatus
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.log.DefaultLog
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.outputs.ActivityOutput
import page.ooooo.geoshare.data.outputs.BasicOutput
import page.ooooo.geoshare.data.outputs.FileOutput
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.outputs.NoopOutput
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.preferences.ActivityPointAutomation
import page.ooooo.geoshare.data.preferences.ActivityPointsAutomation
import page.ooooo.geoshare.data.preferences.Automation
import page.ooooo.geoshare.data.preferences.AutomationDelayPreference
import page.ooooo.geoshare.data.preferences.AutomationPreference
import page.ooooo.geoshare.data.preferences.BasicPointAutomation
import page.ooooo.geoshare.data.preferences.BasicPointsAutomation
import page.ooooo.geoshare.data.preferences.CachedPurchase
import page.ooooo.geoshare.data.preferences.CachedPurchasePreference
import page.ooooo.geoshare.data.preferences.LinkPointAutomation
import page.ooooo.geoshare.data.preferences.NoopAutomation
import page.ooooo.geoshare.data.preferences.toOutput
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

sealed interface OutputState : State<OutputStateContext> {
    interface HasMessage {
        fun getMessage(stateContext: OutputStateContext): OutputMessage
    }

    data object Initial : ManualOutputState {
        override fun toString() = "Initial"
    }
}

sealed interface AutomaticOutputState : OutputState

sealed interface ManualOutputState : OutputState {
    @Suppress("SameReturnValue")
    override suspend fun transition(stateContext: OutputStateContext): OutputState? = null

    interface HasPermission {
        suspend fun grant(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState
        suspend fun deny(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState
    }
}

data class OutputStateContext(
    val billing: Billing,
    val context: Context,
    val coordinateConverter: CoordinateConverter,
    val linkRepository: LinkRepository,
    val log: Log = DefaultLog,
    val userPreferenceRepository: UserPreferenceRepository,
)

sealed interface OutputMessage {
    data class AutomationError(val output: Output<*>) : OutputMessage
    data class AutomationSuccess(val output: Output<*>) : OutputMessage
    data class AutomationWaiting(val output: Output<*>, val delay: Duration) : OutputMessage
    data class Error(val output: Output<*>) : OutputMessage
    data class Exception(val text: String) : OutputMessage
    data class Loading(val text: String) : OutputMessage
    data class Success(val output: Output<*>) : OutputMessage
}

data class AutomationRequested(
    val points: Points,
    val billingStatusTimeout: Duration = 3.seconds,
) : AutomaticOutputState {
    @OptIn(FlowPreview::class)
    override suspend fun transition(stateContext: OutputStateContext): OutputState? {
        val lastPoint = points.lastOrNull() ?: return null
        val automation = stateContext.userPreferenceRepository.getValue(AutomationPreference)
        if (automation is NoopAutomation) {
            return null
        }

        val billingStatus: BillingStatus = try {
            // Wait for billing status to appear; it should appear, because we call Billing.startConnection() in onCreate
            stateContext.billing.status
                .filter {
                    when (it) {
                        is BillingStatus.Loading -> false

                        is BillingStatus.Pending, is BillingStatus.NotPurchased -> true

                        is BillingStatus.Purchased -> {
                            // If billing status appeared within timeout, cache it
                            stateContext.userPreferenceRepository.setValue(
                                CachedPurchasePreference,
                                CachedPurchase(productId = it.product.id, token = it.token),
                            )
                            true
                        }
                    }
                }
                .timeout(billingStatusTimeout)
                .first()
        } catch (_: TimeoutCancellationException) {
            // If billing status didn't appear, try to read it from cache
            stateContext.log.w(TAG, "Billing status didn't appear within $billingStatusTimeout")
            stateContext.userPreferenceRepository.getValue(CachedPurchasePreference)
                ?.let { cachedPurchase ->
                    stateContext.billing.products.firstOrNull { product -> cachedPurchase.productId == product.id }
                        ?.let { product ->
                            stateContext.log.w(TAG, "Found cached billing status")
                            BillingStatus.Purchased(
                                product,
                                expired = false,
                                refundable = true,
                                token = cachedPurchase.token,
                            )
                        }
                }
                ?: run {
                    stateContext.log.w(TAG, "Didn't find cached billing status")
                    BillingStatus.Loading
                }
        }

        if (billingStatus is BillingStatus.Purchased && stateContext.billing.features.contains(AutomationFeature)) {
            val link = when (automation) {
                is ActivityPointAutomation -> null
                is ActivityPointsAutomation -> null
                is BasicPointAutomation -> null
                is BasicPointsAutomation -> null
                is LinkPointAutomation -> stateContext.linkRepository.getByUUID(automation.linkUUID)
            }
            val output = automation.toOutput(
                lastPoint,
                points,
                stateContext.coordinateConverter,
                link,
                stateContext.log,
            ) ?: return null
            if (automation is Automation.HasDelay) {
                val delay = stateContext.userPreferenceRepository.getValue(AutomationDelayPreference)
                return AutomationWaiting(output, delay = delay)
            }
            return OutputReady(output, isAutomation = true)
        }
        return null
    }

    override fun toString() = "$TAG(points=$points)"

    private companion object {
        const val TAG = "AutomationRequested"
    }
}

data class AutomationWaiting(
    val output: Output<*>,
    val delay: Duration,
) : AutomaticOutputState, OutputState.HasMessage {
    override fun getMessage(stateContext: OutputStateContext) =
        // TODO Test
        OutputMessage.AutomationWaiting(output, delay)

    override suspend fun transition(stateContext: OutputStateContext): OutputState = try {
        if (delay.isPositive()) {
            delay(delay)
        }
        OutputReady(output, isAutomation = true)
    } catch (_: CancellationException) {
        // Return noop output completed, so that no error message appears
        OutputCompleted(NoopOutput, OutputResult.SUCCEEDED, isAutomation = true)
    }

    override fun toString() = "AutomationWaiting(output=$output, delay=$delay)"
}

data class OutputReady(
    val output: Output<*>,
    val isAutomation: Boolean,
) : AutomaticOutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState = when (output) {
        is BasicOutput -> BasicOutputReady(output, isAutomation)
        is ActivityOutput -> ActivityOutputReady(output, isAutomation)
        is FileOutput -> FileUriRequested(output, isAutomation)
        is LocationActivityOutput -> LocationRationaleRequested(output, isAutomation)
    }

    override fun toString() = "OutputReady(output=$output, isAutomation=$isAutomation)"
}

data class ActivityOutputReady(
    val output: ActivityOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState {
    suspend fun execute(context: Context): OutputState =
        OutputCompleted(output, output.execute(context), isAutomation)

    override fun toString() = "ActivityOutputReady(output=$output, isAutomation=$isAutomation)"
}

data class BasicOutputReady(
    val output: BasicOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState {
    suspend fun execute(context: Context): OutputState =
        OutputCompleted(output, output.execute(context), isAutomation)

    override fun toString() = "BasicOutputReady(output=$output, isAutomation=$isAutomation)"
}

data class FileOutputReady(
    val output: FileOutput<*>,
    val isAutomation: Boolean,
    val uri: Uri,
) : ManualOutputState {
    suspend fun execute(context: Context): OutputState =
        OutputCompleted(output, output.execute(uri, context), isAutomation)

    override fun toString() = "FileOutputReady(output=$output, isAutomation=$isAutomation, uri=$uri)"
}

data class LocationActivityOutputReady(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
    val location: Point,
) : ManualOutputState {
    suspend fun execute(context: Context): OutputState =
        OutputCompleted(output, output.execute(location, context), isAutomation)

    override fun toString() =
        "LocationActivityOutputReady(output=$output, isAutomation=$isAutomation, location=$location)"
}

data class OutputCompleted(
    val output: Output<*>,
    val result: OutputResult,
    val isAutomation: Boolean,
) : ManualOutputState, OutputState.HasMessage {
    override fun getMessage(stateContext: OutputStateContext) =
        // TODO Test
        when (result) {
            OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP -> if (isAutomation) {
                OutputMessage.AutomationSuccess(output)
            } else {
                OutputMessage.Success(output)
            }

            OutputResult.FAILED -> if (isAutomation) {
                OutputMessage.AutomationError(output)
            } else {
                OutputMessage.Error(output)
            }
        }

    override fun toString() = "OutputCompleted(output=$output, result=$result, isAutomation=$isAutomation)"
}

data class OutputException(val text: String) : ManualOutputState, OutputState.HasMessage {
    override fun getMessage(stateContext: OutputStateContext) =
        // TODO Test
        OutputMessage.Exception(text)

    override fun toString() = "OutputException(text=$text)"
}

data class FileUriRequested(
    val output: FileOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState {
    override fun toString() = "FileUriRequested(output=$output, isAutomation=$isAutomation)"
}

data class LocationRationaleRequested(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState {
    override fun toString() = "LocationRationaleRequested(output=$output, isAutomation=$isAutomation)"
}

data class LocationRationaleShown(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState, ManualOutputState.HasPermission {
    override suspend fun grant(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState =
        LocationRationaleConfirmed(output, isAutomation)

    override suspend fun deny(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState =
        OutputCompleted(output, OutputResult.FAILED, isAutomation)

    override fun toString() = "LocationRationaleShown(output=$output, isAutomation=$isAutomation)"
}

data class LocationRationaleConfirmed(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState {
    override fun toString() = "LocationRationaleConfirmed(output=$output, isAutomation=$isAutomation)"
}

data class LocationPermissionReceived(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : ManualOutputState, OutputState.HasMessage {
    override fun getMessage(stateContext: OutputStateContext) =
        // TODO Test
        OutputMessage.Loading(
            stateContext.context.resources.getString(R.string.conversion_succeeded_location_loading_indicator_title)
        )

    override fun toString() = "LocationPermissionReceived(output=$output, isAutomation=$isAutomation)"
}

data class LocationReceived(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
    val location: Point?,
) : AutomaticOutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState = if (location == null) {
        OutputException(
            text = stateContext.context.resources.getString(R.string.conversion_succeeded_location_failed),
        )
    } else {
        LocationActivityOutputReady(output, isAutomation, location)
    }

    override fun toString() = "LocationReceived(output=$output, isAutomation=$isAutomation, location=$location)"
}

data object AppFinishRequested : ManualOutputState {
    override fun toString() = "AppFinishRequested"
}
