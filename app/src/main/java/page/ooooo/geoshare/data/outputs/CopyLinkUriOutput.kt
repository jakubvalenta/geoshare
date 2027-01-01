package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.extensions.firstGraphemeOrNull
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class CopyLinkUriOutput @Inject constructor(
    override val value: Point,
    private val link: Link,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : BasicOutput<Point> {
    override val id = "CopyLinkUriOutput(value=$value, link.uuid=${link.uuid})"
    override val category = OutputCategory.COPY_LINK
    override val smallIcon = ResourceIconDescriptor(R.drawable.content_copy_24px)

    fun getText(value: Point) =
        UriFormatter.formatUriString(
            coordinateConverter.toSrs(value, link.srs),
            link.coordsUriTemplate,
            link.nameUriTemplate,
            uriQuote = uriQuote,
        )

    override suspend fun execute(context: Context) =
        getText(value)?.let { text -> context.copyToClipboard(text) }.toOutputResult()

    override fun isEnabled() =
        !getText(value).isNullOrEmpty()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, link.name)

    override fun getLargeIcon(appDetails: AppDetails) =
        CharacterIconDescriptor(link.name.firstGraphemeOrNull())

    override fun getDescription() =
        getText(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as CopyLinkUriOutput
        return value == other.value && link == other.link
    }

    override fun hashCode() = link.hashCode()
}
