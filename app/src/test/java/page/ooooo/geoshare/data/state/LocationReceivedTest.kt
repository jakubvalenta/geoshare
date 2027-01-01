package page.ooooo.geoshare.data.state

import android.content.Context
import android.content.res.Resources
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput

class LocationReceivedTest {
    private val resources: Resources = mock {
        on { getString(R.string.conversion_succeeded_location_failed) } doReturn "Failed to find location"
    }
    private val context: Context = mock {
        on { resources } doReturn resources
    }
    private val coordinateConverter: CoordinateConverter = mock()
    private val log = FakeLog
    private val point = WGS84Point.Kilimanjaro
    private val output = OpenRouteOnePointGpxOutput(
        point,
        FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
        coordinateConverter,
        log,
    )
    private val outputStateContext: OutputStateContext = mock {
        on { context } doReturn context
    }

    @Test
    fun transition_whenLocationIsNull_returnsOutputException() = runTest {
        val state = LocationReceived(output, isAutomation = false, location = null)
        assertEquals(
            OutputException(
                text = outputStateContext.context.resources.getString(R.string.conversion_succeeded_location_failed),
            ),
            state.transition(outputStateContext),
        )
    }

    @Test
    fun transition_whenLocationIsNotNull_returnsLocationActivityOutputReady() = runTest {
        val location = WGS84Point(3.0, 4.0, source = Source.GENERATED)
        val state = LocationReceived(output, isAutomation = false, location)
        assertEquals(
            LocationActivityOutputReady(output, isAutomation = false, location = location),
            state.transition(outputStateContext),
        )
    }
}
