package page.ooooo.geoshare.data.state

import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.NoopOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.uri.FakeUriQuote
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class AutomationWaitingTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val uriQuote = FakeUriQuote
    private val point = WGS84Point.Kilimanjaro
    private val output = OpenDisplayGeoUriOutput(
        point,
        UriActivity(PackageNames.OSMAND_PLUS, UriScheme.GEO),
        coordinateConverter,
        uriQuote,
    )
    private val outputStateContext: OutputStateContext = mock()

    @Test
    fun transition_whenExecutionIsNotCancelled_waitsAndReturnsOutputReady() = runTest {
        val state = AutomationWaiting(output, 3.seconds)
        val workDuration = testScheduler.timeSource.measureTime {
            assertEquals(
                OutputReady(output, isAutomation = true),
                state.transition(outputStateContext),
            )
        }
        assertEquals(3.seconds, workDuration)
    }

    @Test
    fun transition_whenExecutionIsNotCancelledAndDelayIsNotPositive_doesNotWaitAndReturnsOutputReady() = runTest {
        val state = AutomationWaiting(output, (-1).seconds)
        val workDuration = testScheduler.timeSource.measureTime {
            assertEquals(
                OutputReady(output, isAutomation = true),
                state.transition(outputStateContext),
            )
        }
        assertEquals(0.seconds, workDuration)
    }

    @Test
    fun transition_whenExecutionIsCancelled_returnsOutputCompletedWithNoopOutput() = runTest {
        val state = AutomationWaiting(output, 3.seconds)
        var res: OutputState? = null
        val job = launch {
            res = state.transition(outputStateContext)
        }
        testScheduler.runCurrent()
        testScheduler.advanceTimeBy(1.seconds)
        try {
            job.cancelAndJoin()
        } catch (_: CancellationException) {
            // Do nothing
        }
        assertEquals(
            res,
            OutputCompleted(NoopOutput, OutputResult.SUCCEEDED, isAutomation = true),
        )
    }

    @Test
    fun getMessage_returnsOutputMessage() {
        val state = AutomationWaiting(output, 3.seconds)
        assertEquals(
            OutputMessage.AutomationWaiting(output, 3.seconds),
            state.getMessage(outputStateContext),
        )
    }
}
