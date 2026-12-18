package page.ooooo.geoshare.data.state

import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.di.FakeConversionCache
import page.ooooo.geoshare.data.di.FakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.BasicOfflineInput
import page.ooooo.geoshare.data.inputs.DebugInputGroup
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.preferences.Permission

class DataParsedTest {
    private val log = FakeLog
    private val resources: Resources = mock {
        on { getString(R.string.conversion_failed_connection_permission_denied) } doReturn "This link is not supported without connecting to the map service"
        on { getString(R.string.conversion_failed_reason_no_points) } doReturn "no points found"
    }
    private val source = "https://maps.google.com/foo"
    private val points = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
    private val input = FakeInputRepository.googleMapsShortLinkInput
    private val matchedInput = MatchedInput(input, source)
    private val stateContext: ConversionStateContext = mock {
        on { this@on.log } doReturn log
        on { this@on.resources } doReturn resources
    }

    @Test
    fun transition_whenLastPointHasCoordinates_returnsConversionSucceeded() = runTest {
        val results: Results = mapOf(
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, points),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenLastPointHasCoordinatesAndZoomAndNameAndThereAreOldResults_returnsConversionSucceeded() =
        runTest {
            val points = persistentListOf(WGS84Point(1.0, 2.0, z = 3.14, name = "foo", source = Source.GENERATED))
            val results: Results = mapOf(
                MatchedInput(
                    FakeInputRepository.debugUriInput,
                    "1"
                ) to ParseResult.Success(persistentListOf(WGS84Point(name = "bar", source = Source.URI))),
                MatchedInput(
                    FakeInputRepository.debugUriInput,
                    "2"
                ) to ParseResult.Success(persistentListOf(WGS84Point(z = 3.14, source = Source.HTML_SEMANTIC))),
                MatchedInput(
                    FakeInputRepository.debugUriInput, "3"
                ) to ParseResult.Success(persistentListOf(WGS84Point(5.0, 6.0, source = Source.JAVASCRIPT_STATE))),
                MatchedInput(
                    FakeInputRepository.debugUriInput, "4"
                ) to ParseResult.Success(),
                matchedInput to ParseResult.Success(points),
            )
            val state = DataParsed(source, matchedInput, permission = null, results)
            assertEquals(
                ConversionSucceeded(source, matchedInput, points),
                state.transition(stateContext),
            )
        }

    @Test
    fun transition_whenLastPointHasCoordinatesAndNoZoomAndNoNameAndThereAreOldResults_returnsConversionSucceededWithMergedResult() =
        runTest {
            val results: Results = mapOf(
                MatchedInput(
                    FakeInputRepository.debugUriInput,
                    "1"
                ) to ParseResult.Success(persistentListOf(WGS84Point(name = "bar", source = Source.URI))),
                MatchedInput(
                    FakeInputRepository.debugUriInput,
                    "2"
                ) to ParseResult.Success(persistentListOf(WGS84Point(z = 3.14, source = Source.HTML_SEMANTIC))),
                MatchedInput(
                    FakeInputRepository.debugUriInput, "3"
                ) to ParseResult.Success(persistentListOf(WGS84Point(5.0, 6.0, source = Source.JAVASCRIPT_STATE))),
                MatchedInput(
                    FakeInputRepository.debugUriInput, "4"
                ) to ParseResult.Success(),
                matchedInput to ParseResult.Success(points),
            )
            val state = DataParsed(source, matchedInput, permission = null, results)
            assertEquals(
                ConversionSucceeded(
                    source,
                    matchedInput,
                    persistentListOf(
                        WGS84Point(1.0, 2.0, z = 3.14, name = "bar", source = Source.GENERATED)
                    ),
                ),
                state.transition(stateContext),
            )
        }

    @Test
    fun transition_whenLastPointHasNameOnlyAndNext_returnsInputFound() = runTest {
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val next = MatchedInput(FakeInputRepository.googleMapsUriInput, source)
        val results: Results = mapOf(matchedInput to ParseResult.Success(points, next))
        val permission = Permission.ALWAYS
        val state = DataParsed(source, matchedInput, permission, results)
        assertEquals(
            InputMatched(source, next, permission, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenLastPointHasNameOnlyAndNextThatAppearsInResults_returnsConversionFailed() = runTest {
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val oldMatchedInput = MatchedInput(FakeInputRepository.googleMapsUriInput, source)
        val results: Results = mapOf(
            oldMatchedInput to ParseResult.Success(next = matchedInput),
            matchedInput to ParseResult.Success(points, oldMatchedInput),
        )
        val permission = Permission.ALWAYS
        val state = DataParsed(source, matchedInput, permission, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenLastPointHasNameOnly_returnsConversionSucceeded() = runTest {
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val results: Results = mapOf(matchedInput to ParseResult.Success(points))
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, points),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenLastPointIsEmpty_returnsConversionFailed() = runTest {
        val points = persistentListOf(WGS84Point(source = Source.GENERATED))
        val results: Results = mapOf(matchedInput to ParseResult.Success(points))
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmpty_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val results: Results = mapOf(matchedInput to ParseResult.Success(points))
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmptyAndOldResultIsEmpty_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val oldPoints = persistentListOf<WGS84Point>()
        val results: Results = mapOf(
            MatchedInput(FakeInputRepository.debugUriInput, "1") to ParseResult.Success(oldPoints),
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmptyAndOldResultIsEmptyAndPermissionIsNever_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val oldPoints = persistentListOf<WGS84Point>()
        val results: Results = mapOf(
            MatchedInput(FakeInputRepository.debugUriInput, "1") to ParseResult.Success(oldPoints),
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = Permission.NEVER, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_connection_permission_denied),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmptyAndOldResultHasCoordinates_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val oldPoints = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
        val results: Results = mapOf(
            MatchedInput(FakeInputRepository.debugUriInput, "1") to ParseResult.Success(oldPoints),
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmptyAndOldResultHasNameOnly_returnsConversionSucceeded() = runTest {
        val points = persistentListOf<WGS84Point>()
        val oldPoints = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val results: Results = mapOf(
            MatchedInput(FakeInputRepository.debugUriInput, "1") to ParseResult.Success(oldPoints),
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, oldPoints),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmptyAndOldResultHasNameOnlyAndNext_returnsConversionSucceededWithoutNext() =
        runTest {
            val points = persistentListOf<WGS84Point>()
            val oldPoints = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
            val oldNext = matchedInput
            val results: Results = mapOf(
                MatchedInput(FakeInputRepository.debugUriInput, "1") to ParseResult.Success(oldPoints, oldNext),
                matchedInput to ParseResult.Success(points),
            )
            val state = DataParsed(source, matchedInput, permission = null, results)
            assertEquals(
                ConversionSucceeded(source, matchedInput, oldPoints),
                state.transition(stateContext),
            )
        }

    @Test
    fun transition_whenPointsAreEmptyAndOldResultHasZoomOnly_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val oldPoints = persistentListOf(WGS84Point(z = 3.14, source = Source.GENERATED))
        val results: Results = mapOf(
            MatchedInput(FakeInputRepository.debugUriInput, "1") to ParseResult.Success(oldPoints),
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenLastPointHasCoordinates_storesResultInCache() = runTest {
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val results: Results = mapOf(matchedInput to ParseResult.Success(points))
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, points),
            state.transition(stateContext),
        )
        assertEquals(mapOf(source to ParseResult.Success(points)), cache.results)
    }

    @Test
    fun transition_whenLastPointHasNameOnly_storesResultInCache() = runTest {
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val results: Results = mapOf(matchedInput to ParseResult.Success(points))
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, points),
            state.transition(stateContext),
        )
        assertEquals(mapOf(source to ParseResult.Success(points)), cache.results)
    }

    @Test
    fun transition_whenInputIsNotCacheEnabled_doesNotStoreResultInCache() = runTest {
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val input = object : BasicOfflineInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup
            override val cacheEnabled = false

            override fun parse(match: String, resources: Resources): ParseResult {
                throw NotImplementedError()
            }
        }
        val matchedInput = MatchedInput(input, source)
        val results: Results = mapOf(matchedInput to ParseResult.Success(points))
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, points),
            state.transition(stateContext),
        )
        assertEquals(emptyMap<String, ParseResult.Success>(), cache.results)
    }
}
