package page.ooooo.geoshare.data.state

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.outputs.ActionResult
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput

class ActionRanTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val output = SavePointsGpxOutput(coordinateConverter)
    private val action = output.toAction(persistentListOf())
    private val actionStateContext: ActionStateContext = mock()

    @Test
    fun transition_whenAutomationIsFalseAndResultIsSucceeded_returnsActionSucceeded() = runTest {
        for (result in setOf(ActionResult.SUCCEEDED, ActionResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                ActionSucceeded(action, result),
                ActionRan(action, result, isAutomation = false).transition(actionStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsFalseAndResultIsFailed_returnsActionFailed() = runTest {
        val result = ActionResult.FAILED
        assertEquals(
            ActionFailed(action),
            ActionRan(action, result, isAutomation = false).transition(actionStateContext),
        )
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsSucceeded_returnsActionAutomationSucceeded() = runTest {
        for (result in setOf(ActionResult.SUCCEEDED, ActionResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                ActionAutomationSucceeded(action, result),
                ActionRan(action, result, isAutomation = true).transition(actionStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsFailed_returnsActionAutomationFailed() = runTest {
        val result = ActionResult.FAILED
        assertEquals(
            ActionAutomationFailed(action),
            ActionRan(action, result, isAutomation = true).transition(actionStateContext),
        )
    }
}
