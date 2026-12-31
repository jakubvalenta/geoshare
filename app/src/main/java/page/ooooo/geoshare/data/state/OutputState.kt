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
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.ActivityOutput
import page.ooooo.geoshare.data.outputs.BasicOutput
import page.ooooo.geoshare.data.outputs.FileOutput
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.outputs.Output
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
    interface HasPermission : State.HasPermission<OutputStateContext> {
        override suspend fun grant(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState
        override suspend fun deny(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState
    }

    data object Initial : OutputState {
        override fun toString() = "Initial"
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

data class AutomationRequested(
    val points: Points,
    val billingStatusTimeout: Duration = 3.seconds,
) : OutputState {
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
                return OutputWaiting(output, isAutomation = true, delay = delay)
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

data class OutputWaiting(
    val output: Output<*>,
    @Suppress("SameParameterValue") val isAutomation: Boolean,
    val delay: Duration,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState = try {
        if (delay.isPositive()) {
            delay(delay)
        }
        OutputReady(output, isAutomation)
    } catch (_: CancellationException) {
        OutputCompleted(OutputResult.FAILED)
    }

    override fun toString() = "OutputWaiting(output=$output, isAutomation=$isAutomation, delay=$delay)"
}

data class OutputReady(
    val output: Output<*>,
    val isAutomation: Boolean,
) : OutputState {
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
) : OutputState {
    suspend fun execute(context: Context): OutputState =
        OutputExecuted(output, output.execute(context), isAutomation = isAutomation)

    override fun toString() = "ActivityOutputReady(output=$output, isAutomation=$isAutomation)"
}

data class BasicOutputReady(
    val output: BasicOutput<*>,
    val isAutomation: Boolean,
) : OutputState {
    suspend fun execute(context: Context): OutputState =
        OutputExecuted(output, output.execute(context), isAutomation = isAutomation)

    override fun toString() = "BasicOutputReady(output=$output, isAutomation=$isAutomation)"
}

data class FileOutputReady(
    val output: FileOutput<*>,
    val isAutomation: Boolean,
    val uri: Uri,
) : OutputState {
    suspend fun execute(context: Context): OutputState =
        OutputExecuted(output, output.execute(uri, context), isAutomation = isAutomation)

    override fun toString() = "FileOutputReady(output=$output, isAutomation=$isAutomation, uri=$uri)"
}

data class LocationActivityOutputReady(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
    val location: Point,
) : OutputState {
    suspend fun execute(context: Context): OutputState =
        OutputExecuted(output, output.execute(location, context), isAutomation = isAutomation)

    override fun toString() =
        "LocationActivityOutputReady(output=$output, isAutomation=$isAutomation, location=$location)"
}

data class OutputExecuted(
    val output: Output<*>,
    val result: OutputResult,
    val isAutomation: Boolean,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState =
        if (!isAutomation) {
            when (result) {
                OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP ->
                    OutputSucceeded(output, result)

                OutputResult.FAILED ->
                    OutputFailed(output)
            }
        } else {
            when (result) {
                OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP ->
                    OutputAutomationSucceeded(output, result)

                OutputResult.FAILED ->
                    OutputAutomationFailed(output)
            }
        }

    override fun toString() = "OutputExecuted(output=$output, result=$result, isAutomation=$isAutomation)"
}

data class OutputSucceeded(
    val output: Output<*>,
    val result: OutputResult,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState {
        try {
            delay(3.seconds)
        } catch (_: CancellationException) {
            // Do nothing
        }
        return OutputCompleted(result)
    }

    override fun toString() = "OutputSucceeded(output=$output, result=$result)"
}

data class OutputAutomationSucceeded(
    val output: Output<*>,
    val result: OutputResult,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState {
        try {
            delay(3.seconds)
        } catch (_: CancellationException) {
            // Do nothing
        }
        return OutputCompleted(result)
    }

    override fun toString() = "OutputAutomationSucceeded(output=$output, result=$result)"
}

data class OutputFailed(
    val output: Output<*>,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState {
        try {
            delay(3.seconds)
        } catch (_: CancellationException) {
            // Do nothing
        }
        return OutputCompleted(OutputResult.FAILED)
    }

    override fun toString() = "OutputFailed(output=$output)"
}

data class OutputAutomationFailed(
    val output: Output<*>,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState {
        try {
            delay(3.seconds)
        } catch (_: CancellationException) {
            // Do nothing
        }
        return OutputCompleted(OutputResult.FAILED)
    }

    override fun toString() = "OutputAutomationFailed(output=$output)"
}

data class OutputCompleted(
    val result: OutputResult,
) : OutputState {
    override fun toString() = "OutputCompleted(result=$result)"
}

data class FileUriRequested(
    val output: FileOutput<*>,
    val isAutomation: Boolean,
) : OutputState {
    override fun toString() = "FileUriRequested(output=$output, isAutomation=$isAutomation)"
}

data class LocationRationaleRequested(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : OutputState {
    override fun toString() = "LocationRationaleRequested(output=$output, isAutomation=$isAutomation)"
}

data class LocationRationaleShown(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : OutputState, OutputState.HasPermission {
    override suspend fun grant(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState =
        LocationRationaleConfirmed(output, isAutomation)

    override suspend fun deny(stateContext: OutputStateContext, doNotAsk: Boolean): OutputState =
        OutputCompleted(OutputResult.FAILED)

    override fun toString() = "LocationRationaleShown(output=$output, isAutomation=$isAutomation)"
}

data class LocationRationaleConfirmed(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : OutputState {
    override fun toString() = "LocationRationaleConfirmed(output=$output, isAutomation=$isAutomation)"
}

data class LocationPermissionReceived(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
) : OutputState {
    override fun toString() = "LocationPermissionReceived(output=$output, isAutomation=$isAutomation)"
}

data class LocationReceived(
    val output: LocationActivityOutput<*>,
    val isAutomation: Boolean,
    val location: Point?,
) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState = if (location == null) {
        LocationFindingFailed(OutputResult.FAILED)
    } else {
        LocationActivityOutputReady(output, isAutomation, location)
    }

    override fun toString() = "LocationReceived(output=$output, isAutomation=$isAutomation, location=$location)"
}

data class LocationFindingFailed(val result: OutputResult) : OutputState {
    override suspend fun transition(stateContext: OutputStateContext): OutputState {
        try {
            delay(3.seconds)
        } catch (_: CancellationException) {
            // Do nothing
        }
        return OutputCompleted(result)
    }

    override fun toString() = "LocationFindingFailed(result=$result)"
}

data object AppFinishRequested : OutputState {
    override fun toString() = "AppFinishRequested"
}
