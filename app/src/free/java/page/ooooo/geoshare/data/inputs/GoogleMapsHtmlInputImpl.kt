package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import io.ktor.client.engine.HttpClientEngine
import io.ktor.utils.io.readLine
import kotlinx.collections.immutable.toImmutableList
import page.ooooo.geoshare.data.extensions.groupOrNull
import page.ooooo.geoshare.data.extensions.toLatLonPoint
import page.ooooo.geoshare.data.extensions.toLonLatPoint
import page.ooooo.geoshare.data.geo.GCJ02MainlandChinaPoint
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.network.DESKTOP_USER_AGENT
import page.ooooo.geoshare.data.network.FetchTools
import page.ooooo.geoshare.data.uri.Uri
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleMapsHtmlInputImpl @Inject constructor(
    private val googleMapsUriInput: dagger.Lazy<GoogleMapsUriInput>,
    private val googleMapsWebViewInput: dagger.Lazy<GoogleMapsWebViewInput>,
    private val log: Log,
    private val engine: HttpClientEngine,
    private val uriQuote: UriQuote,
) : GoogleMapsHtmlInput, BasicOnlineInput {
    override val group = GoogleMapsInputGroup

    override suspend fun parse(match: String, resources: Resources, fetchTools: FetchTools): ParseResult =
        fetchTools.getBodyAsChannel(
            match,
            engine,
            log,
            uriQuote,
            cookies = GoogleMapsShortLinkInput.COOKIES,
            // Set custom User-Agent, so that we don't receive Google Lite HTML, which doesn't contain coordinates in
            // case of Google Maps, or doesn't contain a link to Google Maps in case of Google Search.
            userAgent = DESKTOP_USER_AGENT,
        ) { data ->
            parseResultAsync {
                val directionsPreviewPattern = Regex("""%213d$LAT%214d$LON""")
                val pointPattern = Regex("""\[(?:null,null,|null,\[)$LAT,$LON]""")
                val defaultPointLinkPattern = Regex("""/@$LAT,$LON""")
                val defaultPointAppInitStatePattern =
                    Regex("""APP_INITIALIZATION_STATE=\[\[\[[\d.-]+,$LON,$LAT""")
                val genericMetaTagPattern = Regex("""<meta content="Google Maps" itemprop="name"""")
                val uriPattern = Regex("""data-url="([^"]+)"""")

                val mutableNaivePoints = mutableListOf<NaivePoint>()
                var defaultNaivePoint: NaivePoint? = null
                var genericMetaTagFound = false
                var redirectUriString: String? = null

                while (true) {
                    val line = data.readLine() ?: break
                    if (!genericMetaTagFound && genericMetaTagPattern.find(line) != null) {
                        log.d(TAG, "Generic meta tag matched line $line")
                        genericMetaTagFound = true
                    }
                    if (
                        mutableNaivePoints.addAll(
                            directionsPreviewPattern.findAll(line)
                                .mapNotNull { m -> m.toLatLonPoint(Source.HTML_NOT_SEMANTIC) }
                        )
                    ) {
                        log.d(TAG, "Directions preview pattern matched line $line")
                        // Stop parsing, so that we don't add points that we've just parsed again from SCRIPT tags
                        break
                    }
                    if (
                        mutableNaivePoints.addAll(
                            pointPattern.findAll(line)
                                .mapNotNull { m -> m.toLatLonPoint(Source.HTML_NOT_SEMANTIC) }
                        )
                    ) {
                        log.d(TAG, "Point pattern matched line $line")
                    }
                    if (defaultNaivePoint == null) {
                        defaultPointLinkPattern.find(line)?.toLatLonPoint(Source.HTML_NOT_SEMANTIC)?.let {
                            log.d(TAG, "Default point pattern 1 matched line $line")
                            defaultNaivePoint = it
                        }
                    }
                    if (defaultNaivePoint == null && !genericMetaTagFound) {
                        // When the HTML contains a generic "Google Maps" META tag instead of a specific one like
                        // "Berlin - Germany", then it seems that the APP_INITIALIZATION_STATE doesn't contain correct
                        // coordinates. It contains coordinates of the IP address that the HTTP request came from. So let's
                        // ignore these coordinates.
                        defaultPointAppInitStatePattern.find(line)?.toLonLatPoint(Source.HTML_NOT_SEMANTIC)?.let {
                            log.d(TAG, "Default point pattern 2 matched line $line")
                            defaultNaivePoint = it
                        }
                    }
                    if (redirectUriString == null) {
                        uriPattern.find(line)?.groupOrNull()?.let { attr ->
                            log.d(TAG, "URI pattern matched line $line")
                            redirectUriString = attr.decodeBasicHtmlEntities()
                        }
                    }
                }

                if (mutableNaivePoints.isEmpty()) {
                    if (defaultNaivePoint != null) {
                        mutableNaivePoints.add(defaultNaivePoint)
                    } else if (redirectUriString != null) {
                        val baseUri = Uri.parse(match, uriQuote)
                        val redirectUri = Uri.parse(redirectUriString, uriQuote).toAbsoluteUri(baseUri)
                        next = MatchedInput(googleMapsUriInput.get(), redirectUri.toString())
                    } else {
                        // Go to web parsing
                        val httpsMatch = match.replace("""^http://""".toRegex(), "https://")
                        next = MatchedInput(googleMapsWebViewInput.get(), httpsMatch)
                    }
                }

                points = mutableNaivePoints.map { GCJ02MainlandChinaPoint(it) }.toImmutableList()
            }
        }

    override fun toString() = TAG

    private companion object {
        private const val TAG = "GoogleMapsHtmlInput"
    }
}
