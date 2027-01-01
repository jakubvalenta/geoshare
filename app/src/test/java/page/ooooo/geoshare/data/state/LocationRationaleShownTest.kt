package page.ooooo.geoshare.data.state

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput

class LocationRationaleShownTest {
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
    fun grant_returnsLocationRationaleConfirmed() = runTest {
        val state = LocationRationaleShown(output, isAutomation = false)
        assertEquals(
            LocationRationaleConfirmed(output, isAutomation = false),
            state.grant(outputStateContext, false),
        )
    }

    @Test
    fun deny_returnsOutputCompleted() = runTest {
        val state = LocationRationaleShown(output, isAutomation = false)
        assertEquals(
            OutputCompleted(output, OutputResult.FAILED, isAutomation = false),
            state.deny(outputStateContext, false),
        )
    }
}
