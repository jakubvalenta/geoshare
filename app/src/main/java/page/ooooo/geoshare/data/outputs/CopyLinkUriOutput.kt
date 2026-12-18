package page.ooooo.geoshare.data.outputs

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class CopyLinkUriOutput @Inject constructor(
    val link: Link,
    private val coordinateConverter: CoordinateConverter,
    override val uriQuote: UriQuote,
) : CopyPointTextOutput {
    override val category = OutputCategory.COPY_LINK
    override val id = "CopyLinkUriOutput"

    override fun getText(value: Point) =
        UriFormatter.formatUriString(
            coordinateConverter.toSrs(value, link.srs),
            link.coordsUriTemplate,
            link.nameUriTemplate,
            uriQuote = uriQuote,
        )

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.conversion_succeeded_copy_link, link.name)

    override fun getMenuIcon(appDetails: AppDetails) =
        ResourceIconDescriptor(R.drawable.content_copy_24px)

    override fun getIcon(appDetails: AppDetails) =
        link.icon

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as CopyLinkUriOutput
        return link == other.link
    }

    override fun hashCode() = link.hashCode()
}
