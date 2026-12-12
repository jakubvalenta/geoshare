package page.ooooo.geoshare.tests

import androidx.test.uiautomator.uiAutomator
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Test
import page.ooooo.geoshare.BuildConfig
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.preferences.CacheExpiration
import page.ooooo.geoshare.data.preferences.Permission
import page.ooooo.geoshare.ui.UserPreferenceGroupId
import kotlin.time.Duration.Companion.seconds

class CacheBehaviorTest {
    private val connectionPermissionDeniedMessage = setOf(
        "This link is not supported without connecting to the map service",
        @Suppress("GrazieInspectionRunner", "SpellCheckingInspection")
        "Ce lien n’est pas pris en charge sans connexion au service de cartographie",
    )

    @Test
    fun whenCacheIsEnabled_conversionOfSharedUriAgainSucceedsWithoutConnectingToMapService() = uiAutomator {
        runBlocking {
            assumeDomainResolvable("maps.google.com")
        }

        // Share a Google Maps short link with the app and allow connecting to the map service
        val point = WGS84Point(34.5945482, 133.7583428, z = 17.0, name = "Steak no Don", source = Source.URI)
        val unsafeUriString = "https://maps.app.goo.gl/mBtbC6qXLK2baGTV9"
        testUri(point, unsafeUriString, grantConnectionPermission = true)

        // Never allow connecting to the map service
        goToUserPreferencesDetail(UserPreferenceGroupId.CONNECTION_PERMISSION)
        onElement { viewIdResourceName == "geoShareUserPreferenceConnectionPermission_${Permission.NEVER}" }.click()

        // Kill the app process to verify that the cache survives it
        device.pressHome()
        runBlocking {
            delay(1.seconds)
        }
        device.executeShellCommand("am kill ${BuildConfig.APPLICATION_ID}")

        // Share the same URI again: the cached result is used, so connecting to the map service is not needed
        testUri(point, unsafeUriString)

        // Share a different URI: there is no cached result, so the conversion fails
        testUriFails(
            expectedMessage = connectionPermissionDeniedMessage,
            unsafeUriString = "https://maps.app.goo.gl/FP3EV7tTUKYbmcVp7",
        )
    }

    @Test
    fun whenCacheIsOff_conversionOfSharedUriAgainRequiresConnectingToMapService() = uiAutomator {
        runBlocking {
            assumeDomainResolvable("maps.google.com")
        }

        // Launch app
        launchApplication()
        waitForAppToBeVisible()

        // Store conversion results in the cache for 24 hours
        goToUserPreferencesDetail(UserPreferenceGroupId.CACHE)
        onElement { viewIdResourceName == "geoShareUserPreferenceCache_${CacheExpiration.TWENTY_FOUR_HOURS}" }.click()

        // Share a Google Maps short link with the app and allow connecting to the map service
        val point = WGS84Point(34.5945482, 133.7583428, z = 17.0, name = "Steak no Don", source = Source.URI)
        val unsafeUriString = "https://maps.app.goo.gl/mBtbC6qXLK2baGTV9"
        testUri(point, unsafeUriString, grantConnectionPermission = true)

        // Turn the cache off
        goToUserPreferencesDetail(UserPreferenceGroupId.CACHE)
        onElement { viewIdResourceName == "geoShareUserPreferenceCache_${CacheExpiration.OFF}" }.click()

        // Never allow connecting to the map service
        goToUserPreferencesDetail(UserPreferenceGroupId.CONNECTION_PERMISSION)
        onElement { viewIdResourceName == "geoShareUserPreferenceConnectionPermission_${Permission.NEVER}" }.click()

        // Share the same URI again: the cache is off, so the conversion fails
        testUriFails(
            expectedMessage = connectionPermissionDeniedMessage,
            unsafeUriString = unsafeUriString,
        )
    }
}
