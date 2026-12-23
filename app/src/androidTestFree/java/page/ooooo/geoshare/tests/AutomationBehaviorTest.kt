package page.ooooo.geoshare.tests

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiAutomatorTestScope
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.textAsString
import androidx.test.uiautomator.uiAutomator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.formatters.CoordinateFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Geometries
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.outputs.CopyGeoUriOutput
import page.ooooo.geoshare.data.preferences.Automation
import page.ooooo.geoshare.data.preferences.CopyCoordsDecAutomation
import page.ooooo.geoshare.data.preferences.OpenDisplayGeoUriAutomation
import page.ooooo.geoshare.data.preferences.OpenRouteOnePointGpxAutomation
import page.ooooo.geoshare.data.preferences.SavePointToContactAutomation
import page.ooooo.geoshare.data.preferences.SavePointsGpxAutomation
import page.ooooo.geoshare.data.preferences.SendPointAutomation
import page.ooooo.geoshare.data.uri.DefaultUriQuote
import page.ooooo.geoshare.ui.UserPreferenceGroupId
import kotlin.time.Duration.Companion.seconds

class AutomationBehaviorTest {
    @Test
    fun copiesCoordinates() = uiAutomator {
        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Configure automation
        goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
        scrollToAutomationItem(CopyCoordsDecAutomation).click()

        // Share a URI with the app
        shareUri()

        // Shows automation success message
        onElement(pollIntervalMs = 50) { viewIdResourceName == "geoShareResultMessageSuccess" }

        // Shows automation preferences button
        onElement { viewIdResourceName == "geoShareResultAutomationButton" }
    }

    @Test
    fun opensApp() = uiAutomator {
        assumeAppInstalled(PackageNames.GOOGLE_MAPS)

        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Configure automation
        goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
        scrollToAutomationItem(OpenDisplayGeoUriAutomation(PackageNames.GOOGLE_MAPS)).click()

        // Share a URI with the app
        shareUri()

        // Shows automation counter
        onElement { viewIdResourceName == "geoShareResultAutomationCounter" }

        // Google Maps doesn't open while the counter is running
        assertNull(onElementOrNull(3_000) { packageName == PackageNames.GOOGLE_MAPS })

        // Google Maps opens
        waitAndAssertGoogleMapsContainsElement { true }

        // Go back to app
        launchApplication()
        waitForAppToBeVisible()

        // Shows automation screen instead of result screen, because the app finished and the automation screen is the
        // one we had last opened when we were configuring automation
        onElement { viewIdResourceName == "geoShareUserPreferencesControlsPane" }
    }

    @Test
    fun opensMessagingApp() = uiAutomator {
        runBlocking {
            val messagingAppPackageName = PackageNames.CONVERSATIONS
            assumeAppInstalled(messagingAppPackageName)

            // Launch app
            launchApplication()
            waitForAppToBeVisible()

            // Configure automation
            goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
            scrollToAutomationItem(SendPointAutomation(messagingAppPackageName)).click()

            // Share a URI with the app
            shareUri()

            // Shows automation counter
            onElement { viewIdResourceName == "geoShareResultAutomationCounter" }

            // Opens the messaging app
            onElement { packageName == messagingAppPackageName }
        }
    }

    @Test
    fun launchesNavigationInTomTom() = uiAutomator {
        runBlocking {
            assumeAppInstalled(PackageNames.TOMTOM)
            assumeDomainResolvable("tomtom.com")
            assumeTrue(
                "This test currently fails, because the current version of the TomTom app doesn't seem to support GPX anymore",
                false,
            )

            // Launch app
            launchApplication()
            waitForAppToBeVisible()

            // Configure automation
            goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
            scrollToAutomationItem(OpenRouteOnePointGpxAutomation(PackageNames.TOMTOM)).click()

            // Share a URI with the app
            shareUri()

            // Shows automation counter
            onElement { viewIdResourceName == "geoShareResultAutomationCounter" }

            // Confirm location rationale
            onElement(20_000) { viewIdResourceName == "geoShareLocationRationaleDialog" }.confirmDialog()

            // Grant location permission
            waitForStableInActiveWindow() // Wait, otherwise tapping the location permission grant button does nothing
            grantSystemPermission()

            mockLocation {
                // Set location
                launch(Dispatchers.IO) {
                    delay(3.seconds)
                    setLocation(52.474160, 13.455457)
                }

                // TomTom starts navigation
                waitAndAssertTomTomContainsElement { textAsString() in setOf("Drive", "Aller") }
            }
        }
    }

    @Test
    fun savesGpxRoute() = uiAutomator {
        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Configure automation
        goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
        // Use a custom point of the click, instead of the default center, otherwise the click doesn't work on Redmi 8
        // for some reason
        scrollToAutomationItem(SavePointsGpxAutomation).click(android.graphics.Point(10, 10))

        // Share a URI with the app
        shareUri()

        // Shows automation counter
        onElement { viewIdResourceName == "geoShareResultAutomationCounter" }

        // Choose file
        chooseFile()

        // Shows automation success message
        onElement(pollIntervalMs = 50) {
            textAsString() in setOf(
                "Automatically saved GPX",
                @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "GPX enregistré automatiquement",
            )
        }
    }

    @Test
    fun savesPointToContact() = uiAutomator {
        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Configure automation
        goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
        scrollToAutomationItem(SavePointToContactAutomation).click()

        // Share a unique URI with the app
        val point = WGS84Point(NaivePoint.genRandomPoint())
        shareUri(point)

        // Insert or edit the test contact
        insertOrEditContact()

        // Open the test contact
        openContact()

        // The test contact contains coordinates
        assertContactContainsText(CoordinateFormatter.formatDecCoords(point))
    }

    @Test
    fun whenAutomationIsWaitingAndAnotherOutputIsStarted_automationIsCanceled() = uiAutomator {
        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Configure automation
        goToUserPreferencesDetail(UserPreferenceGroupId.AUTOMATION)
        // Use a custom point of the click, instead of the default center, otherwise the click doesn't work on Redmi 8
        // for some reason
        scrollToAutomationItem(SavePointsGpxAutomation).click(android.graphics.Point(10, 10))

        // Share a URI with the app
        val point = WGS84Point(NaivePoint.genRandomPoint().copy(source = Source.URI))
        shareUri(point)

        // Shows automation counter
        onElement { viewIdResourceName == "geoShareResultAutomationCounter" }

        // Tap the copy geo: URI chip
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val geometries = Geometries(context)
        val coordinateConverter = CoordinateConverter(geometries)
        val uriQuote = DefaultUriQuote
        val output = CopyGeoUriOutput(point, coordinateConverter, uriQuote)
        onElement { viewIdResourceName == "geoShareResultChip_${output.id}" }.click()

        // Doesn't show automation counter
        assertNull(onElementOrNull(ELEMENT_DOES_NOT_EXIST_TIMEOUT) { viewIdResourceName == "geoShareResultAutomationCounter" })

        // Shows automation success message
        onElement(pollIntervalMs = 50) { viewIdResourceName == "geoShareResultMessageSuccess" }
    }
}

fun UiAutomatorTestScope.scrollToAutomationItem(automation: Automation): UiObject2 =
    onElementOrScrollToElement(
        20_000,
        scrollableElement = { onElement { viewIdResourceName == "geoShareUserPreferencesControlsPane" } }) {
        viewIdResourceName == "geoShareUserPreferenceAutomation_${Json.encodeToString<Automation>(automation)}"
    }
