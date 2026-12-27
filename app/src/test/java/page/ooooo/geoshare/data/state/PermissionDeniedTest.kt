package page.ooooo.geoshare.data.state

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.GoogleMapsShortLinkInput
import page.ooooo.geoshare.data.inputs.MatchedInput
import page.ooooo.geoshare.data.inputs.ParseResult
import page.ooooo.geoshare.data.preferences.Permission

class PermissionDeniedTest {
    private val source = "https://maps.google.com/foo"
    private val input = fakeInputRepository.googleMapsShortLinkInput
    private val matchedInput = MatchedInput(GoogleMapsShortLinkInput.ID, input, source)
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
    fun transition_returnsDataParsed() = runTest {
        val state = PermissionDenied(source, matchedInput, results)
        assertEquals(
            DataParsed(
                source, matchedInput, Permission.NEVER, results + (matchedInput to ParseResult.Success())
            ),
            state.transition(stateContext),
        )
    }
}
