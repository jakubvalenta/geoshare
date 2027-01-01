package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard
import page.ooooo.geoshare.data.geo.Point

/**
 * Copies the name of the point to the clipboard.
 *
 * Only available when the point actually has a name.
 */
data class CopyNameOutput(override val value: Point) : BasicOutput<Point> {
    override val id = "CopyNameOutput(value=$value)"
    override val category = OutputCategory.COPY_NAME
    override val smallIcon = ResourceIconDescriptor(R.drawable.content_copy_24px)

    fun getText(value: Point) =
        value.cleanName

    override suspend fun execute(context: Context) =
        getText(value)?.let { text -> context.copyToClipboard(text) }.toOutputResult()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_name)

    override fun getDescription() =
        getText(value)
}
