package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock

class GoogleMapsWebViewInputTest : InputTest {
    override val resources: Resources = mock()
    private val input = GoogleMapsWebViewInput

    @Test
    fun parse_returnsNextStep() = runTest {
        assertEquals(
            ParseResult.Success(
                nextInputId = GoogleMapsUriInput.ID,
                nextMatch = "https://maps.google.com/redirected",
            ),
            input.parse("https://maps.google.com/redirected", "https://maps.google.com/original"),
        )
    }
}
