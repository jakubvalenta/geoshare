package page.ooooo.geoshare.data.preferences

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.assertEquals
import org.junit.Test
import page.ooooo.geoshare.data.log.FakeLog

class CacheExpirationPreferenceTest {
    @Test
    fun getOptionGroups_returnsAllOptions() {
        assertEquals(
            listOf(
                listOf(
                    CacheExpiration.ONE_HOUR,
                    CacheExpiration.TWENTY_FOUR_HOURS,
                    CacheExpiration.OFF,
                ),
            ),
            CacheExpirationPreference.getOptionGroups(),
        )
    }

    @Test
    fun getValue_whenPreferencesAreEmpty_returnsDefault() {
        assertEquals(
            CacheExpirationPreference.default,
            CacheExpirationPreference.getValue(mutablePreferencesOf(), log = FakeLog),
        )
    }

    @Test
    fun getValue_forEachOption_returnsOption() {
        CacheExpirationPreference.getOptionGroups().flatten().forEach { expectedOption ->
            val preferences = mutablePreferencesOf()
            CacheExpirationPreference.setValue(preferences, expectedOption, log = FakeLog)
            assertEquals(
                expectedOption,
                CacheExpirationPreference.getValue(preferences, log = FakeLog),
            )
        }
    }

    @Test
    fun getValue_storesExpirationTimeInSeconds() {
        val preferences = mutablePreferencesOf()
        CacheExpirationPreference.setValue(preferences, CacheExpiration.TWENTY_FOUR_HOURS, log = FakeLog)
        assertEquals(
            "86400",
            preferences[CacheExpirationPreference.key],
        )
    }

    @Test
    fun getValue_storedValueIsInvalid_returnsDefault() {
        assertEquals(
            CacheExpirationPreference.default,
            CacheExpirationPreference.getValue(
                preferencesOf(stringPreferencesKey("cache_expiration") to "spam"),
                log = FakeLog,
            ),
        )
    }

    @Test
    fun getValue_storedValueIsNotAnOption_returnsDefault() {
        assertEquals(
            CacheExpirationPreference.default,
            CacheExpirationPreference.getValue(
                preferencesOf(stringPreferencesKey("cache_expiration") to "60"),
                log = FakeLog,
            ),
        )
    }
}
