package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject

class CopyLinkUriOutput @Inject constructor(
    link: Link,
    private val coordinateConverter: CoordinateConverter,
    private val uriQuote: UriQuote,
) : PointOutput {
    override val id = "CopyLinkUriOutput"
    override val category = OutputCategory.COPY_LINK
    override val icon = ResourceIconDescriptor(R.drawable.content_copy_24px)
    override val param = LinkOutputParam(link)

    fun getText(value: Point) =
        UriFormatter.formatUriString(
            coordinateConverter.toSrs(value, param.link.srs),
            param.link.coordsUriTemplate,
            param.link.nameUriTemplate,
            uriQuote = uriQuote,
        )

    override fun isEnabled(value: Point) =
        !getText(value).isNullOrEmpty()

    override fun toAction(value: Point) = object : BasicAction {
        override suspend fun execute(context: Context) =
            getText(value)?.let { text -> context.copyToClipboard(text) }.toActionResult()
    }

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_link, param.link.name)

    override fun getDescription(value: Point) =
        getText(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as CopyLinkUriOutput
        return param == other.param
    }

    override fun hashCode() = param.hashCode()
}
