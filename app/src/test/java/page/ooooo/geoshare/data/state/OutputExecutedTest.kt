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

class OutputExecutedTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val points = persistentListOf(WGS84Point.Kilimanjaro)
    private val output = SavePointsGpxOutput(points, coordinateConverter)
    private val outputStateContext: OutputStateContext = mock()

    @Test
    fun transition_whenAutomationIsFalseAndResultIsSucceeded_returnsOutputSucceeded() = runTest {
        for (result in setOf(OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                OutputSucceeded(output, result),
                OutputExecuted(output, result, isAutomation = false).transition(outputStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsFalseAndResultIsFailed_returnsOutputFailed() = runTest {
        val result = OutputResult.FAILED
        assertEquals(
            OutputFailed(output),
            OutputExecuted(output, result, isAutomation = false).transition(outputStateContext),
        )
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsSucceeded_returnsOutputAutomationSucceeded() = runTest {
        for (result in setOf(OutputResult.SUCCEEDED, OutputResult.SUCCEEDED_AND_OPENED_APP)) {
            assertEquals(
                OutputAutomationSucceeded(output, result),
                OutputExecuted(output, result, isAutomation = true).transition(outputStateContext),
            )
        }
    }

    @Test
    fun transition_whenAutomationIsTrueAndResultIsFailed_returnsOutputAutomationFailed() = runTest {
        val result = OutputResult.FAILED
        assertEquals(
            OutputAutomationFailed(output),
            OutputExecuted(output, result, isAutomation = true).transition(outputStateContext),
        )
    }
}
