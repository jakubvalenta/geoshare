package page.ooooo.geoshare.data.geo

import page.ooooo.geoshare.data.android.PackageNames

enum class Srs {
    GCJ02,
    GCJ02_MAINLAND_CHINA,
    GCJ02_GREATER_CHINA_AND_TAIWAN,
    WGS84,
}

fun String?.packageNameToSrs(): Srs =
    when (this) {
        PackageNames.AMAP -> Srs.GCJ02_GREATER_CHINA_AND_TAIWAN
        PackageNames.GOOGLE_MAPS, PackageNames.GMAPS_WV -> Srs.GCJ02_MAINLAND_CHINA
        // Notice that Baidu Map uses WGS 84 geo: URIs, although all its other links are in BD09MC
        else -> Srs.WGS84
    }
