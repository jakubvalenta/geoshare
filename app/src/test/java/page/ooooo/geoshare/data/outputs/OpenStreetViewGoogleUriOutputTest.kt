package page.ooooo.geoshare.data.outputs

import org.junit.Assert.assertEquals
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

class OpenStreetViewGoogleUriOutputTest {
    private val coordinateConverter = CoordinateConverter(mockGeometries)
    private val uriQuote = FakeUriQuote
    private val activity = UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_STREET_VIEW)

    private fun outputFor(point: Point) =
        OpenStreetViewGoogleUriOutput(point, activity, coordinateConverter, uriQuote)

    @Test
    fun getUriString_whenPointIsWGS84AndWithinMainlandChinaAndPackageNameRequiresGCJ02MainlandChina_returnsUriWithConvertedCoordinates() {
        val point = WGS84Point(31.23044166868017, 121.47099209401793, source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals("google.streetview:cbll=31.2285067,121.475524", output.getUriString())
    }

    @Test
    fun getUriString_whenPointIsGCJ02AndWithinMainlandChinaAndPackageNameRequiresGCJ02MainlandChina_returnsUriWithUnchangedCoordinates() {
        val point = GCJ02Point(31.22850685422705, 121.47552456472106, source = Source.GENERATED)
        val output = outputFor(point)
        assertEquals("google.streetview:cbll=31.2285069,121.4755246", output.getUriString())
    }
}
