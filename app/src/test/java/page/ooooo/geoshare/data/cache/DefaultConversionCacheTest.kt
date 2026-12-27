package page.ooooo.geoshare.data.cache

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import page.ooooo.geoshare.data.database.Cache
import page.ooooo.geoshare.data.database.CacheDao
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.geo.GCJ02MainlandChinaPoint
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.preferences.CacheExpiration
import page.ooooo.geoshare.data.preferences.CacheExpirationPreference
import page.ooooo.geoshare.data.preferences.UserPreferenceValues
import kotlin.time.Clock
import kotlin.time.Instant

class DefaultConversionCacheTest {
    private val source = "https://maps.app.goo.gl/foo"
    private val points = persistentListOf(
        WGS84Point(1.0, 2.0, z = 16.0, name = "foo", source = Source.MAP_CENTER),
        GCJ02MainlandChinaPoint(39.9, 116.3, name = "bar", placeId = "baz", source = Source.API),
    )
    private val result = ParseResult.Success(points)

    private class FakeCacheDao : CacheDao {
        val caches = mutableListOf<Cache>()

        override suspend fun get(namespace: String, key: String) =
            caches.find { it.namespace == namespace && it.key == key }

        override suspend fun set(cache: Cache) {
            caches.removeAll { it.namespace == cache.namespace && it.key == cache.key }
            caches.add(cache)
        }

        override suspend fun deleteExpired(now: Long) {
            caches.removeAll { it.expiresAt <= now }
        }
    }

    private class FakeClock(var now: Instant = Instant.fromEpochMilliseconds(0)) : Clock {
        override fun now() = now
    }

    @Test
    fun get_returnsStoredResult() = runTest {
        val cacheDao = FakeCacheDao()
        val cache = DefaultConversionCache(
            cacheDao = cacheDao,
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        cache.set(source, DebugUriInput.ID, result)
        assertEquals(result, cache.get(source, DebugUriInput.ID))
    }

    @Test
    fun get_whenResultIsMissing_returnsNull() = runTest {
        val cache = DefaultConversionCache(
            cacheDao = FakeCacheDao(),
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        assertNull(cache.get(source, DebugUriInput.ID))
    }

    @Test
    fun get_whenResultIsExpired_returnsNull() = runTest {
        val clock = FakeClock()
        val cache = DefaultConversionCache(
            cacheDao = FakeCacheDao(),
            clock = clock,
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        cache.set(source, DebugUriInput.ID, result)
        clock.now = clock.now.plus(userPreferenceRepositoryExpiration())
        assertNull(cache.get(source, DebugUriInput.ID))
    }

    @Test
    fun get_whenValueIsCorrupt_returnsNull() = runTest {
        val cacheDao = FakeCacheDao()
        val cache = DefaultConversionCache(
            cacheDao = cacheDao,
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        cache.set(source, DebugUriInput.ID, result)
        cacheDao.caches[0] = cacheDao.caches[0].copy(value = "spam")
        assertNull(cache.get(source, DebugUriInput.ID))
    }

    @Test
    fun get_whenValueHasUnknownProperties_returnsStoredResult() = runTest {
        val cacheDao = FakeCacheDao()
        val cache = DefaultConversionCache(
            cacheDao = cacheDao,
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        cache.set(source, DebugUriInput.ID, result)
        cacheDao.caches[0] = cacheDao.caches[0].copy(
            value = cacheDao.caches[0].value.removeSuffix("}") + ""","spam":"spam"}""",
        )
        assertEquals(result, cache.get(source, DebugUriInput.ID))
    }

    @Test
    fun get_whenPreferenceIsOff_returnsNull() = runTest {
        val cacheDao = FakeCacheDao()
        val cache = DefaultConversionCache(
            cacheDao = cacheDao,
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(cacheExpiration = CacheExpiration.OFF)
            ),
        )
        cache.set(source, DebugUriInput.ID, result)
        assertNull(cache.get(source, DebugUriInput.ID))
    }

    @Test
    fun set_whenPreferenceIsOff_doesNotStoreResult() = runTest {
        val cacheDao = FakeCacheDao()
        val cache = DefaultConversionCache(
            cacheDao = cacheDao,
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(cacheExpiration = CacheExpiration.OFF)
            ),
        )
        cache.set(source, DebugUriInput.ID, result)
        assertEquals(emptyList<Cache>(), cacheDao.caches)
    }

    @Test
    fun set_setsExpirationFromPreference() = runTest {
        val cacheDao = FakeCacheDao()
        val cache = DefaultConversionCache(
            cacheDao = cacheDao,
            clock = FakeClock(),
            log = FakeLog,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(cacheExpiration = CacheExpiration.TWENTY_FOUR_HOURS)
            ),
        )
        cache.set(source, DebugUriInput.ID, result)
        assertEquals(listOf("DebugUriInput:$source"), cacheDao.caches.map { it.key })
        assertEquals(86_400_000, cacheDao.caches[0].expiresAt)
    }

    private suspend fun userPreferenceRepositoryExpiration() =
        FakeUserPreferenceRepository().getValue(CacheExpirationPreference).duration
}
