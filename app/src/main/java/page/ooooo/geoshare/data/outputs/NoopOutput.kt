package page.ooooo.geoshare.data.outputs

import android.content.Context
import android.content.res.Resources
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.AppDetails

object NoopOutput : StringOutput {
    override val id = "NoopOutput"
    override val category = OutputCategory.NOOP
    override val icon = null

    override suspend fun execute(value: String, context: Context) = ActionResult.SUCCEEDED

    override fun getLabel(appDetails: AppDetails, resources: Resources) =
        resources.getString(R.string.user_preferences_automation_nothing)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        return other is NoopOutput
    }

    override fun hashCode() = javaClass.hashCode()
}
