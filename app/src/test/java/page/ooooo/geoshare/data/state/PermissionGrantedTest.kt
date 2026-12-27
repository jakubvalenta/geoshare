package page.ooooo.geoshare.data.state

import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.BasicInput
import page.ooooo.geoshare.data.inputs.DebugInputGroup
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.GoogleMapsShortLinkInput
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.NoopInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.inputs.WebViewInput
import page.ooooo.geoshare.data.preferences.Permission

class PermissionGrantedTest {
    private val source = "https://maps.google.com/foo"
    private val permission = Permission.ALWAYS
    private val oldPoints = persistentListOf(WGS84Point(1.0, 2.0, source = Source.GENERATED))
    private val oldResult = ParseResult.Success(oldPoints)
    private val results: Results = mapOf(
        MatchedInput(DebugUriInput.ID, fakeInputRepository.debugUriInput, source) to oldResult,
    )
    private val stateContext = ConversionStateContext(
        inputRepository = fakeInputRepository,
        resources = mock(),
        userPreferenceRepository = FakeUserPreferenceRepository(),
    )

    @Test
    fun transition_whenInputIsBasicInput_returnsPermissionGrantedBasicInput() = runTest {
        val input = fakeInputRepository.googleMapsShortLinkInput
        val matchedInput = MatchedInput<BasicInput>(GoogleMapsShortLinkInput.ID, input, source)
        val state = PermissionGranted(source, matchedInput, permission, results)
        assertEquals(
            PermissionGrantedBasicInput(source, matchedInput, permission, results),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsWebViewInput_returnsPermissionGrantedWebViewInput() = runTest {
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
        val matchedInput = MatchedInput<WebViewInput>(input.ID, input, source)
        val state = PermissionGranted(source, matchedInput, permission, results)
        assertEquals(
            PermissionGrantedWebViewInput(
                source, matchedInput, permission, results
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenInputIsNoopInput_returnsDataParsed() = runTest {
        val input = object : NoopInput {
            override fun getName(resources: Resources) = "Test Input"
            override val group = DebugInputGroup

            val ID = "TestInput"
        }
        val matchedInput = MatchedInput<NoopInput>(input.ID, input, source)
        val state = PermissionGranted(source, matchedInput, permission, results)
        assertEquals(
            DataParsed(
                source, matchedInput, permission, results + (matchedInput to ParseResult.Success())
            ),
            state.transition(stateContext),
        )
    }
}
