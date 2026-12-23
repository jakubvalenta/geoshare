package page.ooooo.geoshare.data.geo

import androidx.compose.runtime.Immutable
import com.lbt05.evil_transform.TransformUtil
import kotlinx.serialization.Serializable
import page.ooooo.geoshare.data.extensions.toScale
import page.ooooo.geoshare.data.extensions.toTrimmedString

/**
 * Point with spatial reference system (SRS) information.
 *
 * This is the main structure to represent geographical data. See its implementations such as [WGS84Point] and
 * [GCJ02Point].
 *
 * Each point has a [source], which describes where the point was read from, e.g. map link URI, or HTML document;
 * implementations must not set a default value in the constructor, so that when you create a point, you must
 * consciously decide where you read it from.
 */
@Serializable
sealed interface Point {
    val lat: Double?
    val lon: Double?
    val z: Double?
    val name: String?
    val placeId: String?
    val source: Source

    val latStr: String?
        get() = lat?.toScale(7)?.toTrimmedString()
    val lonStr: String?
        get() = lon?.toScale(7)?.toTrimmedString()
    val zStr: String?
        get() = z?.toScale(7)?.toTrimmedString()
    val zOrDefaultStr: String
        get() = (z ?: 16.0).toScale(7).toTrimmedString()
    val cleanName: String?
        get() = name?.replace('+', ' ')

    fun copy(z: Double? = null, name: String? = null): Point

    fun hasCoordinates(): Boolean = lat != null && lon != null

    fun hasName(): Boolean = !name.isNullOrEmpty()

    fun isAccurate(): Boolean
}

/**
 * Point that has coordinates in the international WGS 84 spatial reference system.
 *
 * Used by OpenStreetMap and many other services.
 */
@Immutable
@Serializable
data class WGS84Point(
    override val lat: Double? = null,
    override val lon: Double? = null,
    override val z: Double? = null,
    override val name: String? = null,
    override val placeId: String? = null,
    override val source: Source,
) : Point {
    constructor(naivePoint: NaivePoint, z: Double? = null, name: String? = null) : this(
        lat = naivePoint.lat,
        lon = naivePoint.lon,
        z = naivePoint.z ?: z,
        name = naivePoint.name ?: name,
        source = naivePoint.source,
    )

    override fun copy(z: Double?, name: String?) = WGS84Point(
        lat,
        lon,
        z = z ?: this@WGS84Point.z,
        name = name ?: this@WGS84Point.name,
        source = source,
    )

    override fun isAccurate() = true

    companion object {
        val Kilimanjaro by lazy {
            WGS84Point(-3.075833, 37.353333, source = Source.GENERATED)
        }
        val ForbiddenCity by lazy {
            WGS84Point(39.915833, 116.390833, source = Source.GENERATED)
        }
    }
}

/**
 * Point that has coordinates in the GCJ-02 spatial reference system when it's within a large rectangle that includes
 * mainland China, Hong Kong, Macao, Taiwan, Korea, and western Japan. Everywhere else the coordinates are in WGS 84.
 *
 * Used by Evil Transform.
 */
@Immutable
@Serializable
data class GCJ02Point(
    override val lat: Double? = null,
    override val lon: Double? = null,
    override val z: Double? = null,
    override val name: String? = null,
    override val placeId: String? = null,
    override val source: Source,
) : Point {
    constructor(naivePoint: NaivePoint, z: Double? = null, name: String? = null) : this(
        lat = naivePoint.lat,
        lon = naivePoint.lon,
        z = naivePoint.z ?: z,
        name = naivePoint.name ?: name,
        source = naivePoint.source,
    )

    override fun copy(
        z: Double?,
        name: String?,
    ) = GCJ02Point(
        lat,
        lon,
        z = z ?: this@GCJ02Point.z,
        name = name ?: this@GCJ02Point.name,
        source = source,
    )

    override fun isAccurate() = lat == null || lon == null || TransformUtil.outOfChina(lat, lon)
}

/**
 * Point that has coordinates in the GCJ-02 spatial reference system when it's within mainland China only. Within Hong
 * Kong, Macao, Taiwan, and everywhere else the coordinates are in WGS 84.
 *
 * Used by Google Maps.
 */
@Immutable
@Serializable
data class GCJ02MainlandChinaPoint(
    override val lat: Double? = null,
    override val lon: Double? = null,
    override val z: Double? = null,
    override val name: String? = null,
    override val placeId: String? = null,
    override val source: Source,
) : Point {
    constructor(naivePoint: NaivePoint, z: Double? = null, name: String? = null) : this(
        lat = naivePoint.lat,
        lon = naivePoint.lon,
        z = naivePoint.z ?: z,
        name = naivePoint.name ?: name,
        source = naivePoint.source,
    )

    override fun copy(
        z: Double?,
        name: String?,
    ) = GCJ02MainlandChinaPoint(
        lat,
        lon,
        z = z ?: this@GCJ02MainlandChinaPoint.z,
        name = name ?: this@GCJ02MainlandChinaPoint.name,
        source = source,
    )

    override fun isAccurate() = lat == null || lon == null || TransformUtil.outOfChina(lat, lon)
}

/**
 * Point that has coordinates in the GCJ-02 spatial reference system when it's within mainland China, Hong Kong, Macao,
 * or Taiwan. Everywhere else the coordinates are in WGS 84.
 *
 * Used by Amap.
 */
@Immutable
@Serializable
data class GCJ02GreaterChinaAndTaiwanPoint(
    override val lat: Double? = null,
    override val lon: Double? = null,
    override val z: Double? = null,
    override val name: String? = null,
    override val placeId: String? = null,
    override val source: Source,
) : Point {
    constructor(naivePoint: NaivePoint, z: Double? = null, name: String? = null) : this(
        lat = naivePoint.lat,
        lon = naivePoint.lon,
        z = naivePoint.z ?: z,
        name = naivePoint.name ?: name,
        source = naivePoint.source,
    )

    override fun copy(
        z: Double?,
        name: String?,
    ) = GCJ02GreaterChinaAndTaiwanPoint(
        lat,
        lon,
        z = z ?: this@GCJ02GreaterChinaAndTaiwanPoint.z,
        name = name ?: this@GCJ02GreaterChinaAndTaiwanPoint.name,
        source = source,
    )

    override fun isAccurate() = lat == null || lon == null || TransformUtil.outOfChina(lat, lon)
}

/**
 * Point that has coordinates in the Baidu Map spatial reference system.
 */
@Immutable
@Serializable
data class BD09MCPoint(
    override val lat: Double? = null,
    override val lon: Double? = null,
    override val z: Double? = null,
    override val name: String? = null,
    override val placeId: String? = null,
    override val source: Source,
) : Point {
    constructor(naivePoint: NaivePoint, z: Double? = null, name: String? = null) : this(
        lat = naivePoint.lat,
        lon = naivePoint.lon,
        z = naivePoint.z ?: z,
        name = naivePoint.name ?: name,
        source = naivePoint.source,
    )

    override fun copy(
        z: Double?,
        name: String?,
    ) = BD09MCPoint(
        lat,
        lon,
        z = z ?: this@BD09MCPoint.z,
        name = name ?: this@BD09MCPoint.name,
        source = source,
    )

    override fun isAccurate() = lat == null || lon == null
}
