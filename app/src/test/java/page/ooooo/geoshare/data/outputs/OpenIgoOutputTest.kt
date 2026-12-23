package page.ooooo.geoshare.data.outputs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import page.ooooo.geoshare.data.android.FakeIntentBuilder
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.GCJ02Point
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.geo.mockGeometries

class OpenIgoOutputTest {
    private val coordinateConverter = CoordinateConverter(mockGeometries)

    private fun outputFor(point: Point) =
        OpenIgoOutput(point, IgoActivity(PackageNames.TEST), coordinateConverter)

    @Test
    fun setIntentProperties_whenPointIsInWGS84_returnsIntentWithUnchangedCoordinates() {
        val point = WGS84Point(39.920439, 116.331538, source = Source.GENERATED)
        val output = outputFor(point)
        val intent = output.setIntentProperties(FakeIntentBuilder())
        assertEquals("com.navngo.igo.javaclient.NAVIGATE_TO", intent?.action)
        assertEquals(PackageNames.TEST, intent?.`package`)
        assertEquals("com.navngo.igo.javaclient.MainActivity", intent?.component?.className)
        assertEquals("vnd.navngo.igo.item/address", intent?.type)
        assertEquals(39.920439, intent?.getDoubleExtra("com.navngo.igo.address.LATITUDE", 0.0))
        assertEquals(116.331538, intent?.getDoubleExtra("com.navngo.igo.address.LONGITUDE", 0.0))
    }

    @Test
    fun setIntentProperties_whenPointIsInGCJ02_returnsIntentWithCoordinatesConvertedToWGS84() {
        val point = GCJ02Point(39.920439, 116.331538, source = Source.GENERATED)
        val output = outputFor(point)
        val intent = output.setIntentProperties(FakeIntentBuilder())
        assertEquals(39.91913284765626, intent?.getDoubleExtra("com.navngo.igo.address.LATITUDE", 0.0))
        assertEquals(116.32540762890625, intent?.getDoubleExtra("com.navngo.igo.address.LONGITUDE", 0.0))
    }

    @Test
    fun setIntentProperties_whenPointHasNoCoordinates_returnsNull() {
        val point = WGS84Point(source = Source.GENERATED)
        val output = outputFor(point)
        assertNull(output.setIntentProperties(FakeIntentBuilder()))
    }
}
