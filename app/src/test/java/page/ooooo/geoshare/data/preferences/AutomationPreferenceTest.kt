package page.ooooo.geoshare.data.preferences

import android.graphics.drawable.Drawable
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.android.AppDetail
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.MimeType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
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
import page.ooooo.geoshare.data.log.FakeLog

class AutomationPreferenceTest {
    @Test
    fun getOptionGroups_returnsAllAutomations() = runTest {
        assertEquals(
            listOf(
                listOf(
                    AutomationOption(NoopAutomation),
                ),
                listOf(
                    AutomationOption(CopyCoordsDecAutomation),
                    AutomationOption(CopyCoordsDegMinSecAutomation),
                    AutomationOption(CopyNameAutomation),
                    AutomationOption(CopyGeoUriAutomation),
                    AutomationOption(ShareDisplayGeoUriAutomation),
                    AutomationOption(ShareNavigationGoogleUriAutomation),
                    AutomationOption(ShareStreetViewGoogleUriAutomation),
                    AutomationOption(SavePointGpxAutomation),
                    AutomationOption(SavePointToContactAutomation),
                ),
                listOf(
                    AutomationOption(ShareRouteGpxAutomation),
                    AutomationOption(SharePointsGpxAutomation),
                    AutomationOption(SaveRouteGpxAutomation),
                    AutomationOption(SavePointsGpxAutomation),
                ),
                listOf(
                    AutomationOption(OpenDisplayGeoUriAutomation(PackageNames.TEST)),
                    AutomationOption(OpenDisplayMagicEarthUriAutomation(PackageNames.MAGIC_EARTH)),
                    AutomationOption(OpenNavigationMagicEarthUriAutomation(PackageNames.MAGIC_EARTH)),
                    AutomationOption(OpenRouteOnePointGpxAutomation(PackageNames.TOMTOM)),
                    AutomationOption(OpenIgoAutomation(PackageNames.IGO)),
                    AutomationOption(SendPointAutomation(PackageNames.SIGNAL)),
                ),
                listOf(
                    AutomationOption(ShareLinkUriAutomation(FakeAppleMapsDisplayLink.uuid), FakeAppleMapsDisplayLink),
                    AutomationOption(
                        ShareLinkUriAutomation(FakeAppleMapsNavigationLink.uuid),
                        FakeAppleMapsNavigationLink
                    ),
                    AutomationOption(CopyLinkUriAutomation(FakeAppleMapsDisplayLink.uuid), FakeAppleMapsDisplayLink),
                    AutomationOption(
                        CopyLinkUriAutomation(FakeAppleMapsNavigationLink.uuid),
                        FakeAppleMapsNavigationLink
                    ),
                    AutomationOption(ShareLinkUriAutomation(FakeGoogleMapsDisplayLink.uuid), FakeGoogleMapsDisplayLink),
                    AutomationOption(
                        ShareLinkUriAutomation(FakeGoogleMapsNavigationLink.uuid),
                        FakeGoogleMapsNavigationLink
                    ),
                    AutomationOption(
                        ShareLinkUriAutomation(FakeGoogleMapsStreetViewLink.uuid),
                        FakeGoogleMapsStreetViewLink
                    ),
                    AutomationOption(CopyLinkUriAutomation(FakeGoogleMapsDisplayLink.uuid), FakeGoogleMapsDisplayLink),
                    AutomationOption(
                        CopyLinkUriAutomation(FakeGoogleMapsNavigationLink.uuid),
                        FakeGoogleMapsNavigationLink
                    ),
                    AutomationOption(
                        CopyLinkUriAutomation(FakeGoogleMapsStreetViewLink.uuid),
                        FakeGoogleMapsStreetViewLink
                    ),
                    AutomationOption(ShareLinkUriAutomation(FakeMagicEarthDisplayLink.uuid), FakeMagicEarthDisplayLink),
                    AutomationOption(
                        ShareLinkUriAutomation(FakeMagicEarthNavigationLink.uuid),
                        FakeMagicEarthNavigationLink
                    ),
                    AutomationOption(CopyLinkUriAutomation(FakeMagicEarthDisplayLink.uuid), FakeMagicEarthDisplayLink),
                    AutomationOption(
                        CopyLinkUriAutomation(FakeMagicEarthNavigationLink.uuid),
                        FakeMagicEarthNavigationLink
                    ),
                    AutomationOption(
                        ShareLinkUriAutomation(FakeOpenStreetMapDisplayLink.uuid),
                        FakeOpenStreetMapDisplayLink
                    ),
                    AutomationOption(
                        ShareLinkUriAutomation(FakeOpenStreetMapNavigationLink.uuid),
                        FakeOpenStreetMapNavigationLink
                    ),
                    AutomationOption(
                        CopyLinkUriAutomation(FakeOpenStreetMapDisplayLink.uuid),
                        FakeOpenStreetMapDisplayLink
                    ),
                    AutomationOption(
                        CopyLinkUriAutomation(FakeOpenStreetMapNavigationLink.uuid),
                        FakeOpenStreetMapNavigationLink
                    ),
                ),
            ),
            AutomationPreference.getOptionGroups(
                activities = listOf(
                    IgoActivity(PackageNames.IGO),
                    UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                    TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN),
                    UriActivity(PackageNames.TEST, UriScheme.GEO),
                    FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                ),
                hiddenApps = emptySet(),
                links = defaultFakeLinks,
                appDetails = emptyMap(),
            ),
        )
    }

    @Test
    fun getOptionGroups_returnsActivityAutomationsSortedByAppLabelOrPackageName() = runTest {
        val icon: Drawable = mock()
        assertEquals(
            listOf(
                AutomationOption(OpenDisplayGeoUriAutomation(PackageNames.OSMAND_PLUS)),
                AutomationOption(SendPointAutomation(PackageNames.SIGNAL)),
                AutomationOption(OpenDisplayGeoUriAutomation("com.example.a")),
                AutomationOption(OpenDisplayGeoUriAutomation("com.example.z")),
            ),
            AutomationPreference
                .getOptionGroups(
                    activities = listOf(
                        UriActivity("com.example.z", UriScheme.GEO),
                        UriActivity("com.example.a", UriScheme.GEO),
                        TextActivity(PackageNames.SIGNAL, MimeType.TEXT_PLAIN),
                        UriActivity(PackageNames.OSMAND_PLUS, UriScheme.GEO),
                    ),
                    hiddenApps = emptySet(),
                    links = defaultFakeLinks,
                    appDetails = mapOf(
                        PackageNames.OSMAND_PLUS to AppDetail(PackageNames.OSMAND_PLUS, "OsmAnd", icon),
                        PackageNames.SIGNAL to AppDetail(PackageNames.SIGNAL, "Signal", icon),
                    ),
                )
                .firstOrNull { optionGroup ->
                    optionGroup.all { option ->
                        option.automation is ActivityPointAutomation || option.automation is ActivityPointsAutomation
                    }
                },
        )
    }

    @Test
    fun getOptionGroups_doesNotReturnAutomationsForHiddenApps() = runTest {
        assertEquals(
            listOf(
                listOf(
                    AutomationOption(NoopAutomation),
                ),
                listOf(
                    AutomationOption(CopyCoordsDecAutomation),
                    AutomationOption(CopyCoordsDegMinSecAutomation),
                    AutomationOption(CopyNameAutomation),
                    AutomationOption(CopyGeoUriAutomation),
                    AutomationOption(ShareDisplayGeoUriAutomation),
                    AutomationOption(ShareNavigationGoogleUriAutomation),
                    AutomationOption(ShareStreetViewGoogleUriAutomation),
                    AutomationOption(SavePointGpxAutomation),
                    AutomationOption(SavePointToContactAutomation),
                ),
                listOf(
                    AutomationOption(ShareRouteGpxAutomation),
                    AutomationOption(SharePointsGpxAutomation),
                    AutomationOption(SaveRouteGpxAutomation),
                    AutomationOption(SavePointsGpxAutomation),
                ),
                listOf(
                    AutomationOption(OpenDisplayGeoUriAutomation(PackageNames.TEST)),
                    AutomationOption(OpenRouteOnePointGpxAutomation(PackageNames.TOMTOM)),
                ),
            ),
            AutomationPreference.getOptionGroups(
                activities = listOf(
                    UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                    UriActivity(PackageNames.TEST, UriScheme.GEO),
                    FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
                ),
                hiddenApps = setOf(PackageNames.MAGIC_EARTH),
                links = emptyList(),
                appDetails = emptyMap(),
            ),
        )
    }

    @Test
    fun getValue_serializedStringIsInvalid_returnsNoop() {
        assertEquals(
            NoopAutomation,
            AutomationPreference.getValue(
                preferencesOf(
                    stringPreferencesKey("automation") to "spam",
                    stringPreferencesKey("automation_package_name") to PackageNames.TEST,
                ),
                log = FakeLog,
            )
        )
    }

    @Test
    fun getValue_forEachSerializedString_returnsAutomation() {
        AutomationPreference.getOptionGroups(
            activities = listOf(
                IgoActivity(PackageNames.IGO),
                UriActivity(PackageNames.TEST, UriScheme.GEO),
                UriActivity(PackageNames.MAGIC_EARTH, UriScheme.MAGIC_EARTH),
                FileActivity(PackageNames.TOMTOM, FileType.GPX_ONE_POINT),
            ),
            hiddenApps = emptySet(),
            links = defaultFakeLinks,
            appDetails = emptyMap(),
        ).flatten().forEach { expectedAutomationOption ->
            val preferences = mutablePreferencesOf()
            AutomationPreference.setValue(preferences, expectedAutomationOption.automation, log = FakeLog)
            assertEquals(
                expectedAutomationOption.automation,
                AutomationPreference.getValue(preferences, log = FakeLog),
            )
        }
    }

    @Test
    fun getValue_serializedStringContainsUnknownProperties_returnsAutomation() {
        val preferences = mutablePreferencesOf(
            stringPreferencesKey("automation") to """{"type":"OPEN_APP","packageName":"${PackageNames.TEST}","spam":"spam"}""",
        )
        assertEquals(
            OpenDisplayGeoUriAutomation(PackageNames.TEST),
            AutomationPreference.getValue(preferences, log = FakeLog),
        )
    }

    @Test
    fun getValue_oldTypeIsInvalid_returnsNoop() {
        assertEquals(
            NoopAutomation,
            AutomationPreference.getValue(
                preferencesOf(
                    stringPreferencesKey("automation") to "spam",
                    stringPreferencesKey("automation_package_name") to PackageNames.TEST,
                ),
                log = FakeLog,
            )
        )
    }

    @Test
    fun getValue_forEachOldTypeAndPackageName_returnsAutomation() =
        runTest {
            @Suppress("DEPRECATION")
            for ((testOldAutomationType, expectedAutomation) in mapOf(
                "COPY_APPLE_MAPS_NAVIGATE_TO_URI" to CopyLinkNavigationAppleMapsUriAutomation,
                "COPY_APPLE_MAPS_URI" to CopyLinkDisplayAppleMapsUriAutomation,
                "COPY_COORDS_DEC" to CopyCoordsDecAutomation,
                "COPY_COORDS_NSWE_DEC" to CopyCoordsDegMinSecAutomation,
                "COPY_GEO_URI" to CopyGeoUriAutomation,
                "COPY_GOOGLE_MAPS_NAVIGATE_TO_URI" to CopyLinkNavigationGoogleUriAutomation,
                "COPY_GOOGLE_MAPS_STREET_VIEW_URI" to CopyLinkStreetViewGoogleUriAutomation,
                "COPY_GOOGLE_MAPS_URI" to CopyLinkDisplayGoogleMapsUriAutomation,
                "COPY_MAGIC_EARTH_NAVIGATE_TO_URI" to CopyLinkNavigationMagicEarthUriAutomation,
                "COPY_MAGIC_EARTH_URI" to CopyLinkDisplayMagicEarthUriAutomation,
                "NOOP" to NoopAutomation,
                "OPEN_APP" to OpenDisplayGeoUriAutomation(PackageNames.TEST),
                "OPEN_APP_GOOGLE_MAPS_NAVIGATE_TO" to OpenNavigationGoogleUriAutomation(PackageNames.TEST),
                "OPEN_APP_GOOGLE_MAPS_STREET_VIEW" to OpenStreetViewGoogleUriAutomation(PackageNames.TEST),
                "OPEN_APP_GPX_ROUTE" to OpenRouteOnePointGpxAutomation(PackageNames.TEST),
                "OPEN_APP_MAGIC_EARTH_NAVIGATE_TO" to OpenNavigationMagicEarthUriAutomation(
                    PackageNames.TEST
                ),
                "SAVE_GPX" to SavePointsGpxAutomation,
                "SHARE" to ShareDisplayGeoUriAutomation,
                "SHARE_GPX_ROUTE" to ShareRouteGpxAutomation,
            )) {
                assertEquals(
                    expectedAutomation,
                    AutomationPreference.getValue(
                        preferencesOf(
                            stringPreferencesKey("automation") to testOldAutomationType,
                            stringPreferencesKey("automation_package_name") to PackageNames.TEST,
                        ),
                        log = FakeLog,
                    ),
                )
            }
        }
}
