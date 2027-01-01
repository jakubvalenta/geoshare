package page.ooooo.geoshare.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.time.Duration

@Composable
fun Counter(start: Duration, step: Duration, onFinish: () -> Unit, content: @Composable (counter: Duration) -> Unit) {
    var counter by remember { mutableStateOf(start) }

    LaunchedEffect(Unit) {
        while (counter.isPositive()) {
            delay(step.absoluteValue)
            counter += step
        }
        onFinish()
    }

    content(counter)
}
