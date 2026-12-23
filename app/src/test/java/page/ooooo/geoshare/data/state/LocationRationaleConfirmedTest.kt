package page.ooooo.geoshare.data.state

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput

class LocationRationaleConfirmedTest {
    private val coordinateConverter: CoordinateConverter = mock()
    private val log = FakeLog
    private val point = WGS84Point.Kilimanjaro
    private val output = OpenRouteOnePointGpxOutput(
        point,
        FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
        coordinateConverter,
        log,
    )
    private val outputStateContext: OutputStateContext = mock()

    @Test
    fun transition_returnsNull() = runTest {
        val state = LocationRationaleConfirmed(output, isAutomation = false)
        assertNull(state.transition(outputStateContext))
    }
}
