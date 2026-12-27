package page.ooooo.geoshare.data.state

import android.content.res.Resources
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.inputs.GeoUriInput
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.OsmAndUriInput

class SourceReceivedTest {
    private val resources: Resources = mock {
        on { getString(R.string.conversion_failed_missing_url) } doReturn "Missing URL"
        on { getString(R.string.conversion_failed_unsupported_service) } doReturn "Unsupported map service"
    }
    private val stateContext = ConversionStateContext(
        inputRepository = fakeInputRepository,
        resources = resources,
        userPreferenceRepository = FakeUserPreferenceRepository(),
    )

    @Test
    fun transition_whenSourceIsEmpty_returnsConversionFailed() = runTest {
        val source = ""
        val state = SourceReceived("")
        assertEquals(
            ConversionFailed(source, resources.getString(R.string.conversion_failed_missing_url)),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenSourceIsGeoUri_returnsInputFound() = runTest {
        val source = "geo:1,2?q="
        val state = SourceReceived(source)
        assertEquals(
            InputMatched(
                source, MatchedInput(GeoUriInput.ID, fakeInputRepository.geoUriInput, source), permission = null
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenSourceHasUriInTheMiddle_returnsInputFound() = runTest {
        val source = "FOO\nhttps://www.osmand.net/foo\nBAR"
        val match = "https://www.osmand.net/foo"
        val state = SourceReceived(source)
        assertEquals(
            InputMatched(
                source, MatchedInput(OsmAndUriInput.ID, fakeInputRepository.osmAndUriInput, match), permission = null
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenSourceMatchesAnInput_returnsInputFound() = runTest {
        val source = "https://www.osmand.net/foo"
        val state = SourceReceived(source)
        assertEquals(
            InputMatched(
                source, MatchedInput(OsmAndUriInput.ID, fakeInputRepository.osmAndUriInput, source), permission = null
            ),
            state.transition(stateContext),
        )
    }

    @Test
    fun transition_whenSourceDoesNotMatchAnyInput_returnsConversionFailed() = runTest {
        val source = "https://example.org/"
        val state = SourceReceived(source)
        assertEquals(
            ConversionFailed(
                source,
                resources.getString(R.string.conversion_failed_unsupported_service)
            ),
            state.transition(stateContext),
        )
    }
}
