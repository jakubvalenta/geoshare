package page.ooooo.geoshare.data.state

import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.di.FakeConversionCache
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.BasicOfflineInput
import page.ooooo.geoshare.data.inputs.BasicOnlineInput
import page.ooooo.geoshare.data.inputs.DebugInputGroup
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.NoopInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.inputs.WebViewInput
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.network.FetchTools
import page.ooooo.geoshare.data.preferences.Permission
import page.ooooo.geoshare.data.preferences.UserPreferenceValues

class InputMatchedTest {
    private val log = FakeLog
    private val source = "https://maps.app.goo.gl/foo"
    private val input = object : BasicOnlineInput {
        override fun getName(resources: Resources) = "Test Input"
        override val group = DebugInputGroup

        override suspend fun parse(match: String, resources: Resources, fetchTools: FetchTools): ParseResult {
            throw NotImplementedError()
        }

        val ID = "TestInput"
    }
    private val matchedInput = MatchedInput(input.ID, input, source)
    private val oldPoints = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
    private val oldResult = ParseResult.Success(oldPoints)
    private val resources: Resources = mock()
    private val results: Results = mapOf(
        MatchedInput(DebugUriInput.ID, fakeInputRepository.debugUriInput, source) to oldResult,
    )

    @Test
    fun transition_whenPermissionIsAlways_returnsPermissionGrantedAndPassesPermissionParam() = runTest {
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.ALWAYS, results)
        assertEquals(
            PermissionGranted(source, matchedInput, Permission.ALWAYS, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPermissionIsAsk_returnsPermissionRequested() = runTest {
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.ASK, results)
        assertEquals(
            PermissionRequested(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPermissionIsNever_returnsPermissionDenied() = runTest {
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.NEVER, results)
        assertEquals(
            PermissionDenied(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPermissionIsNullAndPreferencePermissionIsAlways_returnsPermissionGrantedAndSetsPermissionParam() =
        runTest {
            val userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(connectionPermission = Permission.ALWAYS)
            )
            val stateContext = ConversionStateContext(
                inputRepository = fakeInputRepository,
                log = log,
                resources = resources,
                userPreferenceRepository = userPreferenceRepository,
            )
            val state = InputMatched(source, matchedInput, permission = null, results)
            assertEquals(
                PermissionGranted(source, matchedInput, Permission.ALWAYS, results),
                state.transition(stateContext),
            )
        }

    @Test
    fun transition_whenPermissionIsNullAndPreferencePermissionIsAsk_returnsPermissionRequested() = runTest {
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, permission = null, results)
        assertEquals(
            PermissionRequested(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenPermissionIsNullAndPreferencePermissionIsNever_returnsPermissionDenied() = runTest {
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.NEVER)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, permission = null, results)
        assertEquals(
            PermissionDenied(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsNoopInput_returnsPermissionGrantedAndPassesPermissionParam() = runTest {
        val input = object : NoopInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.NEVER, results)
        assertEquals(
            PermissionGranted(source, matchedInput, Permission.NEVER, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsBasicOfflineInput_returnsPermissionGrantedAndPassesPermissionParam() = runTest {
        val input = object : BasicOfflineInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            override fun parse(match: String, resources: Resources): ParseResult {
                throw NotImplementedError()
            }

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.NEVER, results)
        assertEquals(
            PermissionGranted(source, matchedInput, Permission.NEVER, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsWebViewInputAndPermissionIsNever_returnsPermissionDenied() = runTest {
        val input = object : WebViewInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            override val allowedUrlPattern = Regex("")

            @Suppress("SameReturnValue")
            override val unsafeClientJavaScript = "undefined"

            override fun parse(data: String, match: String, resources: Resources): ParseResult {
                throw NotImplementedError()
            }

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.NEVER, results)
        assertEquals(
            PermissionDenied(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsNoopInputAndWebViewInputAndPermissionIsNever_returnsPermissionDenied() = runTest {
        val input = object : NoopInput, WebViewInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            override val allowedUrlPattern = Regex("")

            @Suppress("SameReturnValue")
            override val unsafeClientJavaScript = "undefined"

            override fun parse(data: String, match: String, resources: Resources): ParseResult {
                throw NotImplementedError()
            }

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val userPreferenceRepository = FakeUserPreferenceRepository(
            UserPreferenceValues(connectionPermission = Permission.ASK)
        )
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = userPreferenceRepository,
        )
        val state = InputMatched(source, matchedInput, Permission.NEVER, results)
        assertEquals(
            PermissionDenied(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenCacheHasResult_returnsConversionSucceeded() = runTest {
        val cachedPoints = persistentListOf(WGS84Point(3.0, 4.0, source = Source.GENERATED))
        val cachedResult = ParseResult.Success(cachedPoints)
        val cache = FakeConversionCache().apply {
            set(source, input.ID, cachedResult)
        }
        val stateContext = ConversionStateContext(
            inputRepository = fakeInputRepository,
            cache = cache,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(connectionPermission = Permission.ASK)
            ),
        )
        val state = InputMatched(source, matchedInput, permission = null, results)
        assertEquals(
            DataParsed(source, matchedInput, permission = null, results + mapOf(matchedInput to cachedResult)),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenCacheHasNoResult_returnsPermissionRequested() = runTest {
        val stateContext = ConversionStateContext(
            cache = FakeConversionCache(),
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(connectionPermission = Permission.ASK)
            ),
        )
        val state = InputMatched(source, matchedInput, permission = null, results)
        assertEquals(
            PermissionRequested(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsNotCacheEnabled_returnsPermissionRequested() = runTest {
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
        val cachedPoints = persistentListOf(WGS84Point(3.0, 4.0, source = Source.GENERATED))
        val cachedResult = ParseResult.Success(cachedPoints)
        val cache = FakeConversionCache().apply {
            set(source, input.ID, cachedResult)
        }
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(connectionPermission = Permission.ASK)
            ),
        )
        val state = InputMatched(source, matchedInput, permission = null, results)
        assertEquals(
            PermissionRequested(source, matchedInput, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputDoesNotHaveCache_returnsPermissionGranted() = runTest {
        val input = object : BasicOfflineInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            override fun parse(match: String, resources: Resources): ParseResult {
                throw NotImplementedError()
            }

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput(input.ID, input, source)
        val cachedPoints = persistentListOf(WGS84Point(3.0, 4.0, source = Source.GENERATED))
        val cachedResult = ParseResult.Success(cachedPoints)
        val cache = FakeConversionCache().apply {
            set(source, input.ID, cachedResult)
        }
        val stateContext = ConversionStateContext(
            cache = cache,
            inputRepository = fakeInputRepository,
            log = log,
            resources = resources,
            userPreferenceRepository = FakeUserPreferenceRepository(
                UserPreferenceValues(connectionPermission = Permission.ASK)
            ),
        )
        val state = InputMatched(source, matchedInput, permission = null, results)
        assertEquals(
            PermissionGranted(source, matchedInput, permission = null, results),
            state.transition(stateContext),
        )
    }
}
