package page.ooooo.geoshare.data.state

import android.content.Context
import android.content.res.Resources
import android.net.Uri
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.OutputCategory
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.FileOutput

class FileActionReadyTest {
    private val context: Context = mock()

    @Test
    fun execute_executesActionAndReturnsActionRan() = runTest {
        val uri: Uri = mock()
        val result = OutputResult.SUCCEEDED
        val output = object : FileOutput<Point> {
            override val id = "TestOutput"
            override val category = OutputCategory.SAVE_FILE
            override val smallIcon = null
            override val value = WGS84Point.Kilimanjaro

            override suspend fun execute(uri: Uri, context: Context) = result

            override val mimeType = "text/xml"

            override fun getFilename(resources: Resources) = "my_file.xml"

            override fun getLabel(appDetails: AppDetails, resources: Resources): String =
                "Test output"
        }
        val state = FileActionReady(output, isAutomation = true, uri = uri)
        assertEquals(
            ActionRan(output, result, isAutomation = true),
            state.execute(context),
        )
    }
}
