package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.sendTextViaApp

class SendStringOutput(
    override val activity: TextActivity,
) : StringOutput {
    override val id = "SendStringOutput(activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val icon = null

    override suspend fun execute(value: String, context: Context) =
        context.sendTextViaApp(value, activity.packageName, activity.mimeType)
            .toActionResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        appDetails[activity.packageName]?.label.orEmpty()

    override fun getAutomationLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.output_send_via, appDetails[activity.packageName]?.label.orEmpty())

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SendStringOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
