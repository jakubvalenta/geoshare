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

class OpenDisplayGeoUriOutputTest {
    private val coordinateConverter = CoordinateConverter(mockGeometries)
    private val uriQuote = FakeUriQuote

    private fun outputFor(point: Point, packageName: String) =
        OpenDisplayGeoUriOutput(point, UriActivity(packageName, UriScheme.GEO), coordinateConverter, uriQuote)

    @Test
    fun getUriString_returnsGeoUriWithCoordinatesConvertedToSrsBasedOnPackageName() {
        val point = WGS84Point(31.23044166868017, 121.47099209401793, source = Source.GENERATED)
        // WGS-84
        assertEquals(
            "geo:31.2304417,121.4709921",
            outputFor(point, PackageNames.TEST).getUriString(),
        )
        // GCJ-02
        assertEquals(
            "geo:31.2285067,121.475524?q=31.2285067,121.475524",
            outputFor(point, PackageNames.GOOGLE_MAPS).getUriString(),
        )
        // GCJ-02
        assertEquals(
            "geo:31.2285067,121.475524?q=31.2285067,121.475524",
            outputFor(point, PackageNames.GMAPS_WV).getUriString(),
        )
        // GCJ-02
        assertEquals(
            "geo:31.2285067,121.475524?q=31.2285067,121.475524",
            outputFor(point, PackageNames.AMAP).getUriString(),
        )
    }

    @Test
    fun getUriString_returnsGeoUriWithFlavorBasedOnPackageName() {
        val point = WGS84Point(
            31.23044166868017, 121.47099209401793,
            z = 3.4, name = "foo bar", source = Source.GENERATED,
        )
        mapOf(
            PackageNames.AMAP to "geo:31.2285067,121.475524?z=3.4&q=31.2285067,121.475524(foo%20bar)",
            PackageNames.BAIDU_MAP to "geo:31.2304417,121.4709921?z=3.4",
            PackageNames.COMAPS_FDROID to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.GARMIN_EXPLORE to "geo:31.2304417,121.4709921?q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.GMAPS_WV to "geo:31.2285067,121.475524?z=3.4&q=31.2285067,121.475524(foo%20bar)",
            PackageNames.GOOGLE_MAPS to "geo:31.2285067,121.475524?z=3.4&q=31.2285067,121.475524(foo%20bar)",
            PackageNames.HERE_WEGO to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.KOMOOT to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921",
            PackageNames.LOCUS_MAP to "geo:31.2304417,121.4709921?z=3.4&q=foo%20bar",
            PackageNames.MAGIC_EARTH to "geo:31.2304417,121.4709921",
            PackageNames.MAPS_ME to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.MAPY_COM to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.OEFFI to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921",
            PackageNames.ORGANIC_MAPS to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.OSMAND to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.OSMAND_PLUS to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.SYGIC to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
            PackageNames.TEST to "geo:31.2304417,121.4709921",
            PackageNames.TOMTOM to "geo:31.2304417,121.4709921",
            PackageNames.VESPUCCI to "geo:31.2304417,121.4709921?z=3.4&q=31.2304417,121.4709921(foo%20bar)",
        ).forEach { (packageName, expectedGeoUriString) ->
            assertEquals(expectedGeoUriString, outputFor(point, packageName).getUriString())
        }
    }

    @Test
    fun getUriString_whenPointIsGCJ02AndWithinMainlandChinaAndPackageNameRequiresWGS84_returnsUriWithCoordinatesConvertedToWGS84() {
        val point = GCJ02Point(39.920439, 116.331538, source = Source.GENERATED)
        assertEquals(
            "geo:39.9191328,116.3254076?q=39.9191328,116.3254076",
            outputFor(point, PackageNames.OSMAND_PLUS).getUriString()
        )
    }

    @Test
    fun getUriString_whenPointIsGCJ02AndWithinWesternJapanAndPackageNameRequiresGCJ02MainlandChina_returnsUriWithCoordinatesConvertedToWGS84() {
        val point = GCJ02Point(34.5945482, 133.7583428, source = Source.GENERATED)
        assertEquals(
            "geo:34.5953404,133.7527361?q=34.5953404,133.7527361",
            outputFor(point, PackageNames.GOOGLE_MAPS).getUriString()
        )
    }
}
