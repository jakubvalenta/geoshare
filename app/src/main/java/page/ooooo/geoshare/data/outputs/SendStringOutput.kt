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
    // TODO Add value to id
    override val id = "SendStringOutput(activity=$activity)"
    override val category = OutputCategory.OPEN_APP
    override val smallIcon = null

    override suspend fun execute(context: Context) =
        context.sendTextViaApp(value, activity.packageName, activity.mimeType)
            .toOutputResult(openedApp = true)

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        appDetails[activity.packageName]?.label.orEmpty()

    // TODO Add value to equals
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as SendStringOutput
        return activity == other.activity
    }

    override fun hashCode() = activity.hashCode()
}
