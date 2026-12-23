package page.ooooo.geoshare.data.state

import android.content.Context
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.CopyCoordsDecOutput
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput

class OutputReadyTest {
    private val context: Context = mock()
    private val coordinateConverter: CoordinateConverter = mock()
    private val log = FakeLog
    private val point = WGS84Point.Kilimanjaro
    private val points = persistentListOf(point)
    private val outputStateContext: OutputStateContext = mock {
        on { context } doReturn context
    }

    @Test
    fun transition_whenOutputIsCopyCoordsDec_returnsBasicOutputReady() = runTest {
        val output = CopyCoordsDecOutput(point, coordinateConverter)
        val state = OutputReady(output, isAutomation = true)
        assertEquals(
            BasicOutputReady(output, isAutomation = true),
            state.transition(outputStateContext),
        )
    }

    @Test
    fun transition_whenOutputIsSavePointsGpx_returnsFileUriRequested() = runTest {
        val output = SavePointsGpxOutput(points, coordinateConverter)
        val state = OutputReady(output, isAutomation = true)
        assertEquals(
            FileUriRequested(output, isAutomation = true),
            state.transition(outputStateContext),
        )
    }

    @Test
    fun transition_whenOutputIsOpenRouteOnePointGpx_returnsLocationRationaleRequested() = runTest {
        val output = OpenRouteOnePointGpxOutput(
            point,
            FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
            coordinateConverter,
            log,
        )
        val state = OutputReady(output, isAutomation = true)
        assertEquals(
            LocationRationaleRequested(output, isAutomation = true),
            state.transition(outputStateContext),
        )
    }
}
