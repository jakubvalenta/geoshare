package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.openUriInDefaultApp
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.database.LinkType
import page.ooooo.geoshare.data.extensions.firstGraphemeOrNull
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class ShareLinkUriOutput @Inject constructor(
    override val value: Point,
    private val link: Link,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : BasicOutput<Point> {
    override val id = "ShareLinkUriOutput(value=$value, link.uuid=${link.uuid})"
    override val category = OutputCategory.SHARE_URI
    override val smallIcon = when (link.type) {
        LinkType.DISPLAY -> ResourceIconDescriptor(R.drawable.location_on_24px)
        LinkType.NAVIGATION -> ResourceIconDescriptor(R.drawable.navigation_24px)
        LinkType.SEARCH -> ImageVectorIconDescriptor(Icons.Default.Search)
        LinkType.STREET_VIEW -> ResourceIconDescriptor(R.drawable.streetview_24px)
    }

    fun getUriString() =
        UriFormatter.formatUriString(
            coordinateConverter.toSrs(value, link.srs),
            link.coordsUriTemplate,
            link.nameUriTemplate,
            uriQuote = uriQuote,
        )

    override suspend fun execute(context: Context) =
        getUriString()
            ?.let { uriString -> context.openUriInDefaultApp(uriString) }
            .toOutputResult(openedApp = true)

    override fun isEnabled() =
        !getUriString().isNullOrEmpty()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_open_link, link.name)

    override fun getLargeIcon(appDetails: AppDetails) =
        CharacterIconDescriptor(link.name.firstGraphemeOrNull())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ShareLinkUriOutput
        return value == other.value && link == other.link
    }

    override fun hashCode() = link.hashCode()
}
