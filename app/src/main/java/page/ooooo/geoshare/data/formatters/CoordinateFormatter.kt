package page.ooooo.geoshare.data.formatters

import page.ooooo.geoshare.data.extensions.toDegMinSec
import page.ooooo.geoshare.data.geo.WGS84Point

object CoordinateFormatter {
    fun formatDecCoords(point: WGS84Point) = point.run {
        latStr?.let { latStr ->
            lonStr?.let { lonStr ->
                "$latStr, $lonStr"
            }
        } ?: "0, 0"
    }

    fun formatDegMinSecCoords(point: WGS84Point): String = point.run {
        lat?.let { lat ->
            lon?.let { lon ->
                lat.toDegMinSec(5).let { (deg, min, sec) ->
                    "$deg°\u00a0$min′\u00a0$sec″\u00a0${if (lat < 0) "S" else "N"}, "
                } + lon.toDegMinSec(5).let { (deg, min, sec) ->
                    "$deg°\u00a0$min′\u00a0$sec″\u00a0${if (lon < 0) "W" else "E"}"
                }
            }
        } ?: "0 E, 0 N"
    }
}
