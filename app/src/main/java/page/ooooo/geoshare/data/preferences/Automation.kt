package page.ooooo.geoshare.data.preferences

import android.content.res.Resources
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.MimeType
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.database.InitialLinks
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.database.UUIDSerializer
import page.ooooo.geoshare.data.extensions.firstGraphemeOrNull
import page.ooooo.geoshare.data.formatters.CoordinateFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.DefaultLog
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.outputs.CharacterIconDescriptor
import page.ooooo.geoshare.data.outputs.CopyCoordsDecOutput
import page.ooooo.geoshare.data.outputs.CopyCoordsDegMinSecOutput
import page.ooooo.geoshare.data.outputs.CopyGeoUriOutput
import page.ooooo.geoshare.data.outputs.CopyLinkUriOutput
import page.ooooo.geoshare.data.outputs.CopyNameOutput
import page.ooooo.geoshare.data.outputs.DrawableIconDescriptor
import page.ooooo.geoshare.data.outputs.IconDescriptor
import page.ooooo.geoshare.data.outputs.ImageVectorIconDescriptor
import page.ooooo.geoshare.data.outputs.NoopOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayCartesIGNUrlOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayMagicEarthUriOutput
import page.ooooo.geoshare.data.outputs.OpenIgoOutput
import page.ooooo.geoshare.data.outputs.OpenNavigationGoogleUriOutput
import page.ooooo.geoshare.data.outputs.OpenNavigationMagicEarthUriOutput
import page.ooooo.geoshare.data.outputs.OpenPointsGpxOutput
import page.ooooo.geoshare.data.outputs.OpenRouteGpxOutput
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput
import page.ooooo.geoshare.data.outputs.OpenStreetViewGoogleUriOutput
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.PlaceholderIconDescriptor
import page.ooooo.geoshare.data.outputs.ResourceIconDescriptor
import page.ooooo.geoshare.data.outputs.SavePointGpxOutput
import page.ooooo.geoshare.data.outputs.SavePointToContactOutput
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import page.ooooo.geoshare.data.outputs.SaveRouteGpxOutput
import page.ooooo.geoshare.data.outputs.SendPointOutput
import page.ooooo.geoshare.data.outputs.ShareDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.ShareLinkUriOutput
import page.ooooo.geoshare.data.outputs.ShareNavigationGoogleUriOutput
import page.ooooo.geoshare.data.outputs.SharePointsGpxOutput
import page.ooooo.geoshare.data.outputs.ShareRouteGpxOutput
import page.ooooo.geoshare.data.outputs.ShareStreetViewGoogleUriOutput
import page.ooooo.geoshare.data.uri.DefaultUriQuote
import page.ooooo.geoshare.data.uri.UriQuote
import java.util.UUID

@Serializable
sealed interface Automation {
    interface HasDelay

    fun getDescription(resources: Resources): String? = null
}

sealed interface BasicPointAutomation : Automation {
    fun toOutput(
        value: Point,
        coordinateConverter: CoordinateConverter,
        uriQuote: UriQuote = DefaultUriQuote,
    ): Output<*>?

    fun getLabel(resources: Resources): String

    fun getIcon(): IconDescriptor?
}

sealed interface BasicPointsAutomation : Automation {
    fun toOutput(
        value: Points,
        coordinateConverter: CoordinateConverter,
        uriQuote: UriQuote = DefaultUriQuote,
    ): Output<*>?

    fun getLabel(resources: Resources): String

    fun getIcon(): IconDescriptor?
}

sealed interface ActivityPointAutomation : Automation {
    val packageName: String?

    fun toOutput(
        value: Point,
        coordinateConverter: CoordinateConverter,
        log: Log = DefaultLog,
        uriQuote: UriQuote = DefaultUriQuote,
    ): Output<*>?

    fun getLabel(appDetails: AppDetails, resources: Resources): String

    fun getIcon(appDetails: AppDetails): IconDescriptor =
        appDetails[packageName]?.icon?.let { DrawableIconDescriptor(it) } ?: PlaceholderIconDescriptor
}

sealed interface ActivityPointsAutomation : Automation {
    val packageName: String?

    fun toOutput(
        value: Points,
        coordinateConverter: CoordinateConverter,
        log: Log = DefaultLog,
        uriQuote: UriQuote = DefaultUriQuote,
    ): Output<*>?

    fun getLabel(appDetails: AppDetails, resources: Resources): String

    fun getIcon(appDetails: AppDetails): IconDescriptor =
        appDetails[packageName]?.icon?.let { DrawableIconDescriptor(it) } ?: PlaceholderIconDescriptor
}

sealed interface LinkPointAutomation : Automation {
    val linkUUID: UUID

    fun toOutput(
        value: Point,
        coordinateConverter: CoordinateConverter,
        link: Link,
        uriQuote: UriQuote = DefaultUriQuote,
    ): Output<*>?

    fun getLabel(link: Link, resources: Resources): String

    fun getIcon(link: Link): IconDescriptor =
        CharacterIconDescriptor(link.name.firstGraphemeOrNull())
}

@Serializable
@SerialName("COPY_COORDS_DEC")
object CopyCoordsDecAutomation : BasicPointAutomation {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        CopyCoordsDecOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_coordinates)

    override fun getDescription(resources: Resources) =
        CoordinateFormatter.formatDecCoords(WGS84Point.Kilimanjaro)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.content_copy_24px)
}

@Serializable
@SerialName("COPY_COORDS_NSWE_DEC")
object CopyCoordsDegMinSecAutomation : BasicPointAutomation {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        CopyCoordsDegMinSecOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_coordinates)

    override fun getDescription(resources: Resources) =
        CoordinateFormatter.formatDegMinSecCoords(WGS84Point.Kilimanjaro)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.content_copy_24px)
}

@Serializable
@SerialName("COPY_GEO_URI")
object CopyGeoUriAutomation : BasicPointAutomation {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        CopyGeoUriOutput(value, coordinateConverter, uriQuote)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, resources.getString(R.string.converter_geo_name))

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.content_copy_24px)
}

@Serializable
@SerialName("COPY_LINK_URI")
data class CopyLinkUriAutomation(@Serializable(with = UUIDSerializer::class) override val linkUUID: UUID) :
    LinkPointAutomation {
    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_APPLE_MAPS_URI")
object CopyLinkDisplayAppleMapsUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString(InitialLinks.APPLE_MAPS_DISPLAY_UUID)

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_GOOGLE_MAPS_URI")
object CopyLinkDisplayGoogleMapsUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString(InitialLinks.GOOGLE_MAPS_DISPLAY_UUID)

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_MAGIC_EARTH_URI")
object CopyLinkDisplayMagicEarthUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString("b109970a-aef8-4482-9879-52e128fd0e07")

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_APPLE_MAPS_NAVIGATE_TO_URI")
object CopyLinkNavigationAppleMapsUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString(InitialLinks.APPLE_MAPS_NAVIGATION_UUID)

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_GOOGLE_MAPS_NAVIGATE_TO_URI")
object CopyLinkNavigationGoogleUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString("64b0b360-24ec-4113-9056-314223c6e19a")

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_MAGIC_EARTH_NAVIGATE_TO_URI")
object CopyLinkNavigationMagicEarthUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString("ee4f961c-44b0-4cb6-baad-1ed28edb8ec7")

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Deprecated("Replaced with CopyLinkUriAutomation")
@Serializable
@SerialName("COPY_GOOGLE_MAPS_STREET_VIEW_URI")
object CopyLinkStreetViewGoogleUriAutomation : LinkPointAutomation {
    override val linkUUID: UUID = UUID.fromString("9d7cd113-ce01-4b8b-82fe-856956b8b20a")

    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        CopyLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)
}

@Serializable
@SerialName("COPY_NAME")
object CopyNameAutomation : BasicPointAutomation {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        CopyNameOutput(value)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_name)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.content_copy_24px)
}

@Serializable
@SerialName("NOOP")
object NoopAutomation : BasicPointAutomation {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        NoopOutput

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.user_preferences_automation_nothing)

    override fun getIcon() = null
}

@Serializable
@SerialName("OPEN_APP")
data class OpenDisplayGeoUriAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenDisplayGeoUriOutput(value, UriActivity(packageName, UriScheme.GEO), coordinateConverter, uriQuote)
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_display,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_DISPLAY_CARTES_IGN_URL")
data class OpenDisplayCartesIGNUrlAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenDisplayCartesIGNUrlOutput(
                value,
                UriActivity(packageName, UriScheme.CARTES_IGN),
                coordinateConverter,
                uriQuote,
            )
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_display,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_DISPLAY_MAGIC_EARTH_URI")
data class OpenDisplayMagicEarthUriAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenDisplayMagicEarthUriOutput(
                value,
                UriActivity(packageName, UriScheme.MAGIC_EARTH),
                coordinateConverter,
                uriQuote,
            )
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_display,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_IGO")
data class OpenIgoAutomation(override val packageName: String?) : ActivityPointAutomation, Automation.HasDelay {
    // TODO Test OpenIgoAutomation
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenIgoOutput(value, IgoActivity(packageName), coordinateConverter)
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_navigate_to,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_APP_GOOGLE_MAPS_NAVIGATE_TO")
data class OpenNavigationGoogleUriAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenNavigationGoogleUriOutput(
                value,
                UriActivity(packageName, UriScheme.GOOGLE_NAVIGATION),
                coordinateConverter,
                uriQuote,
            )
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_navigate_to,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_APP_MAGIC_EARTH_NAVIGATE_TO")
data class OpenNavigationMagicEarthUriAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenNavigationMagicEarthUriOutput(
                value,
                UriActivity(packageName, UriScheme.MAGIC_EARTH),
                coordinateConverter,
                uriQuote,
            )
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_navigate_to,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_APP_GOOGLE_MAPS_STREET_VIEW")
data class OpenStreetViewGoogleUriAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenStreetViewGoogleUriOutput(
                value,
                UriActivity(packageName, UriScheme.GOOGLE_STREET_VIEW),
                coordinateConverter,
                uriQuote,
            )
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_street_view,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("OPEN_GPX_POINTS")
data class OpenPointsGpxAutomation(override val packageName: String?) : ActivityPointsAutomation,
    Automation.HasDelay {
    override fun toOutput(
        value: Points,
        coordinateConverter: CoordinateConverter,
        log: Log,
        uriQuote: UriQuote,
    ) =
        packageName?.let { packageName ->
            OpenPointsGpxOutput(value, FileActivity(packageName, FileType.GPX), coordinateConverter, log)
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_gpx_points_open_in, appDetails[packageName]?.label.orEmpty())
}

@Serializable
@SerialName("OPEN_GPX_ROUTE_MANY")
data class OpenRouteGpxAutomation(override val packageName: String?) : ActivityPointsAutomation, Automation.HasDelay {
    override fun toOutput(value: Points, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenRouteGpxOutput(value, FileActivity(packageName, FileType.GPX), coordinateConverter, log)
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_gpx_route_open_in, appDetails[packageName]?.label.orEmpty())
}

@Serializable
@SerialName("OPEN_APP_GPX_ROUTE")
data class OpenRouteOnePointGpxAutomation(override val packageName: String?) : ActivityPointAutomation,
    Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            OpenRouteOnePointGpxOutput(
                value,
                FileActivity(packageName, FileType.GPX_ONE_POINT),
                coordinateConverter,
                log
            )
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(
            R.string.conversion_succeeded_open_app_navigate_to,
            appDetails[packageName]?.label.orEmpty()
        )
}

@Serializable
@SerialName("SAVE_GPX_POINT")
object SavePointGpxAutomation : BasicPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        SavePointGpxOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_gpx_point_save)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.download_24px)
}

@Serializable
@SerialName("SAVE_GPX")
object SavePointsGpxAutomation : BasicPointsAutomation, Automation.HasDelay {
    override fun toOutput(value: Points, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        SavePointsGpxOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.conversion_succeeded_save_gpx)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.download_24px)
}

@Serializable
@SerialName("SAVE_POINT_TO_CONTACT")
object SavePointToContactAutomation : BasicPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        SavePointToContactOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_save_to_contact)

    override fun getIcon() =
        ImageVectorIconDescriptor(Icons.Default.AccountBox)
}

@Serializable
@SerialName("SAVE_GPX_ROUTE_MANY")
object SaveRouteGpxAutomation : BasicPointsAutomation, Automation.HasDelay {
    override fun toOutput(value: Points, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        SaveRouteGpxOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_gpx_route_save)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.download_24px)
}

@Serializable
@SerialName("SEND_POINT")
data class SendPointAutomation(override val packageName: String?) : ActivityPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, log: Log, uriQuote: UriQuote) =
        packageName?.let { packageName ->
            SendPointOutput(value, TextActivity(packageName, MimeType.TEXT_PLAIN), coordinateConverter, uriQuote)
        }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_send_via, appDetails[packageName]?.label.orEmpty())
}

@Serializable
@SerialName("SHARE")
object ShareDisplayGeoUriAutomation : BasicPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        ShareDisplayGeoUriOutput(value, coordinateConverter, uriQuote)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.share)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.location_on_24px)
}

@Serializable
@SerialName("SHARE_LINK_URI")
data class ShareLinkUriAutomation(@Serializable(with = UUIDSerializer::class) override val linkUUID: UUID) :
    LinkPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, link: Link, uriQuote: UriQuote) =
        ShareLinkUriOutput(value, link, coordinateConverter, uriQuote)

    override fun getLabel(link: Link, resources: Resources) =
        resources.getString(R.string.output_open_link, link.name)
}

@Serializable
@SerialName("SHARE_NAVIGATION_GOOGLE_URI")
object ShareNavigationGoogleUriAutomation : BasicPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        ShareNavigationGoogleUriOutput(value, coordinateConverter, uriQuote)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_open_navigation)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.navigation_24px)
}

@Serializable
@SerialName("SHARE_POINTS_GPX")
object SharePointsGpxAutomation : BasicPointsAutomation, Automation.HasDelay {
    override fun toOutput(value: Points, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        SharePointsGpxOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_gpx_points_share)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.route_24px)
}

@Serializable
@SerialName("SHARE_GPX_ROUTE")
object ShareRouteGpxAutomation : BasicPointsAutomation, Automation.HasDelay {
    override fun toOutput(value: Points, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        ShareRouteGpxOutput(value, coordinateConverter)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_gpx_route_share)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.route_24px)
}

@Serializable
@SerialName("SHARE_STREET_VIEW_GOOGLE_URI")
object ShareStreetViewGoogleUriAutomation : BasicPointAutomation, Automation.HasDelay {
    override fun toOutput(value: Point, coordinateConverter: CoordinateConverter, uriQuote: UriQuote) =
        ShareStreetViewGoogleUriOutput(value, coordinateConverter, uriQuote)

    override fun getLabel(resources: Resources) =
        resources.getString(R.string.output_open_street_view)

    override fun getIcon() =
        ResourceIconDescriptor(R.drawable.streetview_24px)
}

fun Automation.toOutput(
    point: Point,
    points: Points,
    coordinateConverter: CoordinateConverter,
    link: Link?,
    log: Log,
): Output<*>? =
    when (this) {
        is ActivityPointAutomation -> toOutput(point, coordinateConverter, log)
        is ActivityPointsAutomation -> toOutput(points, coordinateConverter, log)
        is BasicPointAutomation -> toOutput(point, coordinateConverter)
        is BasicPointsAutomation -> toOutput(points, coordinateConverter)
        is LinkPointAutomation -> link?.let { toOutput(point, coordinateConverter, it) }
    }

fun Automation.getLabel(
    appDetails: AppDetails,
    link: Link?,
    resources: Resources,
): String? =
    when (this) {
        is ActivityPointAutomation -> getLabel(appDetails, resources)
        is ActivityPointsAutomation -> getLabel(appDetails, resources)
        is BasicPointAutomation -> getLabel(resources)
        is BasicPointsAutomation -> getLabel(resources)
        is LinkPointAutomation -> link?.let { getLabel(it, resources) }
    }

fun Automation.getIcon(
    appDetails: AppDetails,
    link: Link?,
): IconDescriptor? =
    when (this) {
        is ActivityPointAutomation -> getIcon(appDetails)
        is ActivityPointsAutomation -> getIcon(appDetails)
        is BasicPointAutomation -> getIcon()
        is BasicPointsAutomation -> getIcon()
        is LinkPointAutomation -> link?.let { getIcon(it) }
    }
