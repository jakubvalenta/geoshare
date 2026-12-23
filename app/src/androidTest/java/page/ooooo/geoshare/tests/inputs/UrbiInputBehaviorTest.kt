package page.ooooo.geoshare.tests.inputs

import androidx.test.uiautomator.uiAutomator
import kotlinx.coroutines.runBlocking
import org.junit.Test
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.tests.assumeDomainResolvable
import page.ooooo.geoshare.tests.testUri

class UrbiInputBehaviorTest : InputBehaviorTest {
    @Test
    fun urbi_offline() = uiAutomator {
        // Point with marker
        testUri(
            WGS84Point(25.25915, 55.225263, z = 12.77, source = Source.URI),
            "https://maps.urbi.ae/dubai/geo/55.171971%2C25.289452?m=55.225263%2C25.25915%2F12.77"
        )
    }

    @Test
    fun urbi_online() = uiAutomator {
        runBlocking {
            assumeDomainResolvable("go.2gis.com")
        }

        // Short link
        // FIXME Urbi online links seem to have stopped working
        testUri(
            WGS84Point(
                41.285765, 69.234083,
                z = 17.0,
                name = "Music Store, магазин музыкальных инструментов",
                source = Source.MAP_CENTER,
            ),
            "https://go.2gis.com/WSTdK",
            grantConnectionPermission = true,
        )
    }
}
