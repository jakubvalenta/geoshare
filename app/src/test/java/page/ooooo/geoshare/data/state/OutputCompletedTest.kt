package page.ooooo.geoshare.data.state

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.outputs.OutputResult

class OutputCompletedTest {
    private val outputStateContext: OutputStateContext = mock()

    @Test
    fun transition_returnsNull() = runTest {
        val state = OutputCompleted(OutputResult.SUCCEEDED_AND_OPENED_APP)
        assertNull(state.transition(outputStateContext))
    }
}
