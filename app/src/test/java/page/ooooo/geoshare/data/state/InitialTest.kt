package page.ooooo.geoshare.data.state

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.mock
import page.ooooo.geoshare.data.di.fakeInputRepository
import page.ooooo.geoshare.data.di.FakeUserPreferenceRepository

class InitialTest {
    private val stateContext = ConversionStateContext(
        inputRepository = fakeInputRepository,
        resources = mock(),
        userPreferenceRepository = FakeUserPreferenceRepository(),
    )

    @Test
    fun initial_returnsNull() = runTest {
        val state = ConversionState.Initial
        assertNull(state.transition(stateContext))
    }
}
