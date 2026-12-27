package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.WGS84Point

/**
 * @see DebugUriInput
 */
object DebugWebViewInput : WebViewInput {
    override val group = DebugInputGroup
    override fun getName(resources: Resources) = "Debug Input (WebView)"

    override val allowedUrlPattern by lazy {
        Regex("""https://www\.example\.com[/?#]\S+""")
    }

    // language=JavaScript
    override val unsafeClientJavaScript = """
        () => location.href;
    """.trimIndent()

    override fun parse(data: String, match: String, resources: Resources) =
        parseResult {
            points = persistentListOf(WGS84Point(NaivePoint.genRandomPoint()))
        }

    const val ID = "DebugWebViewInput"
}
