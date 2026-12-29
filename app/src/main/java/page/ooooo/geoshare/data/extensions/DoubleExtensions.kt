package page.ooooo.geoshare.data.extensions

import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Converts the absolute value to degrees, minutes, and seconds rounded to [secScale] decimal places.
 *
 * The sign is left to the caller, because 0 degrees can't carry it.
 */
fun Double.toDegMinSec(secScale: Int): Triple<Int, Int, Double> {
    // Round before splitting, so that seconds never round up to 60
    val totalSec = abs(this).toBigDecimal().multiply(3600.toBigDecimal()).setScale(secScale, RoundingMode.HALF_UP)
    val (totalMin, sec) = totalSec.divideAndRemainder(60.toBigDecimal())
    return Triple(totalMin.toInt() / 60, totalMin.toInt() % 60, sec.toDouble())
}

fun Double.toScale(scale: Int) = this.toBigDecimal().setScale(scale, RoundingMode.HALF_UP).toDouble()

fun Double.toTrimmedString(): String = if (this % 1.0 == 0.0) {
    this.roundToInt().toString()
} else {
    String.format(Locale.ROOT, "%.15f", this).trimEnd('0').trimEnd('.')
}
