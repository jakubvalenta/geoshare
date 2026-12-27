package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import kotlinx.collections.immutable.persistentListOf
import page.ooooo.geoshare.data.extensions.doubleGroupOrNull
import page.ooooo.geoshare.data.extensions.groupOrNull
import page.ooooo.geoshare.data.extensions.matchEntire
import page.ooooo.geoshare.data.extensions.toLatLonNamePoint
import page.ooooo.geoshare.data.formatters.UriFormatter
import page.ooooo.geoshare.data.geo.GCJ02GreaterChinaAndTaiwanPoint
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.uri.Uri
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AmapUriInput @Inject constructor(
    private val uriQuote: UriQuote,
) : BasicOfflineInput, Input.HasPattern, Input.HasRandomSource {
    override fun getName(resources: Resources) = group.getName(resources)
    override val group = AmapInputGroup
    override val changelog = persistentListOf(
        InputChangelogItem.Url(27, "https://wb.amap.com/"),
    )

    override val pattern = Regex("""((?:https?://)?wb\.amap\.com/$URI_REST)""")

    override fun parse(match: String, resources: Resources): ParseResult =
        Uri.parse(match, uriQuote).run {
            parseResult {
                // Coordinates and name in param 'p' (mobile)
                // https://wb.amap.com/?p=<id>,<lat>,<lon>,<name>
                Regex("""\w+,$LAT,$LON,?(?:$NAME_PARAM)?.*""").matchEntire(queryParams["p"]?.firstOrNull())
                    ?.toLatLonNamePoint(Source.URI)
                    ?.let {
                        points = persistentListOf(GCJ02GreaterChinaAndTaiwanPoint(it))
                        return@parseResult
                    }

                // Coordinates and name in param 'q' (mobile)
                // https://wb.amap.com/?q=<lat>,<lon>,<name>
                Regex("""$LAT,$LON,?(?:$NAME_PARAM)?.*""").matchEntire(queryParams["q"]?.firstOrNull())
                    ?.toLatLonNamePoint(Source.URI)
                    ?.let {
                        points = persistentListOf(GCJ02GreaterChinaAndTaiwanPoint(it))
                        return@parseResult
                    }

                // Coordinates and name in params 'lat', 'lng' and 'name' (desktop)
                LAT_PATTERN.matchEntire(queryParams["lat"]?.firstOrNull())?.doubleGroupOrNull()?.let { lat ->
                    LON_PATTERN.matchEntire(queryParams["lng"]?.firstOrNull())?.doubleGroupOrNull()?.let { lon ->
                        val name = Q_PARAM_PATTERN.matchEntire(queryParams["name"]?.firstOrNull())?.groupOrNull()
                        points = persistentListOf(
                            GCJ02GreaterChinaAndTaiwanPoint(lat, lon, name = name, source = Source.URI)
                        )
                        return@parseResult
                    }
                }
            }
        }

    override fun genRandomSource(point: Point) =
        UriFormatter.formatUriString(point, "https://wb.amap.com/?q={lat}%2C{lon}")

    companion object {
        const val ID = "AmapUriInput"
    }
}
