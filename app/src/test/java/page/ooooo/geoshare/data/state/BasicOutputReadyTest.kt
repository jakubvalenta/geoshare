package page.ooooo.geoshare.data.state

import android.content.Context
import android.content.res.Resources
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.OutputCategory
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.BasicOutput

class BasicOutputReadyTest {
    private val context: Context = mock()

    @Test
    fun execute_executesOutputAndReturnsOutputCompleted() = runTest {
        val result = OutputResult.SUCCEEDED
        val output = object : BasicOutput<Point> {
            override val value = WGS84Point.Kilimanjaro
            override val id = "TestOutput(value=$value)"
            override val category = OutputCategory.COPY_COORDS
            override val smallIcon = null

            override suspend fun execute(context: Context) = result

            override fun getLabel(appDetails: AppDetails, resources: Resources) =
                "Test output"
        }
        val state = BasicOutputReady(output, isAutomation = true)
        assertEquals(
            OutputCompleted(output, result, isAutomation = true),
            state.execute(context),
        )
    }
}
