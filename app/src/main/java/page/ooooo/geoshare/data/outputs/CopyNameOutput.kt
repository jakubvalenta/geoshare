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
object CopyNameOutput : PointOutput.WithoutLocation {
    override val id = "CopyNameOutput"
    override val category = OutputCategory.COPY_NAME
    override val icon = ResourceIconDescriptor(R.drawable.content_copy_24px)

    fun getText(value: Point) =
        value.cleanName

    override suspend fun execute(value: Point, context: Context) =
        getText(value)?.let { text -> context.copyToClipboard(text) }.toActionResult()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_copy_name)

    override fun getDescription(value: Point) =
        getText(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is CopyNameOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
