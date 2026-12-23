package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.prepareRequest
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.headers
import kotlinx.collections.immutable.toImmutableList
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.ServerRepository
import page.ooooo.geoshare.data.geo.GCJ02MainlandChinaPoint
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.network.FetchTools
import page.ooooo.geoshare.data.network.ResponseNetworkException
import page.ooooo.geoshare.data.network.ServerHttpClientFactory
import page.ooooo.geoshare.data.uri.Uri
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleMapsAddressApiInput @Inject constructor(
    private val googleMapsHtmlInput: dagger.Lazy<GoogleMapsHtmlInput>,
    private val serverHttpClientFactory: ServerHttpClientFactory,
    private val serverRepository: ServerRepository,
    private val uriQuote: UriQuote,
) : BasicOnlineInput {
    override fun getName(resources: Resources) = resources.getString(R.string.input_google_maps_address_api_name)
    override val group = GoogleMapsInputGroup
    override val cacheEnabled = false

    override suspend fun parse(match: String, resources: Resources, fetchTools: FetchTools) =
        parseResultAsync {
            // Parse URI
            val uri = Uri.parse(match, uriQuote)
            val googleMapsParseResult = GoogleMapsUriParser.parse(uri)
            points = googleMapsParseResult.points

            // Get API configuration
            val server = serverRepository.getSelectedGoogleMapsAddress() ?: run {
                // Go to HTML parsing, if server is not configured
                next = MatchedInput(googleMapsHtmlInput.get(), match)
                return@parseResultAsync
            }

            // Parse query
            val lastPoint = points.lastOrNull() ?: return@parseResultAsync
            val rawQuery = lastPoint.name?.takeIf { it.isNotEmpty() } ?: return@parseResultAsync

            // Remove trailing coordinates from query
            val query = Regex("""[\s+]*@$LAT$COORD_SEP$LON\s*$""").replace(rawQuery, "")

            // Call API
            val client = serverHttpClientFactory.createHttpClient(server)
            val res = try {
                client.use { client ->
                    client
                        .prepareRequest {
                            url(server.getUrl(query, uriQuote))
                            headers {
                                accept(ContentType.Application.Json)
                            }
                        }
                        .execute { response ->
                            response.body<ServerHttpClientFactory.GoogleMapsResults>()
                        }
                }
            } catch (tr: ResponseNetworkException) {
                if (tr.response.status == HttpStatusCode.BadRequest || tr.response.status == HttpStatusCode.NotFound) {
                    // Return no points
                    return@parseResultAsync
                }
                throw tr
            }

            // Update points
            val highestRankedResult = res.results?.firstOrNull() ?: return@parseResultAsync
            val point = GCJ02MainlandChinaPoint(
                lat = highestRankedResult.location.latitude,
                lon = highestRankedResult.location.longitude,
                z = lastPoint.z,
                name = query,
                source = Source.API
            )
            points = points.dropLast(1).plus(point).toImmutableList()
        }

    override fun toString() = TAG

    private companion object {
        const val TAG = "GoogleMapsAddressApiInput"
    }
}
