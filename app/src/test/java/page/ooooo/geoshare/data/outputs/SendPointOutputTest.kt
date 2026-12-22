package page.ooooo.geoshare.data.outputs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import page.ooooo.geoshare.data.android.MimeType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.GCJ02Point
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.geo.mockGeometries
import page.ooooo.geoshare.data.uri.FakeUriQuote

class SendPointOutputTest {
    private val coordinateConverter = CoordinateConverter(mockGeometries)
    private val uriQuote = FakeUriQuote

    private fun outputFor(point: Point, packageName: String = PackageNames.CONVERSATIONS) =
        SendPointOutput(point, TextActivity(packageName, MimeType.TEXT_PLAIN), coordinateConverter, uriQuote)

    @Test
    fun getUriString_whenPointIsWGS84AndWithinMainlandChina_returnsUriWithConvertedCoordinates() {
        val point = WGS84Point(31.23044166868017, 121.47099209401793, source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals("https://maps.google.com/?q=31.2285067%2C121.475524", output.getUriString())
    }

    @Test
    fun getUriString_whenPointIsGCJ02AndWithinMainlandChinaAndLinkSrsIsGCJ02MainlandChina_returnsUriWithUnchangedCoordinates() {
        val point = GCJ02Point(31.22850685422705, 121.47552456472106, source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals("https://maps.google.com/?q=31.2285069%2C121.4755246", output.getUriString())
    }

    @Test
    fun getUriString_whenPointDoesNotHaveCoordinates_returnsUriWithSearchQuery() {
        val point = GCJ02Point(name = "foo bar", source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals("https://maps.google.com/?q=foo%20bar", output.getUriString())
    }

    @Test
    fun isEnabled_whenPointDoesNotHaveCoordinates_returnsTrue() {
        val point = WGS84Point(name = "foo bar", source = Source.GENERATED)
        val output = outputFor(point)
        assertTrue(output.isEnabled())
    }

    @Test
    fun isEnabled_whenPointHasNeitherCoordinatesNorName_returnsFalse() {
        val point = WGS84Point(source = Source.GENERATED)
        val output = outputFor(point)
        assertNull(output.getUriString())
        assertFalse(output.isEnabled())
    }

    @Test
    fun getUriString_whenAppIsMessagingApp_returnsQParamUri() {
        val point = WGS84Point(1.5, 2.5, source = Source.GENERATED)
        val output = outputFor(point, PackageNames.SIGNAL)
        assertEquals("https://maps.google.com/?q=1.5%2C2.5", output.getUriString())
    }

    @Test
    fun getUriString_whenAppRequiresPlacePathFlavor_returnsPlaceUri() {
        val point = WGS84Point(48.1374, 11.5755, source = Source.GENERATED)
        val output = outputFor(point, PackageNames.MY_BMW_ROW)
        assertEquals("https://www.google.com/maps/place/48.1374,11.5755", output.getUriString())
    }

    @Test
    fun getUriString_whenAppRequiresPlacePathFlavorAndPointIsWGS84AndWithinMainlandChina_returnsUriWithConvertedCoordinates() {
        val point = WGS84Point(31.23044166868017, 121.47099209401793, source = Source.GENERATED)
        val output = outputFor(point, PackageNames.MY_BMW_ROW)
        assertEquals("https://www.google.com/maps/place/31.2285067,121.475524", output.getUriString())
    }

    @Test
    fun getUriString_whenAppRequiresPlacePathFlavorAndPointDoesNotHaveCoordinates_returnsNull() {
        val point = WGS84Point(name = "foo bar", source = Source.GENERATED)
        val output = outputFor(point, PackageNames.MY_BMW_ROW)
        assertNull(output.getUriString())
    }

    @Test
    fun isEnabled_whenAppRequiresPlacePathFlavorAndPointDoesNotHaveCoordinates_returnsFalse() {
        val point = WGS84Point(name = "foo bar", source = Source.GENERATED)
        val output = outputFor(point, PackageNames.MY_BMW_ROW)
        assertFalse(output.isEnabled())
    }
}
