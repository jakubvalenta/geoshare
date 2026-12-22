package page.ooooo.geoshare.data.state

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class ActionAutomationSucceededTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val points = persistentListOf(WGS84Point.Kilimanjaro)
    private val output = SavePointsGpxOutput(points, coordinateConverter)
    private val result = OutputResult.SUCCEEDED_AND_OPENED_APP
    private val actionStateContext: ActionStateContext = mock()

    @Test
    fun transition_whenExecutionIsNotCancelled_waitsAndReturnsActionCompleted() = runTest {
        val state = ActionAutomationSucceeded(output, result)
        val workDuration = testScheduler.timeSource.measureTime {
            assertEquals(
                ActionCompleted(result),
                state.transition(actionStateContext),
            )
        }
        assertEquals(3.seconds, workDuration)
    }

    @Test
    fun transition_whenExecutionIsCancelled_returnsActionCompleted() = runTest {
        val state = ActionAutomationSucceeded(output, result)
        var res: ActionState? = null
        val job = launch {
            res = state.transition(actionStateContext)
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
            ActionCompleted(result),
        )
    }
}
