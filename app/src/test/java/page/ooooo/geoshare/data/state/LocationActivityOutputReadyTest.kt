package page.ooooo.geoshare.data.state

import android.content.Context
import android.content.res.Resources
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.outputs.OutputCategory

class LocationActivityOutputReadyTest {
    private val context: Context = mock()

    @Test
    fun execute_executesOutputAndReturnsOutputCompleted() = runTest {
        val location = WGS84Point(3.0, 4.0, source = Source.GENERATED)
        val result = OutputResult.SUCCEEDED
        val output = object : LocationActivityOutput<Point> {
            override val value = WGS84Point.Kilimanjaro
            override val id = "TestOutput(value=$value)"
            override val category = OutputCategory.OPEN_APP
            override val smallIcon = null
            override val activity = FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT)

            override suspend fun execute(location: Point, context: Context) = result

            override fun getLabel(appDetails: AppDetails, resources: Resources) =
                "Test output"

            override fun getPermissionText(resources: Resources) =
                "GeoShare will create a route that starts at your current location."
        }
        val state = LocationActivityOutputReady(output, isAutomation = false, location)
        assertEquals(
            OutputCompleted(output, result, isAutomation = false),
            state.execute(context),
        )
    }
}
