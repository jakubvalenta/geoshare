package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.copyToClipboard

data class CopyStringOutput(override val value: String) : BasicOutput<String> {
    override val id = "CopyStringOutput(value=$value)"
    override val category = OutputCategory.COPY_LINK
    override val smallIcon = ResourceIconDescriptor(R.drawable.content_copy_24px)

    override suspend fun execute(context: Context) =
        context.copyToClipboard(value).toOutputResult()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_skip)

    override fun getDescription() =
        value
}
