package page.ooooo.geoshare.data.outputs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.GCJ02Point
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.geo.mockGeometries
import page.ooooo.geoshare.data.uri.FakeUriQuote

class OpenDisplayCartesIGNUrlOutputTest {
    private val coordinateConverter = CoordinateConverter(mockGeometries)
    private val uriQuote = FakeUriQuote
    private val activity = UriActivity(PackageNames.CARTES_IGN, UriScheme.CARTES_IGN)

    private fun outputFor(point: Point) =
        OpenDisplayCartesIGNUrlOutput(point, activity, coordinateConverter, uriQuote)

    @Test
    fun getUriString_whenPointIsWGS84AndWithinMainlandChina_returnsUrlWithConvertedCoordinates() {
        val point = WGS84Point(31.23044166868017, 121.47099209401793, z = 3.14, source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals(
            "https://cartes-ign.ign.fr?lng=121.4709921&lat=31.2304417&z=3.14",
            output.getUriString(),
        )
    }

    @Test
    fun getUriString_whenPointIsGCJ02AndWithinMainlandChinaAndLinkSrsIsGCJ02MainlandChina_returnsUrlWithUnchangedCoordinates() {
        val point = GCJ02Point(31.22850685422705, 121.47552456472106, z = 3.14, source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals(
            "https://cartes-ign.ign.fr?lng=121.4709921&lat=31.2304417&z=3.14",
            output.getUriString(),
        )
    }

    @Test
    fun getUriString_whenPointDoesNotHaveCoordinates_returnsNull() {
        val point = GCJ02Point(name = "foo bar", source = Source.GENERATED)
        val output = outputFor(point)
        assertNull(output.getUriString())
    }
}
