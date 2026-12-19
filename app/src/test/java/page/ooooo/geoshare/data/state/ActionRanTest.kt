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
        for (actionResult in setOf(ActionResult.SUCCEEDED, ActionResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                ActionSucceeded(action, actionResult),
                ActionRan(action, actionResult, isAutomation = false).transition(actionStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsFalseAndResultIsFailed_returnsActionFailed() = runTest {
        val actionResult = ActionResult.FAILED
        assertEquals(
            ActionFailed(action),
            ActionRan(action, actionResult, isAutomation = false).transition(actionStateContext),
        )
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsSucceeded_returnsActionAutomationSucceeded() = runTest {
        for (actionResult in setOf(ActionResult.SUCCEEDED, ActionResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                ActionAutomationSucceeded(action, actionResult),
                ActionRan(action, actionResult, isAutomation = true).transition(actionStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsFailed_returnsActionAutomationFailed() = runTest {
        val actionResult = ActionResult.FAILED
        assertEquals(
            ActionAutomationFailed(action),
            ActionRan(action, actionResult, isAutomation = true).transition(actionStateContext),
        )
    }
}
