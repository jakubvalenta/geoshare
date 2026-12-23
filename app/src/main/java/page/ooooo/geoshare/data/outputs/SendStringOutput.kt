package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.sendTextViaApp

class SendStringOutput(
    override val value: String,
    override val activity: TextActivity,
) : ActivityOutput<String> {
    override val id = "SendStringOutput(value=$value, activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val smallIcon = null

    override suspend fun execute(context: Context) =
        context.sendTextViaApp(value, activity.packageName, activity.mimeType)
            .toOutputResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        appDetails[activity.packageName]?.label.orEmpty()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SendStringOutput
        return value == other.value && activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
