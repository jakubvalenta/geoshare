package page.ooooo.geoshare.data.state

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.outputs.ActionResult
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class ActionAutomationSucceededTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val output = SavePointsGpxOutput(coordinateConverter)
    private val action = output.toAction(persistentListOf())
    private val actionResult = ActionResult.SUCCEEDED_AND_OPENED_APP
    private val actionStateContext: ActionStateContext = mock()

    @Test
    fun transition_whenExecutionIsNotCancelled_waitsAndReturnsActionCompleted() = runTest {
        val state = ActionAutomationSucceeded(action, actionResult)
        val workDuration = testScheduler.timeSource.measureTime {
            assertEquals(
                ActionCompleted(actionResult),
                state.transition(actionStateContext),
            )
        }
        assertEquals(3.seconds, workDuration)
    }

    @Test
    fun transition_whenExecutionIsCancelled_returnsActionCompleted() = runTest {
        val state = ActionAutomationSucceeded(action, actionResult)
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
            ActionCompleted(actionResult),
        )
    }
}
