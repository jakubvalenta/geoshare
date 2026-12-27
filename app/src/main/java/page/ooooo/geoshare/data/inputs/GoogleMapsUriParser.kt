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
    /**
     * Point found in the data part of the path
     *
     * @param point Null if the data doesn't contain coordinates, because they are already in the path
     * @param pathPartIndex Null if the point isn't in the path, e.g. when the user dragged the route
     */
    private data class DataPart(val point: NaivePoint?, val pathPartIndex: Int?)

    private val dataChunkPattern = Regex("""1m(\d+)""")
    private val dataLatLonPattern = Regex("""!3d$LAT!4d$LON""")
    private val dataLonLatPattern = Regex("""!1d$LON!2d$LAT""")
    private val dataPlaceLonLatPattern = Regex("""!2m2!1d$LON!2d$LAT""")
    private val dataDraggedLonLatPattern = Regex("""!1m2!1d$LON!2d$LAT""")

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

        // The index of a point is the same as the index of its path part. Empty path parts are null.
        val mutableNaivePoints = mutableListOf<NaivePoint?>()

        parts.forEachIndexed { i, part ->
            if (part.startsWith("data=")) {
                val newNaivePoints = parseDataPart(part, mutableNaivePoints.size).mapNotNull { (point, pathPartIndex) ->
                    val pathPoint = pathPartIndex?.let { mutableNaivePoints.getOrNull(it) }
                    // If the data doesn't contain coordinates, keep the point as it's written in the path
                    point?.copy(z = pathPoint?.z ?: z, name = pathPoint?.name) ?: pathPoint
                }
                if (newNaivePoints.isNotEmpty()) {
                    // Overwrite previously found points
                    mutableNaivePoints.clear()
                    mutableNaivePoints.addAll(newNaivePoints)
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
                // Add null for empty path parts before this one
                repeat(i - mutableNaivePoints.size) { mutableNaivePoints.add(null) }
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

        return mutableNaivePoints.filterNotNull().map { GCJ02MainlandChinaPoint(it) }.toImmutableList()
    }

    private fun parseDataPart(data: String, pathPartCount: Int): List<DataPart> {
        // Directions
        // /{pathPart0}/{pathPart1}/.../data=...!4m{n}...!4m{n}!{chunk0}!{chunk1}...
        val chunks = splitDataIntoChunks(data)
            .asSequence()
            .dropWhile { !it.startsWith("4m") }.drop(1)
            .dropWhile { !it.startsWith("4m") }.drop(1)
            .takeWhile { it.startsWith("1m") }
            .toList()

        if (chunks.isEmpty()) {
            // Place or search
            // /{pathPart0}/data=...!3d{lat}!4d{lon}...
            // /{pathPart0}/data=...!1d{lon}!2d{lat}...
            val points = dataLatLonPattern.findAll(data).mapNotNull { it.toLatLonPoint(Source.URI) }.toList()
                .ifEmpty { dataLonLatPattern.findAll(data).mapNotNull { it.toLonLatPoint(Source.URI) }.toList() }
            // If counts differ, some points come from a previous search, and we don't know which ones are in the path
            return points.mapIndexed { i, point -> DataPart(point, i.takeIf { points.size == pathPartCount }) }
        }

        val dataParts = mutableListOf<DataPart>()
        for ((i, chunk) in chunks.withIndex()) {
            // Place
            // 1m5!1m1!1s{id}!2m2!1d{lon}!2d{lat}
            // 1m5!1m4!1s{id}!8m2!3d{lat}!4d{lon}
            // Coordinates (they are only in the path)
            // 1m0
            val point = dataPlaceLonLatPattern.find(chunk)?.toLonLatPoint(Source.URI)
                ?: dataLatLonPattern.find(chunk)?.toLatLonPoint(Source.URI)
            dataParts.add(DataPart(point, i))

            // Via points, which Google Maps adds when the user drags the route
            // 1m5!3m4!1m2!1d{lon}!2d{lat}!3s{id}
            dataDraggedLonLatPattern.findAll(chunk).mapNotNull { it.toLonLatPoint(Source.URI) }.forEach {
                dataParts.add(DataPart(it, null))
            }
        }
        // Path parts that are missing in the data, because the link was cut off
        for (i in chunks.size until pathPartCount) {
            dataParts.add(DataPart(null, i))
        }
        return dataParts
    }

    /**
     * Splits data by "!" and joins each 1m{n} with the n fields that follow, because they belong together
     */
    private fun splitDataIntoChunks(data: String): List<String> {
        val chunks = mutableListOf<MutableList<String>>()
        var remaining = 0
        for (field in data.split('!')) {
            if (remaining > 0) {
                chunks.last().add(field)
                remaining--
            } else {
                chunks.add(mutableListOf(field))
                remaining = dataChunkPattern.matchEntire(field)?.groupOrNull()?.toIntOrNull() ?: 0
            }
        }
        return chunks.map { it.joinToString("!") }
    }
}
