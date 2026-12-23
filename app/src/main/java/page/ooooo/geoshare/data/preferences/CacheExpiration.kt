package page.ooooo.geoshare.data.preferences

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

enum class CacheExpiration(val duration: Duration) {
    ONE_HOUR(1.hours),
    TWENTY_FOUR_HOURS(24.hours),
    OFF(Duration.ZERO),
}
