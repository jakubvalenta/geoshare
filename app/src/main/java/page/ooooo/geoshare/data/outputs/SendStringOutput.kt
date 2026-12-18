package page.ooooo.geoshare.data.outputs

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.sendTextViaApp

class SendStringOutput(
    override val activity: TextActivity,
) : StringOutput, Output.HasActivity<TextActivity> {
    override val category = OutputCategory.OPEN_APP
    override val id = "SendStringOutput(activity=$activity)"

    override suspend fun execute(value: String, context: Context) =
        context.sendTextViaApp(value, activity.packageName, activity.mimeType)
            .toActionResult(openedApp = true)

    @Composable
    override fun label(appDetails: AppDetails) =
        appDetails[activity.packageName]?.label.orEmpty()

    override fun getMenuIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }

    @Composable
    override fun automationLabel(appDetails: AppDetails) =
        stringResource(R.string.output_send_via, appDetails[activity.packageName]?.label.orEmpty())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SendStringOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
