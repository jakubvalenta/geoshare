package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import page.ooooo.geoshare.R

/**
 * This input is not available in this build flavor.
 *
 * It does nothing, so the result of previous inputs is used.
 */
object GoogleMapsHtmlInputImpl : GoogleMapsHtmlInput, NoopInput {
    override val group = GoogleMapsInputGroup
    override fun getName(resources: Resources) = resources.getString(R.string.input_google_maps_html_name)

    const val ID = "GoogleMapsHtmlInput"
}
