package page.ooooo.geoshare.data.preferences

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import page.ooooo.geoshare.data.outputs.OutputResult

class FinishTest {
    @Test
    fun shouldAppFinish_whenItIsAfterActionSucceeded() {
        assertTrue(Finish.AFTER_ACTION_SUCCEEDED.shouldAppFinish(OutputResult.SUCCEEDED))
        assertTrue(Finish.AFTER_ACTION_SUCCEEDED.shouldAppFinish(OutputResult.SUCCEEDED_AND_OPENED_APP))
        assertFalse(Finish.AFTER_ACTION_SUCCEEDED.shouldAppFinish(OutputResult.FAILED))
    }

    @Test
    fun shouldAppFinish_whenItIsAfterActionSucceededAndOpenedApp() {
        assertFalse(Finish.AFTER_ACTION_SUCCEEDED_AND_OPENED_APP.shouldAppFinish(OutputResult.SUCCEEDED))
        assertTrue(Finish.AFTER_ACTION_SUCCEEDED_AND_OPENED_APP.shouldAppFinish(OutputResult.SUCCEEDED_AND_OPENED_APP))
        assertFalse(Finish.AFTER_ACTION_SUCCEEDED_AND_OPENED_APP.shouldAppFinish(OutputResult.FAILED))
    }

    @Test
    fun shouldAppFinish_whenItIsNever() {
        assertFalse(Finish.NEVER.shouldAppFinish(OutputResult.SUCCEEDED))
        assertFalse(Finish.NEVER.shouldAppFinish(OutputResult.SUCCEEDED_AND_OPENED_APP))
        assertFalse(Finish.NEVER.shouldAppFinish(OutputResult.FAILED))
    }
}
