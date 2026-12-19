package page.ooooo.geoshare.data.outputs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Resources
import androidx.core.content.getSystemService
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails

object CopyStringOutput : StringOutput {
    override val id = "CopyStringOutput"
    override val category = OutputCategory.COPY_LINK
    override val icon = ResourceIconDescriptor(R.drawable.content_copy_24px)

    override suspend fun execute(value: String, context: Context) =
        context.getSystemService<ClipboardManager>()
            ?.setPrimaryClip(ClipData.newPlainText(null, value))
            ?.let { true }
            .toActionResult()

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.conversion_succeeded_skip)

    override fun getDescription(value: String) =
        value
}
