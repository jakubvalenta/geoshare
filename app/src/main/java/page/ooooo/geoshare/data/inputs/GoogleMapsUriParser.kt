package page.ooooo.geoshare.data.inputs

import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import page.ooooo.geoshare.data.extensions.doubleGroupOrNull
import page.ooooo.geoshare.data.extensions.groupOrNull
import page.ooooo.geoshare.data.extensions.matchEntire
import page.ooooo.geoshare.data.extensions.toLatLonPoint
import page.ooooo.geoshare.data.extensions.toLatLonZPoint
import page.ooooo.geoshare.data.extensions.toLonLatPoint
import page.ooooo.geoshare.data.extensions.toNamePoint
import page.ooooo.geoshare.data.extensions.toScale
import page.ooooo.geoshare.data.geo.GCJ02MainlandChinaPoint
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.uri.Uri

data class GoogleMapsParseResult(
    val points: Points = persistentListOf(),
    val isPlaceList: Boolean = false,
    val requiresHtmlParsing: Boolean = false,
)

class GoogleMapsParseResultScope {
    var points: Points = persistentListOf()
    var isPlaceList: Boolean = false
    var requiresHtmlParsing: Boolean = false

    internal fun build() = GoogleMapsParseResult(
        points = points,
        isPlaceList = isPlaceList,
        requiresHtmlParsing = requiresHtmlParsing,
    )
}

fun googleMapsParseResult(block: GoogleMapsParseResultScope.() -> Unit): GoogleMapsParseResult =
    GoogleMapsParseResultScope().apply { this.block() }.build()

object GoogleMapsUriParser {
    fun parse(uri: Uri): GoogleMapsParseResult = googleMapsParseResult {
        uri.run {
            // Google Search
            // https://www.google.com/share.google?q={id}
            // https://www.google.com/search
            if (!host.contains("maps") && pathParts.getOrNull(1) in setOf("search", "share.google")) {
                return@googleMapsParseResult
            }

            val z = Z_PATTERN.matchEntire(queryParams["zoom"]?.firstOrNull())?.doubleGroupOrNull()

            // API Directions
            // https://www.google.com/maps/dir/?origin={point1Lat},{point1Lon}&waypoints={point2Lat},{point2Lon}|{point3Lat},{point3Lon}...&destination={lastPointLat},{lastPointLon}
            // https://www.google.com/maps/dir/?origin={point1Name}&waypoints={point2Name}|{point3Name}...&destination={lastPointName}
            // https://www.google.com/maps/dir/?sdaddr={point1Lat},{point1Lon}&daddr={lastPointLat},{lastPointLon}
            // https://www.google.com/maps/dir/?sdaddr={point1Name}&daddr={lastPointName}
            buildList {
                listOf(
                    "origin",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "saddr",
                )
                    .firstNotNullOfOrNull { key ->
                        LAT_LON_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.toLatLonPoint(Source.URI)
                            ?: Q_PARAM_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.toNamePoint(Source.URI)
                    }
                    ?.let { add(it) }
                queryParams["waypoints"]?.firstOrNull()?.let { waypoints ->
                    addAll(
                        waypoints.split('|')
                            .filter { it.isNotBlank() }
                            .mapNotNull { waypointStr ->
                                LAT_LON_PATTERN.matchEntire(waypointStr)?.toLatLonPoint(Source.URI)
                                    ?: Q_PARAM_PATTERN.matchEntire(waypointStr)?.toNamePoint(Source.URI)
                            }
                    )
                }
                listOf(
                    "destination",
                    @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "daddr",
                )
                    .firstNotNullOfOrNull { key ->
                        LAT_LON_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.toLatLonPoint(Source.URI)
                            ?: Q_PARAM_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.toNamePoint(Source.URI)
                    }
                    ?.let { add(it) }
            }
                .takeIf { it.isNotEmpty() }
                ?.let { naivePoints ->
                    points = naivePoints.map { GCJ02MainlandChinaPoint(it, z) }.toImmutableList()
                    return@googleMapsParseResult
                }

            // API coordinates
            // https://maps.google.com/?ll={lat},{lon}
            // https://maps.google.com/?q={lat},{lon}
            listOf(
                "q",
                "query",
                "ll",
            )
                .firstNotNullOfOrNull { key ->
                    LAT_LON_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.toLatLonPoint(Source.URI)
                }?.let {
                    points = persistentListOf(GCJ02MainlandChinaPoint(it, z))
                    return@googleMapsParseResult
                }

            // API map center
            // https://maps.google.com/?center={lat},{lon}
            listOf(
                "viewpoint",
                "center",
            )
                .firstNotNullOfOrNull { key ->
                    LAT_LON_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.toLatLonPoint(Source.MAP_CENTER)
                }?.let {
                    points = persistentListOf(GCJ02MainlandChinaPoint(it, z))
                    return@googleMapsParseResult
                }

            // API search
            // https://maps.google.com/?q={name}
            // https://maps.google.com/?q={name}&query_place_id={name}
            // https://maps.google.com/?query_place_id={name}
            listOf(
                "q",
                "query",
            )
                .firstNotNullOfOrNull { key ->
                    Q_PARAM_PATTERN.matchEntire(queryParams[key]?.firstOrNull())?.groupOrNull()
                }
                .let { query ->
                    Q_PARAM_PATTERN.matchEntire(queryParams["query_place_id"]?.firstOrNull())?.groupOrNull()
                        .let { placeId ->
                            if (query != null || placeId != null) {
                                points = persistentListOf(
                                    GCJ02MainlandChinaPoint(z = z, name = query, placeId = placeId, source = Source.URI)
                                )
                                return@googleMapsParseResult
                            }
                        }
                }

            val parts = pathParts.dropWhile { it.isEmpty() || it == "maps" }
            val firstPart = parts.firstOrNull()
            when {
                // Empty
                firstPart == null || firstPart == "" -> {}

                // Directions
                // https://www.google.com/maps/place/{point}/{point}/@{centerX},{centerY},{centerZ}
                // Place
                // https://www.google.com/maps/place/{name}/@{centerX},{centerY},{centerZ}
                // Search
                // https://www.google.com/maps/search/{query}
                firstPart == "dir" || firstPart == "place" || firstPart == "search" -> {
                    points = parseParts(parts.drop(1), z)
                }

                // Place list
                // https://www.google.com/maps/placelists/list/{id}
                // https://www.google.com/maps/@/data=!3m1!4b1!...!2s{id}
                // https://www.google.com/maps/d/edit?mid={id}
                // https://www.google.com/maps/d/view?mid={id}
                firstPart == "placelists" || firstPart == "@" || firstPart == "d" -> {
                    isPlaceList = true
                }

                // Map center
                // https://www.google.com/maps/@{centerX},{centerY},{centerZ}
                // Street view
                // https://www.google.com/maps/@{centerX},{centerY},...
                firstPart.startsWith('@') -> {
                    points = parseParts(parts, z)
                }
            }
            if (points.lastOrNull()?.hasCoordinates() == true) {
                // The parsing of path parts succeeded
                return@googleMapsParseResult
            }

            // ID
            // https://maps.google.com/?ftid={id}
            // https://www.google.com/maps?cid={id}
            listOf(
                "cid",
                @Suppress("GrazieInspectionRunner", "SpellCheckingInspection") "ftid",
            )
                .firstOrNull { key ->
                    !queryParams[key].isNullOrEmpty()
                }
                ?.let {
                    requiresHtmlParsing = true
                    return@googleMapsParseResult
                }
        }
    }

    private fun parseParts(parts: List<String>, z: Double?): Points {
        val pointPattern = Regex("""$LAT$COORD_SEP$LON.*""")

        val mutableNaivePoints = mutableListOf<NaivePoint>()

        parts.forEach { part ->
            if (part.startsWith("data=")) {
                // Route stops
                // /{point1Name}/{point2Lat},{point2Lon}/.../data=...!4m{n}!4m{n}{stop1}{stop2}...
                val stopParts = parts.takeWhile { stopPart ->
                    listOf("@", "am=", "data=").none { stopPart.startsWith(it) }
                }
                val stops = parseRouteStops(part)
                if (stops.isNotEmpty() && stops.size == stopParts.size) {
                    val pathPoints = mutableNaivePoints.iterator()
                    val routePoints = stopParts.zip(stops).flatMap { (stopPart, stop) ->
                        val pathPoint = if (stopPart.isNotEmpty()) pathPoints.next() else null
                        // If the stop has no coordinates in data, keep it as it's written in the path
                        val point = stop.point?.copy(z = pathPoint?.z ?: z, name = pathPoint?.name) ?: pathPoint
                        listOfNotNull(point) + stop.viaPoints.map { it.copy(z = z) }
                    }
                    if (routePoints.isNotEmpty()) {
                        mutableNaivePoints.clear()
                        mutableNaivePoints.addAll(routePoints)
                    }
                    return@forEach
                }

                // Data lat-lon points
                // /data=...!3d{lat}!4d{lon}...!3d{lat}!4d{lon}...
                (Regex("""!3d$LAT!4d$LON""").findAll(part)
                    .mapNotNull { it.toLatLonPoint(Source.URI) }
                    .toList()
                    .takeIf { it.isNotEmpty() }
                // Data lon-lat points
                // /data=...!1d{lon}!2d{lat)...!1d{lon}!2d{lat}...
                    ?: Regex("""!1d$LON!2d$LAT""").findAll(part)
                        .mapNotNull { it.toLonLatPoint(Source.URI) }
                        .toList()
                        .takeIf { it.isNotEmpty() }
                    )?.let { naivePoints ->
                        // Overwrite previously found points, but keep their names
                        if (mutableNaivePoints.size == naivePoints.size) {
                            mutableNaivePoints.forEachIndexed { i, point ->
                                mutableNaivePoints[i] = naivePoints[i].copy(z = point.z, name = point.name)
                            }
                        } else {
                            // Overwrite previously found points
                            mutableNaivePoints.clear()
                            mutableNaivePoints.addAll(naivePoints.map { it.copy(z = z) })
                        }
                        return@forEach
                    }

            } else if (part.startsWith('@')) {
                // Map center
                // /@{lat},{lon},{z}z
                Regex("""@$LAT$COORD_SEP$LON(?:,${Z}z)?.*""").matchEntire(part)?.toLatLonZPoint(Source.MAP_CENTER)
                    ?.let { naivePoint ->
                        val lastPoint = mutableNaivePoints.lastOrNull()
                        if (lastPoint == null) {
                            // If we haven't already found a point, add center as a new point
                            mutableNaivePoints.add(naivePoint.let { it.copy(z = it.z ?: z) })
                        } else if (lastPoint.lat == null && lastPoint.lon == null) {
                            // If we've already found a point, but it has no coordinates, update it with center
                            mutableNaivePoints[mutableNaivePoints.size - 1] =
                                naivePoint.let { it.copy(z = it.z ?: lastPoint.z, name = lastPoint.name) }
                        } else {
                            // If we've already found a point, and it has coordinates, update it with zoom only
                            mutableNaivePoints[mutableNaivePoints.size - 1] =
                                lastPoint.copy(z = naivePoint.z)
                        }
                    }
            } else if (part.isNotEmpty() && !part.startsWith("am=")) {
                // Coordinates
                // /{lat},{lon}
                pointPattern.matchEntire(part)?.toLatLonPoint(Source.URI)?.let {
                    mutableNaivePoints.add(it.copy(z = z))
                }
                // Global Plus Code
                // https://www.google.com/maps/place/{code}
                    ?: PlusCodeParser.globalCodePattern.matchEntire(part)?.let { m ->
                        PlusCodeParser.decodePlusCode(m.value)?.let {
                            mutableNaivePoints.add(it.copy(lat = it.lat?.toScale(6), lon = it.lon?.toScale(6)))
                        }
                    }
                    // Name or Local Plus Code (not supported)
                    // /{name}
                    ?: mutableNaivePoints.add(NaivePoint(z = z, name = part, source = Source.URI))
            }
        }

        return mutableNaivePoints.map { GCJ02MainlandChinaPoint(it) }.toImmutableList()
    }

    /**
     * Finds route stops in path data
     *
     * Each stop is a field !1m{n}, where {n} is the number of fields that follow and belong to the stop. The stop has
     * no coordinates if they are already in the path:
     *
     * !1m0
     * !1m5!1m1!1s{id}!2m2!1d{lon}!2d{lat}
     * !1m5!1m4!1s{id}!8m2!3d{lat}!4d{lon}
     *
     * The stop can also contain points through which the user dragged the route on its way to the next stop:
     *
     * !1m5!3m4!1m2!1d{lon}!2d{lat}!3s{id}
     */
    private fun parseRouteStops(data: String): List<RouteStop> {
        val fields = data.split('!')
        val routeIndex = fields.zipWithNext().indexOfFirst { (a, b) -> a.startsWith("4m") && b.startsWith("4m") }
        if (routeIndex == -1) {
            return emptyList()
        }
        return buildList {
            var i = routeIndex + 2
            while (true) {
                val size = Regex("""1m(\d+)""").matchEntire(fields.getOrNull(i))?.groupOrNull()?.toIntOrNull() ?: break
                val stop = fields.drop(i + 1).take(size).joinToString("") { "!$it" }
                add(
                    RouteStop(
                        point = Regex("""!2m2!1d$LON!2d$LAT""").find(stop)?.toLonLatPoint(Source.URI)
                            ?: Regex("""!8m2!3d$LAT!4d$LON""").find(stop)?.toLatLonPoint(Source.URI),
                        viaPoints = Regex("""!3m\d+!1m2!1d$LON!2d$LAT""").findAll(stop)
                            .mapNotNull { it.toLonLatPoint(Source.URI) }
                            .toList(),
                    )
                )
                i += size + 1
            }
        }
    }

    private class RouteStop(val point: NaivePoint?, val viaPoints: List<NaivePoint>)
}
