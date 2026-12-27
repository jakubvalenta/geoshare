package page.ooooo.geoshare.data.state

import android.content.res.Resources
import io.ktor.client.call.HttpClientCall
import io.ktor.client.request.HttpRequest
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.Url
import io.ktor.utils.io.CancellationException
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.DebugInputGroup
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.inputs.WebViewInput
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.network.ConnectionClosedNetworkException
import page.ooooo.geoshare.data.network.RecoverableNetworkException
import page.ooooo.geoshare.data.network.ResponseNetworkException
import page.ooooo.geoshare.data.network.WebViewNetworkException
import page.ooooo.geoshare.data.preferences.Permission
import page.ooooo.geoshare.data.uri.FakeUriQuote
import java.io.EOFException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

@OptIn(ExperimentalCoroutinesApi::class)
class PermissionGrantedWebViewInputTest {
    private val log = FakeLog
    private val source = "https://maps.google.com/foo"
    private val input = object : WebViewInput {
        override fun getName(resources: Resources) = "Test Input"
        override val group = DebugInputGroup

        override val allowedUrlPattern = Regex("")

        override val timeout = 7.seconds

        @Suppress("SameReturnValue")
        override val unsafeClientJavaScript = "undefined"

        override fun parse(data: String, match: String, resources: Resources) =
            result.copy(nextMatch = data) // Store data in result, so we can test it

        val ID = "TestInput"
    }
    private val matchedInput = MatchedInput<WebViewInput>(input.ID, input, source)
    private val points = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
    private val result = ParseResult.Success(points, nextInputId = DebugUriInput.ID, nextMatch = source)
    private val oldPoints = persistentListOf(WGS84Point(3.0, 4.0, source = Source.GENERATED))
    private val oldResult = ParseResult.Success(oldPoints)
    private val results: Results = mapOf(
        MatchedInput(DebugUriInput.ID, fakeInputRepository.debugUriInput, source) to oldResult,
    )
    private val permission = Permission.ALWAYS
    private val lastCause = ConnectionClosedNetworkException(EOFException())
    private val maxAttempts = 3
    private val resources: Resources = mock {
        on { getString(R.string.conversion_failed_unsupported_source_place_list) } doReturn "Place lists are not supported"
        on { getString(R.string.conversion_failed_cancelled) } doReturn "Cancelled"
        on { getString(R.string.conversion_failed_reason_timeout) } doReturn "Timeout"
        on {
            getString(R.string.conversion_loading_indicator_description, 2, 10, "connection closed")
        } doReturn "Attempt 2 out of 10 due to: Connection closed"
        on { getString(R.string.network_exception_eof) } doReturn "Connection closed"
        on {
            getString(R.string.network_exception_response_error, HttpStatusCode.NotFound.value)
        } doReturn "Response error 404"
    }
    private val uriQuote = FakeUriQuote
    private val stateContext = ConversionStateContext(
        inputRepository = fakeInputRepository,
        log = log,
        resources = resources,
        uriQuote = uriQuote,
        userPreferenceRepository = FakeUserPreferenceRepository(),
    )

    @Test
    fun transition_whenPendingDataIsCompletedAndParseReturnsSuccess_returnsDataParsed() = runTest {
        val state = PermissionGrantedWebViewInput(
            source, matchedInput, permission, results, dispatcher = testScheduler
        )
        val res = async {
            state.transition(stateContext)
        }
        state.pendingData.complete("$source-data")
        advanceUntilIdle()
        assertEquals(
            DataParsed(
                source,
                matchedInput,
                permission,
                results + (matchedInput to result.copy(nextMatch = "$source-data")),
            ),
            res.await(),
        )
    }

    @Test
    fun transition_whenPendingDataIsCompletedAndParseReturnsFailure_returnsDataParsed() =
        runTest {
            val input = object : WebViewInput {
                override fun getName(resources: Resources) = "Test Input"
                override val group = DebugInputGroup

                override val allowedUrlPattern = Regex("")

                @Suppress("SameReturnValue")
                override val unsafeClientJavaScript = "undefined"

                override fun parse(data: String, match: String, resources: Resources) =
                    ParseResult.Warning(
                        resources.getString(R.string.conversion_failed_unsupported_source_place_list)
                    )

                val ID = "TestInput"
            }
            val matchedInput = MatchedInput<WebViewInput>(input.ID, input, source)
            val state = PermissionGrantedWebViewInput(
                source, matchedInput, permission, results, dispatcher = testScheduler
            )
            val res = async {
                state.transition(stateContext)
            }
            state.pendingData.complete("$source-data")
            advanceUntilIdle()
            assertEquals(
                ConversionFailed(
                    source,
                    resources.getString(R.string.conversion_failed_unsupported_source_place_list),
                    warning = true,
                ),
                res.await(),
            )
        }

    @Test
    fun transition_whenPendingDataIsCompletedWithRecoverableNetworkExceptionAndLastAttemptIsNull_retries() = runTest {
        val cause = WebViewNetworkException()
        val state = PermissionGrantedWebViewInput(
            source,
            matchedInput,
            permission,
            results,
            lastAttempt = null,
            maxAttempts,
            dispatcher = testScheduler,
        )
        val res = async {
            state.transition(stateContext)
        }
        state.pendingData.completeExceptionally(cause)
        advanceUntilIdle()
        assertEquals(
            PermissionGrantedWebViewInput(
                source,
                matchedInput,
                permission,
                results,
                lastAttempt = Attempt(1, cause),
                maxAttempts,
            ),
            res.await(),
        )
    }

    @Test
    fun transition_whenPendingDataIsCompletedWithRecoverableNetworkExceptionAndLastAttemptIsOne_retries() = runTest {
        val cause = WebViewNetworkException()
        val lastAttempt = Attempt<RecoverableNetworkException>(1, lastCause)
        val state = PermissionGrantedWebViewInput(
            source,
            matchedInput,
            permission,
            results,
            lastAttempt,
            maxAttempts,
            dispatcher = testScheduler,
        )
        val res = async {
            state.transition(stateContext)
        }
        state.pendingData.completeExceptionally(cause)
        advanceUntilIdle()
        assertEquals(
            PermissionGrantedWebViewInput(
                source,
                matchedInput,
                permission,
                results,
                lastAttempt = Attempt(2, cause),
                maxAttempts,
            ),
            res.await(),
        )
    }

    @Test
    fun transition_whenPendingDataIsCompletedWithRecoverableNetworkExceptionAndLastAttemptIsMaxAttempts_returnsConversionFailed() =
        runTest {
            val lastAttempt = Attempt<RecoverableNetworkException>(3, lastCause)
            val state = PermissionGrantedWebViewInput(
                source,
                matchedInput,
                permission,
                results,
                lastAttempt,
                maxAttempts,
                dispatcher = testScheduler,
            )
            assertEquals(
                ConversionFailed(
                    source,
                    resources.getString(R.string.network_exception_eof),
                ),
                state.transition(stateContext),
            )
        }

    @Test
    fun transition_whenPendingDataIsCompletedWithUnrecoverableNetworkException_returnsConversionFailed() = runTest {
        val requestUrl = "https://www.example.com/request"
        val request: HttpRequest = mock {
            on { url } doReturn Url(requestUrl)
        }
        val call: HttpClientCall = mock {
            on { this.request } doReturn request
        }
        val response: HttpResponse = mock {
            on { status } doReturn HttpStatusCode.NotFound
            on { this.call } doReturn call
        }
        val cause = ResponseNetworkException(response, Exception())
        val state = PermissionGrantedWebViewInput(
            source,
            matchedInput,
            permission,
            results,
            lastAttempt = null,
            maxAttempts,
            dispatcher = testScheduler,
        )
        val res = async {
            state.transition(stateContext)
        }
        state.pendingData.completeExceptionally(cause)
        advanceUntilIdle()
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.network_exception_response_error, HttpStatusCode.NotFound.value),
                stackTrace = "Request URL: $requestUrl",
            ),
            res.await(),
        )
    }

    @Test
    fun transition_whenPendingDataIsNotCompletedWithinTimeout_returnsConversionFailed() = runTest {
        val state = PermissionGrantedWebViewInput(
            source, matchedInput, permission, results, dispatcher = testScheduler
        )
        val workDuration = testScheduler.timeSource.measureTime {
            assertEquals(
                ConversionFailed(
                    source,
                    resources.getString(R.string.conversion_failed_reason_timeout),
                ),
                state.transition(stateContext),
            )
        }
        assertEquals(input.timeout, workDuration)
    }

    @Test
    fun transition_whenInputParseThrowsCancellationException_returnsConversionFailed() = runTest {
        val input = object : WebViewInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            override val allowedUrlPattern = Regex("")

            override val timeout = 7.seconds

            @Suppress("SameReturnValue")
            override val unsafeClientJavaScript = "undefined"

            override fun parse(data: String, match: String, resources: Resources) =
                throw CancellationException()

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput<WebViewInput>(input.ID, input, source)
        val state = PermissionGrantedWebViewInput(
            source, matchedInput, permission, results, dispatcher = testScheduler
        )
        val res = async {
            state.transition(stateContext)
        }
        state.pendingData.complete("$source-data")
        advanceUntilIdle()
        assertEquals(
            ConversionFailed(source, resources.getString(R.string.conversion_failed_cancelled)),
            res.await(),
        )
    }

    @Test
    fun transition_whenItIsCancelled_returnsConversionFailed() = runTest {
        val state = PermissionGrantedWebViewInput(
            source, matchedInput, permission, results, dispatcher = testScheduler
        )
        var res: ConversionState? = null
        val job = launch {
            res = state.transition(stateContext)
        }
        testScheduler.runCurrent()
        testScheduler.advanceTimeBy(1.seconds)
        try {
            job.cancelAndJoin()
        } catch (_: CancellationException) {
            // Do nothing
        }
        assertEquals(
            ConversionFailed(source, resources.getString(R.string.conversion_failed_cancelled)),
            res,
        )
    }

    @Test
    fun getDetails_whenLastAttemptIsNull_returnsNull() = runTest {
        val state = PermissionGrantedWebViewInput(
            source,
            matchedInput,
            permission,
            results,
            lastAttempt = null,
            dispatcher = testScheduler,
        )
        assertNull(state.getDetails(resources))
    }

    @Test
    fun getDetails_whenLastAttemptNumberIsOne_returnsDetails() = runTest {
        val lastAttempt = Attempt<RecoverableNetworkException>(1, lastCause)
        val state = PermissionGrantedWebViewInput(
            source,
            matchedInput,
            permission,
            results,
            lastAttempt = lastAttempt,
            dispatcher = testScheduler,
        )
        assertEquals(
            resources.getString(
                R.string.conversion_loading_indicator_description,
                2,
                10,
                resources.getString(R.string.network_exception_eof),
            ),
            state.getDetails(resources),
        )
    }
}
