package page.ooooo.geoshare.data.cache

import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.database.Cache
import page.ooooo.geoshare.data.database.CacheDao
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.preferences.CacheExpirationPreference
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock
import kotlin.time.Duration

interface ConversionCache {
    /**
     * Returns the cached result of converting [source], or null when there is no unexpired result in the cache.
     */
    suspend fun match(source: String): ParseResult.Success?

    /**
     * Caches the result of converting [source] to be read by [match] until it expires.
     */
    suspend fun store(source: String, result: ParseResult.Success)
}

@Singleton
class DefaultConversionCache @Inject constructor(
    private val cacheDao: CacheDao,
    private val clock: Clock,
    private val log: Log,
    private val userPreferenceRepository: UserPreferenceRepository,
) : ConversionCache {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun match(source: String): ParseResult.Success? {
        if (getExpiration() == Duration.ZERO) {
            return null
        }
        return try {
            cacheDao.get(NAMESPACE, source)
                ?.takeIf { it.expiresAt > clock.now().toEpochMilliseconds() }
                ?.let { json.decodeFromString<CachedResult>(it.value) }
                ?.toParseResult()
        } catch (tr: CancellationException) {
            throw tr
        } catch (tr: Exception) {
            // A failed read is treated as a cache miss, so that the cache never breaks a conversion
            log.w(TAG, "Failed to read cached result for $source", tr)
            null
        }
    }

    override suspend fun store(source: String, result: ParseResult.Success) {
        val expiration = getExpiration()
        if (expiration == Duration.ZERO) {
            return
        }
        try {
            cacheDao.set(
                Cache(
                    namespace = NAMESPACE,
                    key = source,
                    value = json.encodeToString(result.toCachedResult()),
                    expiresAt = clock.now().plus(expiration).toEpochMilliseconds(),
                ),
            )
        } catch (tr: CancellationException) {
            throw tr
        } catch (tr: Exception) {
            // A failed write is ignored, so that the cache never breaks a conversion
            log.w(TAG, "Failed to store result for $source", tr)
        }
    }

    private suspend fun getExpiration() =
        userPreferenceRepository.getValue(CacheExpirationPreference).duration

    private fun ParseResult.Success.toCachedResult() = CachedResult(points = points.toList())

    private fun CachedResult.toParseResult() = ParseResult.Success(points = points.toPersistentList())

    private companion object {
        const val TAG = "ConversionCache"
        const val NAMESPACE = "conversion"
    }
}

/**
 * [ParseResult.Success.next] is not cached, because it contains runtime objects and it's not needed after the
 * conversion succeeded.
 */
@Serializable
private data class CachedResult(val points: List<Point> = emptyList())
