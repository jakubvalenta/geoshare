package page.ooooo.geoshare.data.outputs

import org.junit.Assert.assertEquals
import org.junit.Test
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.GCJ02Point
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.Srs
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.geo.mockGeometries
import page.ooooo.geoshare.data.uri.FakeUriQuote

class ShareLinkUriOutputTest {
    private val coordinateConverter = CoordinateConverter(mockGeometries)
    private val uriQuote = FakeUriQuote

    private fun outputFor(point: Point, link: Link) =
        ShareLinkUriOutput(point, link, coordinateConverter, uriQuote)

    @Test
    fun getUriString_whenPointIsWGS84AndWithinMainlandChinaAndLinkSrsIsGCJ02MainlandChina_returnsUriWithConvertedCoordinates() {
        val link = Link(
            coordsUriTemplate = "https://www.google.com/maps/search/?api=1&query={lat}%2C{lon}",
            nameUriTemplate = "https://www.google.com/maps/search/?api=1&query={q}",
            srs = Srs.GCJ02_MAINLAND_CHINA,
        )
        val point = WGS84Point(31.23044166868017, 121.47099209401793, source = Source.GENERATED)
        val output = outputFor(point, link)
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=31.2285067%2C121.475524",
            output.getUriString(),
        )
    }

    @Test
    fun getUriString_whenPointIsGCJ02AndWithinMainlandChinaAndLinkSrsIsGCJ02MainlandChina_returnsUriWithUnchangedCoordinates() {
        val link = Link(
            coordsUriTemplate = "https://www.google.com/maps/search/?api=1&query={lat}%2C{lon}",
            nameUriTemplate = "https://www.google.com/maps/search/?api=1&query={q}",
            srs = Srs.GCJ02_MAINLAND_CHINA,
        )
        val point = GCJ02Point(31.22850685422705, 121.47552456472106, source = Source.GENERATED)
        val output = outputFor(point, link)
        assertEquals(
            "https://www.google.com/maps/search/?api=1&query=31.2285069%2C121.4755246",
            output.getUriString(),
        )
    }
}
