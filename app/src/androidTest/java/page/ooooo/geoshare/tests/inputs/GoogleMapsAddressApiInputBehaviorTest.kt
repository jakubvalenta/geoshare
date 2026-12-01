package page.ooooo.geoshare.tests.inputs

import androidx.test.uiautomator.uiAutomator
import kotlinx.collections.immutable.persistentListOf
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import page.ooooo.geoshare.data.database.ServerAuthType
import page.ooooo.geoshare.data.geo.GCJ02MainlandChinaPoint
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.preferences.Permission
import page.ooooo.geoshare.tests.TestServer
import page.ooooo.geoshare.tests.TestServerParams
import page.ooooo.geoshare.tests.configureServer
import page.ooooo.geoshare.tests.getAndAssumeTestServer
import page.ooooo.geoshare.tests.goToUserPreferencesDetail
import page.ooooo.geoshare.tests.launchApplication
import page.ooooo.geoshare.tests.testUri
import page.ooooo.geoshare.tests.testUriFails
import page.ooooo.geoshare.tests.waitForAppToBeVisible
import page.ooooo.geoshare.ui.UserPreferenceGroupId

@RunWith(Parameterized::class)
class GoogleMapsAddressApiInputBehaviorTest(private val testServerParams: TestServerParams) : InputBehaviorTest {
    private lateinit var testServer: TestServer

    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun configs() = listOf(
            TestServerParams.Configured(
                baseUrl = "https://api.geoshare-app.net",
                name = "GeoShare Remote",
                urlTemplate = "https://api.geoshare-app.net/v1/google-maps/geocode/address/{q}",
                authType = ServerAuthType.ATTESTATION,
                challengeUrl = "https://api.geoshare-app.net/v1/auth/challenge",
                loginUrl = "https://api.geoshare-app.net/v1/auth/login",
                registerUrl = "https://api.geoshare-app.net/v1/auth/register",
            ),
            TestServerParams.Configured(
                baseUrl = "http://127.0.0.1:8080",
                name = "GeoShare Local",
                urlTemplate = "http://127.0.0.1:8080/v1/google-maps/geocode/address/{q}",
                authType = ServerAuthType.ATTESTATION,
                challengeUrl = "http://127.0.0.1:8080/v1/auth/challenge",
                loginUrl = "http://127.0.0.1:8080/v1/auth/login",
                registerUrl = "http://127.0.0.1:8080/v1/auth/register",
            ),
            TestServerParams.Configured(
                baseUrl = "https://geocode.googleapis.com",
                name = "Google Maps Apis",
                urlTemplate = "https://geocode.googleapis.com/v4/geocode/address/{q}",
                authType = ServerAuthType.API_KEY,
                apiKeyHeader = "X-Goog-Api-Key",
            ),
            TestServerParams.None,
        )
    }

    @Before
    fun setUp() {
        testServer = testServerParams.getAndAssumeTestServer()
    }

    @Test
    fun googleMapsAddressApiInput_online() = uiAutomator {
        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Configure connection permission to speed up subsequent tests by skipping the connection permission dialog
        goToUserPreferencesDetail(UserPreferenceGroupId.CONNECTION_PERMISSION)
        onElement { viewIdResourceName == "geoShareUserPreferenceConnectionPermission_${Permission.ALWAYS}" }.click()

        // Configure server
        configureServer(testServer)

        // Search
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(
                    51.0657922, 13.7555827,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Louisenstraße 60, 01099 Dresden",
                    source = Source.API,
                )
            } else if (htmlParsingSupported) {
                WGS84Point(
                    51.0657922, 13.7555827,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Louisenstraße 60, 01099 Dresden",
                    source = Source.URI,
                )
            } else {
                WGS84Point(
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Louisenstraße 60, 01099 Dresden",
                    source = Source.URI,
                )
            },
            "https://www.google.com/maps/search/?api=1&query=Louisenstra%C3%9Fe%2060,%2001099%20Dresden",
            fallbackNames = if (testServer is TestServer.Configured) {
                emptySet()
            } else if (htmlParsingSupported) {
                setOf(
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Louisenstraße 60, 01099 Neustadt",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Louisenstraße 60, 01099 Neustadt, Allemagne",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Louisenstraße 60, 01099 Neustadt, Germany",
                )
            } else {
                emptySet()
            },
        )

        // Short links with coordinates in HTML
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(
                    51.1982447, 6.4389493,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Café Heinemann, Bismarckstraße 91, 41061 Mönchengladbach",
                    source = Source.API,
                )
            } else if (htmlParsingSupported) {
                WGS84Point(
                    51.1982447, 6.4389493,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Café Heinemann",
                    source = Source.URI,
                )
            } else {
                WGS84Point(
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Café Heinemann, Bismarckstraße 91, 41061 Mönchengladbach",
                    source = Source.URI,
                )
            },
            "https://maps.app.goo.gl/v4MDUi9mCrh3mNjz8",
            fallbackNames = if (testServer is TestServer.Configured) {
                emptySet()
            } else if (htmlParsingSupported) {
                setOf(@Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Konditorei Heinemann")
            } else {
                emptySet()
            },
        )
        testUri(
            if (testServer is TestServer.Configured) {
                if ((testServer as TestServer.Configured).server.urlTemplate.startsWith("https://geocode.googleapis.com/")) {
                    // Expect slightly different coordinates for this point when running directly against Google Maps
                    // API instead of against GeoShare Server. It should be investigated why Google Maps returns
                    // different coordinates than GeoShare Server in this case.
                    WGS84Point(
                        44.4490666, 26.0888873,
                        name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                        "RAI - Romantic & Intimate, Calea Victoriei 202 București, Bucuresti 010098",
                        source = Source.API,
                    )
                } else {
                    WGS84Point(
                        44.4490541, 26.0888398,
                        name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                        "RAI - Romantic & Intimate, Calea Victoriei 202 București, Bucuresti 010098",
                        source = Source.API,
                    )
                }
            } else if (htmlParsingSupported) {
                WGS84Point(
                    44.4490541, 26.0888398,
                    name = "RAI - Romantic & Intimate",
                    source = Source.URI,
                )
            } else {
                WGS84Point(
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "RAI - Romantic & Intimate, Calea Victoriei 202 București, Bucuresti 010098",
                    source = Source.URI,
                )
            },
            "https://maps.app.goo.gl/TmbeHMiLEfTBws9EA",
        )
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(
                    52.4842015, 13.4167277,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Volkspark Hasenheide, Columbiadamm 160, 12049 Berlin, Germany",
                    source = Source.API,
                )
            } else if (htmlParsingSupported) {
                WGS84Point(
                    52.4842015, 13.4167277,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Volkspark Hasenheide",
                    source = Source.URI,
                )
            } else {
                WGS84Point(
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Volkspark Hasenheide, Columbiadamm 160, 12049 Berlin, Germany",
                    source = Source.URI,
                )
            },
            "https://maps.app.goo.gl/2ZjYqkBPrcgeVoJS6",
            fallbackNames = if (testServer is TestServer.Configured) {
                emptySet()
            } else if (htmlParsingSupported) {
                setOf(
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Hasenheide Park",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Parc public Hasenheide",
                )
            } else {
                emptySet()
            },
        )

        // Place
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(
                    52.4834254, 13.4245399,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Hermannstr. 20, Berlin",
                    source = Source.API,
                )
            } else if (htmlParsingSupported) {
                WGS84Point(
                    52.4834254, 13.4245399,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Hermannstraße 20, 12049 Berlin",
                    source = Source.URI,
                )
            } else {
                WGS84Point(
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Hermannstr. 20, Berlin",
                    source = Source.URI,
                )
            },
            "https://www.google.com/maps/place/Hermannstr.+20,+Berlin/",
            fallbackNames = if (testServer is TestServer.Configured) {
                emptySet()
            } else if (htmlParsingSupported) {
                setOf(
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Hermannstraße 20, 12049 Berlin-Bezirk Neukölln",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Hermannstraße 20, 12049 Berlin-Bezirk Neukölln, Allemagne",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Hermannstraße 20, 12049 Berlin-Bezirk Neukölln, Germany",
                )
            } else {
                emptySet()
            }
        )

        // Directions with waypoints
        testUri(
            if (testServer is TestServer.Configured) {
                persistentListOf(
                    GCJ02MainlandChinaPoint(name = "Paris,France", source = Source.API),
                    GCJ02MainlandChinaPoint(name = "Versailles,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Chartres,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Le+Mans,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Caen,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(
                        49.6338979, -1.622224,
                        name = "Cherbourg,France",
                        source = Source.API,
                    ),
                )
            } else if (htmlParsingSupported) {
                persistentListOf(
                    GCJ02MainlandChinaPoint(
                        48.8575475, 2.3513765,
                        name = "Paris, France",
                        source = Source.URI,
                    ),
                    GCJ02MainlandChinaPoint(
                        48.8022585, 2.1297422,
                        name = "Versailles, 78000 France",
                        source = Source.URI,
                    ),
                    GCJ02MainlandChinaPoint(
                        48.443854, 1.489012,
                        name = "Chartres, 28000, France",
                        source = Source.URI,
                    ),
                    GCJ02MainlandChinaPoint(
                        48.0057867, 0.2015378,
                        name = "Le Mans, France",
                        source = Source.URI,
                    ),
                    GCJ02MainlandChinaPoint(
                        49.1820662, -0.3708324,
                        name = "Caen, 14000, France",
                        source = Source.URI,
                    ),
                    GCJ02MainlandChinaPoint(
                        49.6338979, -1.622224,
                        z = 7.0,
                        name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                        "Cherbourg-en-Cotentin, France",
                        source = Source.URI,
                    ),
                )
            } else {
                persistentListOf(
                    GCJ02MainlandChinaPoint(name = "Paris,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Versailles,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Chartres,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Le+Mans,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Caen,France", source = Source.URI),
                    GCJ02MainlandChinaPoint(name = "Cherbourg,France", source = Source.URI),
                )
            },
            "https://www.google.com/maps/dir/?api=1&origin=Paris,France&destination=Cherbourg,France&travelmode=driving&waypoints=Versailles,France%7CChartres,France%7CLe%2BMans,France%7CCaen,France",
            fallbackNames = setOf(
                @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Cherbourg, Frankreich",
                @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Cherbourg-en-Cotentin",
            ),
        )

        // Directions address
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(43.7481582, -79.6332316, name = "2088 Albion Rd", source = Source.API)
            } else if (htmlParsingSupported) {
                WGS84Point(
                    43.7481, -79.6332,
                    name = "2088 Albion Rd @43.7481,-79.6332",
                    source = Source.HTML_NOT_SEMANTIC,
                )
            } else {
                WGS84Point(name = "2088 Albion Rd @43.7481,-79.6332", source = Source.URI)
            },
            "https://maps.google.com/maps?f=d&daddr=2088%20Albion%20Rd+@43.7481,-79.6332&doflg=ptm&navigate=yes",
        )

        // Directions address with HTTP protocol
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(
                    41.7546935, -70.1102146,
                    name = "284 Paine's Creek Rd, Brewster, MA 02631, USA",
                    source = Source.API,
                )
            } else if (htmlParsingSupported) {
                WGS84Point(
                    41.7546935, -70.1102146,
                    name = "284 Paine's Creek Rd, Brewster, MA 02631, USA",
                    source = Source.URI,
                )
            } else {
                WGS84Point(name = "284 Paine's Creek Rd, Brewster, MA 02631, USA", source = Source.URI)
            },
            "http://maps.google.com/maps?daddr=284%20Paine%27s%20Creek%20Rd,%20Brewster,%20MA%2002631,%20USA",
            fallbackNames = setOf(
                @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "284 Paine's Creek Rd, Brewster, MA 02631, États-Unis",
            )
        )

        // Directions with geocode parameter, which can get stuck at intermediate URI with zero coordinates during web parsing
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(
                    40.6400258, 22.9589454,
                    z = 6.0,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Akropoleos 65, Thessaloniki 546 34, Greece",
                    source = Source.API,
                )
            } else if (htmlParsingSupported) {
                WGS84Point(
                    40.6400537, 22.9589055,
                    z = 6.0,
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Box now Ακροπόλεως 65, Akropoleos 65, Thessaloniki 546 34, Greece",
                    source = Source.URI,
                )
            } else {
                WGS84Point(
                    name = @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Akropoleos 65, Thessaloniki 546 34, Greece",
                    source = Source.URI,
                )
            },
            "https://maps.google.com/maps?oe=utf-8&client=firefox-b&um=1&ie=UTF-8&fb=1&gl=fr&sa=X&geocode=KWmqxjsAOagUMaSMgMRdOas1&daddr=Akropoleos+65,+Thessaloniki+546+34,+Gr%C3%A8ce",
            fallbackNames = if (testServer is TestServer.Configured) {
                setOf(
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Akropoleos 65, Thessaloniki 546 34, Grèce",
                )
            } else if (htmlParsingSupported) {
                setOf(
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Box now Ακροπόλεως 65, Akropoleos 65, Thessaloniki 546 34, Grèce",
                )
            } else {
                setOf(
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
                    "Akropoleos 65, Thessaloniki 546 34, Grèce",
                )
            },
        )

        // Google Navigation URI
        testUri(
            if (testServer is TestServer.Configured) {
                WGS84Point(47.5951518, -122.3316394, name = "Lumen Field", source = Source.API)
            } else if (htmlParsingSupported) {
                WGS84Point(47.5951518, -122.3316394, name = "Lumen Field", source = Source.URI)
            } else {
                WGS84Point(name = "Lumen Field", source = Source.URI)
            },
            "google.navigation:q=Lumen%20Field",
            fallbackNames = if (testServer is TestServer.Configured) {
                emptySet()
            } else if (htmlParsingSupported) {
                setOf(
                    "Seattle Stadium",
                    "Seattle-Stadion",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "Stade de Seattle",
                )
            } else {
                emptySet()
            },
        )

        // No points found
        testUriFails(unsafeUriString = "https://www.google.com/maps/place//")
    }
}
