package page.ooooo.geoshare.data.state

import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.di.FakeConversionCache
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.BasicOfflineInput
import page.ooooo.geoshare.data.inputs.BasicOnlineInput
import page.ooooo.geoshare.data.inputs.DebugInputGroup
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.GoogleMapsShortLinkInput
import page.ooooo.geoshare.data.inputs.GoogleMapsUriInput
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.network.FetchTools
import page.ooooo.geoshare.data.preferences.Permission

class DataParsedTest {
    private val log = FakeLog
    private val resources: Resources = mock {
        on { getString(R.string.conversion_failed_connection_permission_denied) } doReturn "This link is not supported without connecting to the map service"
        on { getString(R.string.conversion_failed_reason_no_points) } doReturn "No points found"
    }
    private val source = "https://maps.google.com/foo"
    private val points = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
    private val matchedInput = MatchedInput(
        GoogleMapsShortLinkInput.ID, fakeInputRepository.googleMapsShortLinkInput, source
    )
    private val prevPoints = persistentListOf(WGS84Point(z = 3.14, name = "bar", source = Source.GENERATED))
    private val prevMatchedInput = MatchedInput(
        GoogleMapsUriInput.ID, fakeInputRepository.googleMapsUriInput, source
    )
    private val stateContext = ConversionStateContext(
        inputRepository = fakeInputRepository,
        log = log,
        resources = resources,
        userPreferenceRepository = FakeUserPreferenceRepository(),
    )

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
    fun transition_whenLastPointHasCoordinatesAndZoomAndNameAndThereArePrevResults_returnsConversionSucceeded() =
        runTest {
            val points = persistentListOf(WGS84Point(1.0, 2.0, z = 3.14, name = "foo", source = Source.GENERATED))
            val results: Results = mapOf(
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "1",
                ) to ParseResult.Success(persistentListOf(WGS84Point(name = "bar", source = Source.URI))),
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "2",
                ) to ParseResult.Success(persistentListOf(WGS84Point(z = 3.14, source = Source.HTML_SEMANTIC))),
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "3",
                ) to ParseResult.Success(persistentListOf(WGS84Point(5.0, 6.0, source = Source.JAVASCRIPT_STATE))),
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "4",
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
    fun transition_whenLastPointHasCoordinatesAndNoZoomAndNoNameAndThereArePrevResults_returnsConversionSucceededWithMergedResult() =
        runTest {
            val results: Results = mapOf(
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "1",
                ) to ParseResult.Success(persistentListOf(WGS84Point(name = "bar", source = Source.URI))),
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "2",
                ) to ParseResult.Success(persistentListOf(WGS84Point(z = 3.14, source = Source.HTML_SEMANTIC))),
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "3",
                ) to ParseResult.Success(persistentListOf(WGS84Point(5.0, 6.0, source = Source.JAVASCRIPT_STATE))),
                MatchedInput(
                    DebugUriInput.ID,
                    fakeInputRepository.debugUriInput,
                    "4",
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
    fun transition_whenLastPointHasNameOnlyAndNext_returnsInputMatched() = runTest {
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val nextMatchedInput = MatchedInput(GoogleMapsUriInput.ID, fakeInputRepository.googleMapsUriInput, source)
        val results: Results = mapOf(
            matchedInput to ParseResult.Success(
                points,
                nextInputId = nextMatchedInput.id,
                nextMatch = nextMatchedInput.match,
            )
        )
        val permission = Permission.ALWAYS
        val state = DataParsed(source, matchedInput, permission, results)
        assertEquals(
            InputMatched(source, nextMatchedInput, permission, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenLastPointHasNameOnlyAndNextIsUnknownId_returnsConversionFailed() = runTest {
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val nextMatchedInput = MatchedInput(GoogleMapsUriInput.ID, fakeInputRepository.googleMapsUriInput, source)
        val results: Results = mapOf(
            matchedInput to ParseResult.Success(
                points,
                nextInputId = "spam",
                nextMatch = nextMatchedInput.match,
            )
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
    fun transition_whenLastPointHasNameOnlyAndNextThatAppearsInResults_returnsConversionFailed() = runTest {
        val points = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(
                nextInputId = matchedInput.id,
                nextMatch = matchedInput.match,
            ),
            matchedInput to ParseResult.Success(
                points,
                nextInputId = prevMatchedInput.id,
                nextMatch = prevMatchedInput.match,
            ),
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
    fun transition_whenPointsAreEmptyAndPrevResultIsEmpty_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val prevPoints = persistentListOf<WGS84Point>()
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(prevPoints),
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
    fun transition_whenPointsAreEmptyAndPrevResultIsEmptyAndPermissionIsNever_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val prevPoints = persistentListOf<WGS84Point>()
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(prevPoints),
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
    fun transition_whenPointsAreEmptyAndPrevResultHasCoordinates_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val prevPoints = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(prevPoints),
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
    fun transition_whenPointsAreEmptyAndPrevResultHasNameOnly_returnsConversionSucceeded() = runTest {
        val points = persistentListOf<WGS84Point>()
        val prevPoints = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(prevPoints),
            matchedInput to ParseResult.Success(points),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, prevPoints),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPointsAreEmptyAndPrevResultHasNameOnlyAndNext_returnsConversionSucceededWithoutNext() =
        runTest {
            val points = persistentListOf<WGS84Point>()
            val prevPoints = persistentListOf(WGS84Point(name = "bar", source = Source.GENERATED))
            val results: Results = mapOf(
                prevMatchedInput to ParseResult.Success(
                    prevPoints,
                    nextInputId = matchedInput.id,
                    nextMatch = matchedInput.match,
                ),
                matchedInput to ParseResult.Success(points),
            )
            val state = DataParsed(source, matchedInput, permission = null, results)
            assertEquals(
                ConversionSucceeded(source, matchedInput, prevPoints),
                state.transition(stateContext),
            )
        }

    @Test
    fun transition_whenPointsAreEmptyAndPrevResultHasZoomOnly_returnsConversionFailed() = runTest {
        val points = persistentListOf<WGS84Point>()
        val prevPoints = persistentListOf(WGS84Point(z = 3.14, source = Source.GENERATED))
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(prevPoints),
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
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(
                prevPoints,
                nextInputId = matchedInput.id,
                nextMatch = matchedInput.match,
            ),
            matchedInput to ParseResult.Success(points)
        )
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(
                source,
                matchedInput,
                persistentListOf(WGS84Point(1.0, 2.0, z = 3.14, name = "bar", source = Source.GENERATED)),
            ),
            state.transition(stateContext),
        )
        assertEquals(ParseResult.Success(points), cache.get(source, matchedInput.id))
    }

    @Test
    fun transition_whenLastPointHasNameOnly_storesResultInCache() = runTest {
        val points = persistentListOf(WGS84Point(name = "foo", source = Source.GENERATED))
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(
                prevPoints,
                nextInputId = matchedInput.id,
                nextMatch = matchedInput.match,
            ),
            matchedInput to ParseResult.Success(points)
        )
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(
                source,
                matchedInput,
                persistentListOf(WGS84Point(z = 3.14, name = "foo", source = Source.GENERATED)),
            ),
            state.transition(stateContext),
        )
        assertEquals(ParseResult.Success(points), cache.get(source, matchedInput.id))
    }

    @Test
    fun transition_lastPointIsEmpty_doesNotStoreResultInCache() = runTest {
        val points = persistentListOf(WGS84Point(source = Source.GENERATED))
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(
                prevPoints,
                nextInputId = matchedInput.id,
                nextMatch = matchedInput.match,
            ),
            matchedInput to ParseResult.Success(points)
        )
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(source, matchedInput, prevPoints),
            state.transition(stateContext),
        )
        assertNull(cache.get(source, matchedInput.id))
    }

    @Test
    fun transition_whenResultsAreEmpty_doesNotStoreResultInCache() = runTest {
        val results: Results = mapOf()
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_reason_no_points),
            ),
            state.transition(stateContext),
        )
        assertNull(cache.get(source, matchedInput.id))
    }

    @Test
    fun transition_whenInputIsNotCacheEnabled_doesNotStoreResultInCache() = runTest {
        val input = object : BasicOnlineInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup
            override val cacheEnabled = false

            override suspend fun parse(match: String, resources: Resources, fetchTools: FetchTools): ParseResult {
                throw NotImplementedError()
            }

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(
                prevPoints,
                nextInputId = matchedInput.id,
                nextMatch = matchedInput.match,
            ),
            matchedInput to ParseResult.Success(points)
        )
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(
                source,
                matchedInput,
                persistentListOf(WGS84Point(1.0, 2.0, z = 3.14, name = "bar", source = Source.GENERATED)),
            ),
            state.transition(stateContext),
        )
        assertNull(cache.get(source, matchedInput.id))
    }

    @Test
    fun transition_whenInputDoesNotHaveCache_doesNotStoreResultInCache() = runTest {
        val input = object : BasicOfflineInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            override fun parse(match: String, resources: Resources): ParseResult {
                throw NotImplementedError()
            }

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val results: Results = mapOf(
            prevMatchedInput to ParseResult.Success(
                prevPoints,
                nextInputId = matchedInput.id,
                nextMatch = matchedInput.match,
            ),
            matchedInput to ParseResult.Success(points)
        )
        val cache = FakeConversionCache()
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(),
        )
        val state = DataParsed(source, matchedInput, permission = null, results)
        assertEquals(
            ConversionSucceeded(
                source,
                matchedInput,
                persistentListOf(WGS84Point(1.0, 2.0, z = 3.14, name = "bar", source = Source.GENERATED)),
            ),
            state.transition(stateContext),
        )
        assertNull(cache.get(source, matchedInput.id))
    }
}
