package page.ooooo.geoshare.data.state

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput

class ActionRanTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val points = persistentListOf(WGS84Point.Kilimanjaro)
    private val output = SavePointsGpxOutput(points, coordinateConverter)
    private val actionStateContext: ActionStateContext = mock()

    @Test
    fun transition_whenAutomationIsFalseAndResultIsSucceeded_returnsActionSucceeded() = runTest {
        for (result in setOf(OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                ActionSucceeded(output, result),
                ActionRan(output, result, isAutomation = false).transition(actionStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsFalseAndResultIsFailed_returnsActionFailed() = runTest {
        val result = OutputResult.FAILED
        assertEquals(
            ActionFailed(output),
            ActionRan(output, result, isAutomation = false).transition(actionStateContext),
        )
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsSucceeded_returnsActionAutomationSucceeded() = runTest {
        for (result in setOf(OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                ActionAutomationSucceeded(output, result),
                ActionRan(output, result, isAutomation = true).transition(actionStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsFailed_returnsActionAutomationFailed() = runTest {
        val result = OutputResult.FAILED
        assertEquals(
            ActionAutomationFailed(output),
            ActionRan(output, result, isAutomation = true).transition(actionStateContext),
        )
    }
}
