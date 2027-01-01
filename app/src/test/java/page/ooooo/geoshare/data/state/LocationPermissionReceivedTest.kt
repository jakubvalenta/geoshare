package page.ooooo.geoshare.data.state

import android.content.Context
import android.content.res.Resources
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput

class LocationPermissionReceivedTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val log = FakeLog
    private val point = WGS84Point.Kilimanjaro
    private val output = OpenRouteOnePointGpxOutput(
        point,
        FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
        coordinateConverter,
        log,
    )
    private val resources: Resources = mock {
        on { getString(R.string.conversion_succeeded_location_loading_indicator_title) } doReturn "Finding your location..."
    }
    private val context: Context = mock {
        on { resources } doReturn resources
    }
    private val outputStateContext: OutputStateContext = mock {
        on { context } doReturn context
    }

    @Test
    fun transition_returnsNull() = runTest {
        val state = LocationPermissionReceived(output, isAutomation = false)
        assertNull(state.transition(outputStateContext))
    }

    @Test
    fun getMessage_returnsOutputMessage() {
        val state = LocationPermissionReceived(output, isAutomation = false)
        assertEquals(
            OutputMessage.Loading("Finding your location..."),
            state.getMessage(outputStateContext),
        )
    }
}
