package page.ooooo.geoshare.data

import android.content.Context
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.AppCategory
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.MimeType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.database.InitialLinks
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.database.findByUUID
import page.ooooo.geoshare.data.di.FakeAppleMapsDisplayLink
import page.ooooo.geoshare.data.di.FakeAppleMapsNavigationLink
import page.ooooo.geoshare.data.di.FakeGoogleMapsDisplayLink
import page.ooooo.geoshare.data.di.FakeGoogleMapsNavigationLink
import page.ooooo.geoshare.data.di.FakeGoogleMapsStreetViewLink
import page.ooooo.geoshare.data.di.FakeMagicEarthDisplayLink
import page.ooooo.geoshare.data.di.FakeMagicEarthNavigationLink
import page.ooooo.geoshare.data.di.FakeOpenStreetMapDisplayLink
import page.ooooo.geoshare.data.di.FakeOpenStreetMapNavigationLink
import page.ooooo.geoshare.data.di.defaultFakeLinks
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Geometries
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.outputs.CopyCoordsDecOutput
import page.ooooo.geoshare.data.outputs.CopyCoordsDegMinSecOutput
import page.ooooo.geoshare.data.outputs.CopyGeoUriOutput
import page.ooooo.geoshare.data.outputs.CopyLinkUriOutput
import page.ooooo.geoshare.data.outputs.CopyNameOutput
import page.ooooo.geoshare.data.outputs.CopyStringOutput
import page.ooooo.geoshare.data.outputs.NoopOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayCartesIGNUrlOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayMagicEarthUriOutput
import page.ooooo.geoshare.data.outputs.OpenIgoOutput
import page.ooooo.geoshare.data.outputs.OpenNavigationGoogleUriOutput
import page.ooooo.geoshare.data.outputs.OpenNavigationMagicEarthUriOutput
import page.ooooo.geoshare.data.outputs.OpenPointsGpxOutput
import page.ooooo.geoshare.data.outputs.OpenRouteGpxOutput
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput
import page.ooooo.geoshare.data.outputs.OpenStreetViewGoogleUriOutput
import page.ooooo.geoshare.data.outputs.OpenUnknownUriOutput
import page.ooooo.geoshare.data.outputs.SavePointGpxOutput
import page.ooooo.geoshare.data.outputs.SavePointToContactOutput
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import page.ooooo.geoshare.data.outputs.SaveRouteGpxOutput
import page.ooooo.geoshare.data.outputs.SendPointOutput
import page.ooooo.geoshare.data.outputs.SendStringOutput
import page.ooooo.geoshare.data.outputs.ShareDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.ShareLinkUriOutput
import page.ooooo.geoshare.data.outputs.ShareNavigationGoogleUriOutput
import page.ooooo.geoshare.data.outputs.SharePointsGpxOutput
import page.ooooo.geoshare.data.outputs.ShareRouteGpxOutput
import page.ooooo.geoshare.data.outputs.ShareStreetViewGoogleUriOutput
import page.ooooo.geoshare.data.preferences.ActivityPointAutomation
import page.ooooo.geoshare.data.preferences.ActivityPointsAutomation
import page.ooooo.geoshare.data.preferences.BasicPointAutomation
import page.ooooo.geoshare.data.preferences.BasicPointsAutomation
import page.ooooo.geoshare.data.preferences.CopyCoordsDecAutomation
import page.ooooo.geoshare.data.preferences.CopyCoordsDegMinSecAutomation
import page.ooooo.geoshare.data.preferences.CopyGeoUriAutomation
import page.ooooo.geoshare.data.preferences.CopyLinkUriAutomation
import page.ooooo.geoshare.data.preferences.CopyNameAutomation
import page.ooooo.geoshare.data.preferences.LinkPointAutomation
import page.ooooo.geoshare.data.preferences.NoopAutomation
import page.ooooo.geoshare.data.preferences.OpenDisplayCartesIGNUrlAutomation
import page.ooooo.geoshare.data.preferences.OpenDisplayGeoUriAutomation
import page.ooooo.geoshare.data.preferences.OpenDisplayMagicEarthUriAutomation
import page.ooooo.geoshare.data.preferences.OpenIgoAutomation
import page.ooooo.geoshare.data.preferences.OpenNavigationGoogleUriAutomation
import page.ooooo.geoshare.data.preferences.OpenNavigationMagicEarthUriAutomation
import page.ooooo.geoshare.data.preferences.OpenRouteOnePointGpxAutomation
import page.ooooo.geoshare.data.preferences.OpenStreetViewGoogleUriAutomation
import page.ooooo.geoshare.data.preferences.SavePointGpxAutomation
import page.ooooo.geoshare.data.preferences.SavePointToContactAutomation
import page.ooooo.geoshare.data.preferences.SavePointsGpxAutomation
import page.ooooo.geoshare.data.preferences.SaveRouteGpxAutomation
import page.ooooo.geoshare.data.preferences.SendPointAutomation
import page.ooooo.geoshare.data.preferences.ShareDisplayGeoUriAutomation
import page.ooooo.geoshare.data.preferences.ShareLinkUriAutomation
import page.ooooo.geoshare.data.preferences.ShareNavigationGoogleUriAutomation
import page.ooooo.geoshare.data.preferences.SharePointsGpxAutomation
import page.ooooo.geoshare.data.preferences.ShareRouteGpxAutomation
import page.ooooo.geoshare.data.preferences.ShareStreetViewGoogleUriAutomation
import page.ooooo.geoshare.data.uri.FakeUriQuote
import java.util.UUID

class OutputRepositoryTest {
    private val mockContext: Context = mock {}
    private val geometries = Geometries(mockContext)
    private val coordinateConverter = CoordinateConverter(geometries)
    private val log = FakeLog
    private val uriQuote = FakeUriQuote
    private val outputRepository = OutputRepository(
        coordinateConverter = coordinateConverter,
        log = log,
        uriQuote = uriQuote,
    )
    private val point = WGS84Point.Kilimanjaro
    private val points = persistentListOf(point)
    private val source = "https://maps.google.com/foo"

    @Test
    fun getPointCopyOutputs_returnsOutputsThatDoNotRequirePackageName() {
        assertEquals(
            listOf(
                CopyCoordsDecOutput(point, coordinateConverter),
                CopyCoordsDegMinSecOutput(point, coordinateConverter),
                CopyNameOutput(point),
                CopyGeoUriOutput(point, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeAppleMapsDisplayLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeAppleMapsNavigationLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeGoogleMapsNavigationLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeOpenStreetMapDisplayLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeOpenStreetMapNavigationLink, coordinateConverter, uriQuote),
            ),
            outputRepository.getPointCopyOutputs(point, defaultFakeLinks),
        )
    }

    @Test
    fun getPointOpenOutputs_returnsFirstSinglePointOutputForEachPassedActivity() {
        assertEquals(
            listOf(
                AppOutputs(
                    packageName = PackageNames.TEST,
                    outputs = listOf(
                        OpenDisplayGeoUriOutput(
                            point,
                            UriActivity(PackageNames.TEST, UriScheme.GEO),
                            coordinateConverter,
                            uriQuote,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.GOOGLE_MAPS,
                    outputs = listOf(
                        OpenDisplayGeoUriOutput(
                            point,
                            UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                            coordinateConverter,
                            uriQuote,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.CARTES_IGN,
                    outputs = listOf(
                        OpenDisplayCartesIGNUrlOutput(
                            point,
                            UriActivity(PackageNames.CARTES_IGN, UriScheme.CARTES_IGN),
                            coordinateConverter,
                            uriQuote,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.IGO,
                    outputs = listOf(
                        OpenIgoOutput(
                            point,
                            IgoActivity(PackageNames.IGO),
                            coordinateConverter,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.MAGIC_EARTH,
                    outputs = listOf(
                        OpenDisplayMagicEarthUriOutput(
                            point,
                            UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                            coordinateConverter,
                            uriQuote,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.SIGNAL,
                    outputs = listOf(
                        SendPointOutput(
                            point,
                            TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN),
                            coordinateConverter,
                            uriQuote,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.TOMTOM,
                    outputs = listOf(
                        OpenRouteOnePointGpxOutput(
                            point,
                            FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                            coordinateConverter,
                            log,
                        ),
                    ),
                ),
            ),
            outputRepository.getPointOpenOutputs(
                point,
                listOf(
                    UriActivity(PackageNames.TEST, UriScheme.GEO),
                    FileActivity(
                        PackageNames.GOOGLE_MAPS,
                        FileType.GPX
                    ), // Will be ignored, because it's for multiple points
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_NAVIGATION),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_STREET_VIEW),
                    UriActivity(PackageNames.CARTES_IGN, UriScheme.CARTES_IGN),
                    IgoActivity(PackageNames.IGO),
                    UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                    TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN),
                    FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                ),
                emptySet(),
            ),
        )
    }

    @Test
    fun getPointOpenOutputs_doesNotReturnOutputsForHiddenApps() {
        assertEquals(
            listOf(
                AppOutputs(
                    packageName = PackageNames.TEST,
                    outputs = listOf(
                        OpenDisplayGeoUriOutput(
                            point,
                            UriActivity(PackageNames.TEST, UriScheme.GEO),
                            coordinateConverter,
                            uriQuote,
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.TOMTOM,
                    outputs = listOf(
                        OpenRouteOnePointGpxOutput(
                            point,
                            FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                            coordinateConverter,
                            log,
                        ),
                    ),
                ),
            ),
            outputRepository.getPointOpenOutputs(
                point,
                listOf(
                    UriActivity(PackageNames.TEST, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_NAVIGATION),
                    FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                ),
                setOf(
                    PackageNames.GOOGLE_MAPS,
                    PackageNames.MAGIC_EARTH,
                ),
            ),
        )
    }

    @Test
    fun getPointSaveOutputs_returnsHardCodedOutputs() {
        assertEquals(
            listOf(
                SavePointGpxOutput(point, coordinateConverter),
                SavePointToContactOutput(point, coordinateConverter),
            ),
            outputRepository.getPointSaveOutputs(point),
        )
    }

    @Test
    fun getPointsSaveOutputs_returnsHardCodedOutputs() {
        assertEquals(
            listOf(
                SaveRouteGpxOutput(points, coordinateConverter),
                SavePointsGpxOutput(points, coordinateConverter),
            ),
            outputRepository.getPointsSaveOutputs(points),
        )
    }

    @Test
    fun getPointsShareOutputs_returnsHardCodedOutputs() {
        assertEquals(
            listOf(
                ShareRouteGpxOutput(points, coordinateConverter),
                SharePointsGpxOutput(points, coordinateConverter),
            ),
            outputRepository.getPointsShareOutputs(points),
        )
    }

    @Test
    fun getAppsOutputs_returnOutputsThatSupportPassedActivities() {
        assertEquals(
            AppsOutputs(
                mapAppsOutputs = listOf(
                    AppOutputs(
                        packageName = PackageNames.TEST,
                        outputs = listOf(
                            OpenDisplayGeoUriOutput(
                                point,
                                UriActivity(PackageNames.TEST, UriScheme.GEO),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                    AppOutputs(
                        packageName = PackageNames.GOOGLE_MAPS,
                        outputs = listOf(
                            OpenDisplayGeoUriOutput(
                                point,
                                UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                                coordinateConverter,
                                uriQuote,
                            ),
                            OpenNavigationGoogleUriOutput(
                                point,
                                UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_NAVIGATION),
                                coordinateConverter,
                                uriQuote,
                            ),
                            OpenStreetViewGoogleUriOutput(
                                point,
                                UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_STREET_VIEW),
                                coordinateConverter,
                                uriQuote,
                            ),
                            OpenRouteGpxOutput(
                                points,
                                FileActivity(PackageNames.GOOGLE_MAPS, FileType.GPX),
                                coordinateConverter,
                                log,
                            ),
                            OpenPointsGpxOutput(
                                points,
                                FileActivity(PackageNames.GOOGLE_MAPS, FileType.GPX),
                                coordinateConverter,
                                log
                            ),
                        )
                    ),
                    AppOutputs(
                        packageName = PackageNames.CARTES_IGN,
                        outputs = listOf(
                            OpenDisplayCartesIGNUrlOutput(
                                point,
                                UriActivity(PackageNames.CARTES_IGN, UriScheme.CARTES_IGN),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                    AppOutputs(
                        packageName = PackageNames.IGO,
                        outputs = listOf(
                            OpenIgoOutput(
                                point,
                                IgoActivity(PackageNames.IGO),
                                coordinateConverter,
                            ),
                        )
                    ),
                    AppOutputs(
                        packageName = PackageNames.MAGIC_EARTH,
                        outputs = listOf(
                            OpenDisplayMagicEarthUriOutput(
                                point,
                                UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                                coordinateConverter,
                                uriQuote,
                            ),
                            OpenNavigationMagicEarthUriOutput(
                                point,
                                UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                    AppOutputs(
                        packageName = PackageNames.TOMTOM,
                        outputs = listOf(
                            OpenRouteOnePointGpxOutput(
                                point,
                                FileActivity(PackageNames.TOMTOM, fileType = FileType.GPX_ONE_POINT),
                                coordinateConverter,
                                log,
                            ),
                        )
                    ),
                ),
                messagingAppsOutputs = listOf(
                    AppOutputs(
                        packageName = PackageNames.SIGNAL,
                        outputs = listOf(
                            SendPointOutput(
                                point,
                                TextActivity(
                                    PackageNames.SIGNAL,
                                    MimeType.TEXT_PLAIN,
                                    category = AppCategory.MESSAGING,
                                ),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                ),
                exampleAppOutputs = AppOutputs(
                    packageName = PackageNames.GOOGLE_MAPS,
                    outputs = listOf(
                        OpenDisplayGeoUriOutput(
                            point,
                            UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                            coordinateConverter,
                            uriQuote,
                        ),
                        OpenNavigationGoogleUriOutput(
                            point,
                            UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_NAVIGATION),
                            coordinateConverter,
                            uriQuote,
                        ),
                        OpenStreetViewGoogleUriOutput(
                            point,
                            UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_STREET_VIEW),
                            coordinateConverter,
                            uriQuote,
                        ),
                        OpenRouteGpxOutput(
                            points,
                            FileActivity(PackageNames.GOOGLE_MAPS, FileType.GPX),
                            coordinateConverter,
                            log,
                        ),
                        OpenPointsGpxOutput(
                            points,
                            FileActivity(PackageNames.GOOGLE_MAPS, FileType.GPX),
                            coordinateConverter,
                            log,
                        ),
                    )
                ),
            ),
            outputRepository.getAppsOutputs(
                point,
                points,
                source,
                listOf(
                    UriActivity(PackageNames.TEST, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_NAVIGATION),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_STREET_VIEW),
                    FileActivity(PackageNames.GOOGLE_MAPS, FileType.GPX),
                    UriActivity(PackageNames.CARTES_IGN, UriScheme.CARTES_IGN),
                    IgoActivity(PackageNames.IGO),
                    UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                    TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN, category = AppCategory.MESSAGING),
                    FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                ),
                emptySet(),
            ),
        )
    }

    @Test
    fun getAppsOutputs_whenTextActivityIsNotMessagingApp_returnsItAsMapApp() {
        assertEquals(
            AppsOutputs(
                mapAppsOutputs = listOf(
                    AppOutputs(
                        packageName = PackageNames.MY_BMW_ROW,
                        outputs = listOf(
                            SendPointOutput(
                                point,
                                TextActivity(PackageNames.MY_BMW_ROW, MimeType.TEXT_PLAIN),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                ),
                messagingAppsOutputs = listOf(
                    AppOutputs(
                        packageName = PackageNames.SIGNAL,
                        outputs = listOf(
                            SendPointOutput(
                                point,
                                TextActivity(
                                    PackageNames.SIGNAL,
                                    MimeType.TEXT_PLAIN,
                                    category = AppCategory.MESSAGING
                                ),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                ),
            ),
            outputRepository.getAppsOutputs(
                point,
                points,
                source,
                listOf(
                    TextActivity(PackageNames.MY_BMW_ROW, MimeType.TEXT_PLAIN),
                    TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN, category = AppCategory.MESSAGING),
                ),
                emptySet(),
            ),
        )
    }

    @Test
    fun getAppsOutputs_doesNotReturnOutputsForHiddenApps() {
        assertEquals(
            AppsOutputs(
                mapAppsOutputs = listOf(
                    AppOutputs(
                        packageName = PackageNames.TEST,
                        outputs = listOf(
                            OpenDisplayGeoUriOutput(
                                point,
                                UriActivity(PackageNames.TEST, UriScheme.GEO),
                                coordinateConverter,
                                uriQuote,
                            ),
                        )
                    ),
                    AppOutputs(
                        packageName = PackageNames.TOMTOM,
                        outputs = listOf(
                            OpenRouteOnePointGpxOutput(
                                point,
                                FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                                coordinateConverter,
                                log,
                            ),
                        )
                    ),
                ),
            ),
            outputRepository.getAppsOutputs(
                point,
                points,
                source,
                listOf(
                    UriActivity(PackageNames.TEST, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GEO),
                    UriActivity(PackageNames.GOOGLE_MAPS, UriScheme.GOOGLE_NAVIGATION),
                    FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                ),
                setOf(
                    PackageNames.GOOGLE_MAPS,
                    PackageNames.MAGIC_EARTH,
                ),
            ),
        )
    }

    @Test
    fun getLinksOutputs_returnsOutputsForLinksThatHaveAppEnabled() {
        assertEquals(
            listOf(
                LinkOutputs(
                    group = "Apple Maps",
                    outputs = listOf(
                        ShareLinkUriOutput(point, FakeAppleMapsDisplayLink, coordinateConverter, uriQuote),
                        ShareLinkUriOutput(point, FakeAppleMapsNavigationLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeAppleMapsDisplayLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeAppleMapsNavigationLink, coordinateConverter, uriQuote),
                    ),
                ),
                LinkOutputs(
                    group = "Google Maps",
                    outputs = listOf(
                        ShareLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                        ShareLinkUriOutput(point, FakeGoogleMapsNavigationLink, coordinateConverter, uriQuote),
                        ShareLinkUriOutput(point, FakeGoogleMapsStreetViewLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeGoogleMapsNavigationLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeGoogleMapsStreetViewLink, coordinateConverter, uriQuote),
                    ),
                ),
                LinkOutputs(
                    group = "Magic Earth",
                    outputs = listOf(
                        ShareLinkUriOutput(point, FakeMagicEarthDisplayLink, coordinateConverter, uriQuote),
                        ShareLinkUriOutput(point, FakeMagicEarthNavigationLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeMagicEarthDisplayLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeMagicEarthNavigationLink, coordinateConverter, uriQuote),
                    ),
                ),
                LinkOutputs(
                    group = "OpenStreetMap",
                    outputs = listOf(
                        ShareLinkUriOutput(point, FakeOpenStreetMapDisplayLink, coordinateConverter, uriQuote),
                        ShareLinkUriOutput(point, FakeOpenStreetMapNavigationLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeOpenStreetMapDisplayLink, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, FakeOpenStreetMapNavigationLink, coordinateConverter, uriQuote),
                    ),
                ),
            ),
            outputRepository.getLinksOutputs(point, defaultFakeLinks),
        )
    }

    @Test
    fun getLinksOutputs_returnsOutputsGroupedByLinkGroupOrName() {
        val linkInFirstGroupWithoutExplicitGroup = Link(
            group = "",
            name = "first",
            appEnabled = true,
            coordsUriTemplate = "https://www.example.com/first/{lat}/{lon}",
        )
        val linkInFirstGroup = Link(
            group = "first",
            name = "first navigation",
            appEnabled = true,
            coordsUriTemplate = "https://www.example.com/first/navigation/{lat}/{lon}",
        )
        val linkInSecondGroup = Link(
            group = "second",
            name = "second",
            appEnabled = true,
            coordsUriTemplate = "https://www.example.com/second/{lat}/{lon}",
        )
        assertEquals(
            listOf(
                LinkOutputs(
                    group = "first",
                    outputs = listOf(
                        ShareLinkUriOutput(point, linkInFirstGroupWithoutExplicitGroup, coordinateConverter, uriQuote),
                        ShareLinkUriOutput(point, linkInFirstGroup, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, linkInFirstGroupWithoutExplicitGroup, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, linkInFirstGroup, coordinateConverter, uriQuote),
                    ),
                ),
                LinkOutputs(
                    group = "second",
                    outputs = listOf(
                        ShareLinkUriOutput(point, linkInSecondGroup, coordinateConverter, uriQuote),
                        CopyLinkUriOutput(point, linkInSecondGroup, coordinateConverter, uriQuote),
                    ),
                )
            ),
            outputRepository.getLinksOutputs(
                point,
                listOf(
                    linkInFirstGroupWithoutExplicitGroup,
                    linkInFirstGroup,
                    linkInSecondGroup,
                )
            ),
        )
    }

    @Test
    fun getPointChipsOutputs_returnsOutputsForLinksThatHaveChipEnabled() {
        assertEquals(
            listOf(
                CopyGeoUriOutput(point, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeOpenStreetMapDisplayLink, coordinateConverter, uriQuote),
            ),
            outputRepository.getPointChipsOutputs(point, defaultFakeLinks),
        )
    }

    @Test
    fun getPointsChipsOutputs_returnsHardCodedOutputs() {
        assertEquals(
            listOf(
                ShareRouteGpxOutput(points, coordinateConverter),
                SaveRouteGpxOutput(points, coordinateConverter),
                SavePointsGpxOutput(points, coordinateConverter),
            ),
            outputRepository.getPointsChipsOutputs(points),
        )
    }

    @Test
    fun getSourceCopyOutput_returnsHardCodedOutput() {
        assertEquals(
            CopyStringOutput(source),
            outputRepository.getSourceCopyOutput(source),
        )
    }

    @Test
    fun getSourceAppsOutputs_returnsOutputsForTextActivityAndUriActivityAndIgnoresFileActivity() {
        assertEquals(
            listOf(
                AppOutputs(
                    packageName = PackageNames.OSMAND_PLUS,
                    outputs = listOf(
                        OpenUnknownUriOutput(
                            source,
                            UriActivity(packageName = PackageNames.OSMAND_PLUS, uriScheme = UriScheme.GEO),
                        ),
                    ),
                ),
                AppOutputs(
                    packageName = PackageNames.CONVERSATIONS,
                    outputs = listOf(
                        SendStringOutput(
                            source,
                            TextActivity(packageName = PackageNames.CONVERSATIONS, mimeType = MimeType.TEXT_PLAIN),
                        ),
                    ),
                ),
            ),
            outputRepository.getSourceAppsOutputs(
                source,
                listOf(
                    UriActivity(packageName = PackageNames.OSMAND_PLUS, uriScheme = UriScheme.GEO),
                    TextActivity(packageName = PackageNames.CONVERSATIONS, mimeType = MimeType.TEXT_PLAIN),
                    FileActivity(packageName = PackageNames.COMAPS_FDROID, fileType = FileType.GPX),
                )
            )
        )
    }

    @Test
    fun toOutput_convertsAllAutomationsToOutputs() = runTest {
        assertEquals(
            listOf(
                listOf(
                    NoopOutput,
                ),
                listOf(
                    CopyCoordsDecOutput(point, coordinateConverter),
                    CopyCoordsDegMinSecOutput(point, coordinateConverter),
                    CopyNameOutput(point),
                    CopyGeoUriOutput(point, coordinateConverter, uriQuote),
                    ShareDisplayGeoUriOutput(point, coordinateConverter, uriQuote),
                    ShareNavigationGoogleUriOutput(point, coordinateConverter, uriQuote),
                    ShareStreetViewGoogleUriOutput(point, coordinateConverter, uriQuote),
                    SavePointGpxOutput(point, coordinateConverter),
                    SavePointToContactOutput(point, coordinateConverter),
                ),
                listOf(
                    ShareRouteGpxOutput(points, coordinateConverter),
                    SharePointsGpxOutput(points, coordinateConverter),
                    SaveRouteGpxOutput(points, coordinateConverter),
                    SavePointsGpxOutput(points, coordinateConverter),
                ),
                listOf(
                    OpenDisplayCartesIGNUrlOutput(
                        point,
                        UriActivity(PackageNames.CARTES_IGN, UriScheme.CARTES_IGN),
                        coordinateConverter,
                        uriQuote,
                    ),
                    OpenDisplayMagicEarthUriOutput(
                        point,
                        UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                        coordinateConverter,
                        uriQuote,
                    ),
                    OpenNavigationMagicEarthUriOutput(
                        point,
                        UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                        coordinateConverter,
                        uriQuote,
                    ),
                    OpenIgoOutput(
                        point,
                        IgoActivity(PackageNames.IGO),
                        coordinateConverter,
                    ),
                    SendPointOutput(
                        point,
                        TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN),
                        coordinateConverter,
                        uriQuote,
                    ),
                    OpenRouteOnePointGpxOutput(
                        point,
                        FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                        coordinateConverter,
                        log,
                    ),
                    OpenDisplayGeoUriOutput(
                        point,
                        UriActivity(PackageNames.TEST, UriScheme.GEO),
                        coordinateConverter,
                        uriQuote
                    ),
                ),
                listOf(
                    ShareLinkUriOutput(point, FakeAppleMapsDisplayLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeAppleMapsNavigationLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeAppleMapsDisplayLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeAppleMapsNavigationLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeGoogleMapsNavigationLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeGoogleMapsStreetViewLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeGoogleMapsNavigationLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeGoogleMapsStreetViewLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeMagicEarthDisplayLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeMagicEarthNavigationLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeMagicEarthDisplayLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeMagicEarthNavigationLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeOpenStreetMapDisplayLink, coordinateConverter, uriQuote),
                    ShareLinkUriOutput(point, FakeOpenStreetMapNavigationLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeOpenStreetMapDisplayLink, coordinateConverter, uriQuote),
                    CopyLinkUriOutput(point, FakeOpenStreetMapNavigationLink, coordinateConverter, uriQuote),
                ),
            ),
            listOf(
                listOf(
                    NoopAutomation,
                ),
                listOf(
                    CopyCoordsDecAutomation,
                    CopyCoordsDegMinSecAutomation,
                    CopyNameAutomation,
                    CopyGeoUriAutomation,
                    ShareDisplayGeoUriAutomation,
                    ShareNavigationGoogleUriAutomation,
                    ShareStreetViewGoogleUriAutomation,
                    SavePointGpxAutomation,
                    SavePointToContactAutomation,
                ),
                listOf(
                    ShareRouteGpxAutomation,
                    SharePointsGpxAutomation,
                    SaveRouteGpxAutomation,
                    SavePointsGpxAutomation,
                ),
                listOf(
                    OpenDisplayCartesIGNUrlAutomation(PackageNames.CARTES_IGN),
                    OpenDisplayMagicEarthUriAutomation(PackageNames.MAGIC_EARTH),
                    OpenNavigationMagicEarthUriAutomation(PackageNames.MAGIC_EARTH),
                    OpenIgoAutomation(PackageNames.IGO),
                    SendPointAutomation(PackageNames.SIGNAL),
                    OpenRouteOnePointGpxAutomation(PackageNames.TOMTOM),
                    OpenDisplayGeoUriAutomation(PackageNames.TEST),
                ),
                listOf(
                    ShareLinkUriAutomation(FakeAppleMapsDisplayLink.uuid),
                    ShareLinkUriAutomation(FakeAppleMapsNavigationLink.uuid),
                    CopyLinkUriAutomation(FakeAppleMapsDisplayLink.uuid),
                    CopyLinkUriAutomation(FakeAppleMapsNavigationLink.uuid),
                    ShareLinkUriAutomation(FakeGoogleMapsDisplayLink.uuid),
                    ShareLinkUriAutomation(FakeGoogleMapsNavigationLink.uuid),
                    ShareLinkUriAutomation(FakeGoogleMapsStreetViewLink.uuid),
                    CopyLinkUriAutomation(FakeGoogleMapsDisplayLink.uuid),
                    CopyLinkUriAutomation(FakeGoogleMapsNavigationLink.uuid),
                    CopyLinkUriAutomation(FakeGoogleMapsStreetViewLink.uuid),
                    ShareLinkUriAutomation(FakeMagicEarthDisplayLink.uuid),
                    ShareLinkUriAutomation(FakeMagicEarthNavigationLink.uuid),
                    CopyLinkUriAutomation(FakeMagicEarthDisplayLink.uuid),
                    CopyLinkUriAutomation(FakeMagicEarthNavigationLink.uuid),
                    ShareLinkUriAutomation(FakeOpenStreetMapDisplayLink.uuid),
                    ShareLinkUriAutomation(FakeOpenStreetMapNavigationLink.uuid),
                    CopyLinkUriAutomation(FakeOpenStreetMapDisplayLink.uuid),
                    CopyLinkUriAutomation(FakeOpenStreetMapNavigationLink.uuid),
                ),
            ).map { group ->
                group.map { automation ->
                    when (automation) {
                        is ActivityPointAutomation -> automation.toOutput(point, coordinateConverter)
                        is ActivityPointsAutomation -> automation.toOutput(points, coordinateConverter)
                        is BasicPointAutomation -> automation.toOutput(point, coordinateConverter)
                        is BasicPointsAutomation -> automation.toOutput(points, coordinateConverter)
                        is LinkPointAutomation -> defaultFakeLinks.findByUUID(automation.linkUUID)?.let { link ->
                            automation.toOutput(point, coordinateConverter, link)
                        }
                    }
                }
            },
        )
    }

    @Test
    fun toOutput_convertsAllOldAutomationsToOutputs() = runTest {
        assertEquals(
            listOf(
                CopyLinkUriOutput(point, FakeAppleMapsNavigationLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeAppleMapsDisplayLink, coordinateConverter, uriQuote),
                CopyCoordsDecOutput(point, coordinateConverter),
                CopyCoordsDegMinSecOutput(point, coordinateConverter),
                CopyGeoUriOutput(point, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeGoogleMapsNavigationLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeGoogleMapsStreetViewLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeGoogleMapsDisplayLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeMagicEarthNavigationLink, coordinateConverter, uriQuote),
                CopyLinkUriOutput(point, FakeMagicEarthDisplayLink, coordinateConverter, uriQuote),
                NoopOutput,
                OpenDisplayGeoUriOutput(point, UriActivity(PackageNames.TEST, UriScheme.GEO), coordinateConverter, uriQuote),
                OpenNavigationGoogleUriOutput(
                    point,
                    UriActivity(PackageNames.TEST, UriScheme.GOOGLE_NAVIGATION),
                    coordinateConverter,
                    uriQuote,
                ),
                OpenStreetViewGoogleUriOutput(
                    point,
                    UriActivity(PackageNames.TEST, UriScheme.GOOGLE_STREET_VIEW),
                    coordinateConverter,
                    uriQuote,
                ),
                OpenRouteOnePointGpxOutput(
                    point,
                    FileActivity(PackageNames.TEST, FileType.GPX_ONE_POINT),
                    coordinateConverter,
                    log,
                ),
                OpenNavigationMagicEarthUriOutput(
                    point,
                    UriActivity(PackageNames.TEST, UriScheme.MAGIC_EARTH),
                    coordinateConverter,
                    uriQuote,
                ),
                SavePointsGpxOutput(points, coordinateConverter),
                ShareDisplayGeoUriOutput(point, coordinateConverter, uriQuote),
                ShareRouteGpxOutput(points, coordinateConverter),
            ),
            listOf(
                CopyLinkUriAutomation(UUID.fromString(InitialLinks.APPLE_MAPS_NAVIGATION_UUID)),
                CopyLinkUriAutomation(UUID.fromString(InitialLinks.APPLE_MAPS_DISPLAY_UUID)),
                CopyCoordsDecAutomation,
                CopyCoordsDegMinSecAutomation,
                CopyGeoUriAutomation,
                CopyLinkUriAutomation(UUID.fromString("64b0b360-24ec-4113-9056-314223c6e19a")),
                CopyLinkUriAutomation(UUID.fromString("9d7cd113-ce01-4b8b-82fe-856956b8b20a")),
                CopyLinkUriAutomation(UUID.fromString(InitialLinks.GOOGLE_MAPS_DISPLAY_UUID)),
                CopyLinkUriAutomation(UUID.fromString("ee4f961c-44b0-4cb6-baad-1ed28edb8ec7")),
                CopyLinkUriAutomation(UUID.fromString("b109970a-aef8-4482-9879-52e128fd0e07")),
                NoopAutomation,
                OpenDisplayGeoUriAutomation(PackageNames.TEST),
                OpenNavigationGoogleUriAutomation(PackageNames.TEST),
                OpenStreetViewGoogleUriAutomation(PackageNames.TEST),
                OpenRouteOnePointGpxAutomation(PackageNames.TEST),
                OpenNavigationMagicEarthUriAutomation(PackageNames.TEST),
                SavePointsGpxAutomation,
                ShareDisplayGeoUriAutomation,
                ShareRouteGpxAutomation,
            ).map { automation ->
                when (automation) {
                    is ActivityPointAutomation -> automation.toOutput(point, coordinateConverter)
                    is ActivityPointsAutomation -> automation.toOutput(points, coordinateConverter)
                    is BasicPointAutomation -> automation.toOutput(point, coordinateConverter)
                    is BasicPointsAutomation -> automation.toOutput(points, coordinateConverter)
                    is LinkPointAutomation ->
                        when (automation.linkUUID) {
                            UUID.fromString(InitialLinks.APPLE_MAPS_DISPLAY_UUID) -> FakeAppleMapsDisplayLink
                            UUID.fromString(InitialLinks.APPLE_MAPS_NAVIGATION_UUID) -> FakeAppleMapsNavigationLink
                            UUID.fromString(InitialLinks.GOOGLE_MAPS_DISPLAY_UUID) -> FakeGoogleMapsDisplayLink
                            UUID.fromString("64b0b360-24ec-4113-9056-314223c6e19a") -> FakeGoogleMapsNavigationLink
                            UUID.fromString("9d7cd113-ce01-4b8b-82fe-856956b8b20a") -> FakeGoogleMapsStreetViewLink
                            UUID.fromString("b109970a-aef8-4482-9879-52e128fd0e07") -> FakeMagicEarthDisplayLink
                            UUID.fromString("ee4f961c-44b0-4cb6-baad-1ed28edb8ec7") -> FakeMagicEarthNavigationLink
                            else -> null
                        }?.let { link ->
                            automation.toOutput(point, coordinateConverter, link)
                        }
                }
            },
        )
    }
}
