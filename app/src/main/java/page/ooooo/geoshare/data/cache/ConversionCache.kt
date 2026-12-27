package page.ooooo.geoshare.data.cache

import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.database.Cache
import page.ooooo.geoshare.data.database.CacheDao
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.inputs.InputId
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.preferences.CacheExpirationPreference
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock
import kotlin.time.Duration

/**
 * Caches the conversion result (points) for given source (map link) for limited time.
 *
 * The expiration time is configured in user preference [CacheExpirationPreference].
 */
interface ConversionCache {
    suspend fun get(source: String, inputId: InputId): ParseResult.Success?

    suspend fun set(source: String, inputId: InputId, result: ParseResult.Success)

    fun getKey(source: String, inputId: InputId) = "$inputId:$source"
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

    override suspend fun get(source: String, inputId: InputId): ParseResult.Success? {
        if (getExpiration() == Duration.ZERO) {
            return null
        }
        val key = getKey(source, inputId)
        return try {
            cacheDao.get(NAMESPACE, key)
                ?.takeIf { it.expiresAt > clock.now().toEpochMilliseconds() }
                ?.let { json.decodeFromString<CachedResult>(it.value) }
                ?.toParseResult()
        } catch (tr: CancellationException) {
            throw tr
        } catch (tr: Exception) {
            // Ignore exceptions, so that conversion doesn't stop just because cache is broken
            log.w(TAG, "Failed to get result for $key", tr)
            null
        }
    }

    override suspend fun set(source: String, inputId: InputId, result: ParseResult.Success) {
        val expiration = getExpiration()
        if (expiration == Duration.ZERO) {
            return
        }
        val key = getKey(source, inputId)
        try {
            cacheDao.set(
                Cache(
                    namespace = NAMESPACE,
                    key = key,
                    value = json.encodeToString(result.toCachedResult()),
                    expiresAt = clock.now().plus(expiration).toEpochMilliseconds(),
                ),
            )
        } catch (tr: CancellationException) {
            throw tr
        } catch (tr: Exception) {
            // Ignore exceptions, so that conversion doesn't stop just because cache is broken
            log.w(TAG, "Failed to set result for $key", tr)
        }
    }

    private suspend fun getExpiration() =
        userPreferenceRepository.getValue(CacheExpirationPreference).duration

    private fun ParseResult.Success.toCachedResult() =
        CachedResult(points = points.toList(), nextInputId = nextInputId, nextMatch = nextMatch)

    private fun CachedResult.toParseResult() =
        ParseResult.Success(points = points.toPersistentList(), nextInputId = nextInputId, nextMatch = nextMatch)

    private companion object {
        const val TAG = "ConversionCache"
        const val NAMESPACE = "conversion"
    }
}

/**
 * Serializable version of [ParseResult.Success]
 */
@Serializable
private data class CachedResult(val points: List<Point>, val nextInputId: String?, val nextMatch: String?)
