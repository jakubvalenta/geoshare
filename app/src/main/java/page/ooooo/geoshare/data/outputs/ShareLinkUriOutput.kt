package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.openUriInDefaultApp
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class ShareLinkUriOutput @Inject constructor(
    val link: Link,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : SharePointUriOutput {
    override val category = OutputCategory.SHARE_URI
    override val id = "ShareLinkUriOutput(link.uuid=${link.uuid})"

    override fun getUriString(value: Point) =
        UriFormatter.formatUriString(
            coordinateConverter.toSrs(value, link.srs),
            link.coordsUriTemplate,
            link.nameUriTemplate,
            uriQuote = uriQuote,
        )

    override suspend fun execute(value: Point, context: Context) =
        getUriString(value)?.let { uriString ->
            context.openUriInDefaultApp(uriString)
        }.let { success -> if (success == true) ActionResult.SUCCEEDED_AND_OPENED_APP else ActionResult.FAILED }

    override fun isEnabled(value: Point) =
        !getUriString(value).isNullOrEmpty()

    @Composable
    override fun label(appDetails: AppDetails) =
        stringResource(R.string.output_open_link, link.name)

    override fun getMenuIcon(appDetails: AppDetails) =
        link.menuIcon

    override fun getIcon(appDetails: AppDetails) =
        link.icon

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ShareLinkUriOutput
        return link == other.link
    }

    override fun hashCode() = link.hashCode()
}
