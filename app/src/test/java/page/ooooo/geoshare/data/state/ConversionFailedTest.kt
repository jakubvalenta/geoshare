package page.ooooo.geoshare.data.state

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository

class ConversionFailedTest {
    private val source = "https://maps.google.com/foo"
    private val stateContext = ConversionStateContext(
        inputRepository = fakeInputRepository,
        resources = mock(),
        userPreferenceRepository = FakeUserPreferenceRepository(),
    )

    @Test
    fun transition_returnsNull() = runTest {
        val state = ConversionFailed(source, "Test message")
        assertNull(state.transition(stateContext))
    }
}
