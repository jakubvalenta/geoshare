package page.ooooo.geoshare.data.formatters

import page.ooooo.geoshare.data.android.PackageNames

/**
 * Format of a Google Maps display URI that a receiving app understands.
 */
enum class GoogleMapsUriFlavor {
    /**
     * `https://www.google.com/maps/place/{lat},{lon}`, for apps that don't decode the URI and don't support search
     * queries. Points without coordinates can't be formatted.
     */
    PLACE_PATH,

    /**
     * `https://maps.google.com/?q={lat}%2C{lon}` or `https://maps.google.com/?q={name}`.
     */
    Q_PARAM,
}

fun String?.packageNameToGoogleMapsUriFlavor(): GoogleMapsUriFlavor =
    when (this) {
        PackageNames.MINI_NA,
        PackageNames.MINI_ROW,
        PackageNames.MY_BMW_NA,
        PackageNames.MY_BMW_ROW,
        -> GoogleMapsUriFlavor.PLACE_PATH

        else -> GoogleMapsUriFlavor.Q_PARAM
    }
