package page.ooooo.geoshare.data.state

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.outputs.NoopOutput
import page.ooooo.geoshare.data.outputs.OutputResult

class OutputCompletedTest {
    private val output = NoopOutput
    private val outputStateContext: OutputStateContext = mock()

    @Test
    fun transition_returnsNull() = runTest {
        val state = OutputCompleted(output, OutputResult.SUCCEEDED_AND_OPENED_APP, isAutomation = false)
        assertNull(state.transition(outputStateContext))
    }
}
