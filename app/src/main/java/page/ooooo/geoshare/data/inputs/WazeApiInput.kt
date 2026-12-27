package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.http.buildUrl
import io.ktor.serialization.kotlinx.json.json
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.extensions.chunkedPairs
import page.ooooo.geoshare.data.extensions.removeRepeated
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.network.FetchTools
import page.ooooo.geoshare.data.network.configureLogging
import page.ooooo.geoshare.data.network.rethrowExceptionsAsNetworkException
import page.ooooo.geoshare.data.network.setDefaultTimeouts
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Clock

@Singleton
class WazeApiInput @Inject constructor(
    private val clock: Clock,
    private val engine: HttpClientEngine,
    private val log: Log,
) : BasicOnlineInput {
    @Serializable
    private data class CalculatedLocation(
        val latitude: Double,
        val longitude: Double,
        val city: String? = null, // We assume city can be missing
        val street: String? = null, // We assume street can be missing
    )

    @Serializable
    private data class PickUpGetDriverInfo(
        val calculatedLocation: CalculatedLocation? = null,
        val lat: Double? = null,
        val lon: Double? = null,
        val message: String? = null,
        val route: List<Double>? = null,
        val status: String,
    )

    override fun getName(resources: Resources) = resources.getString(R.string.input_waze_api_name)
    override val group = WazeInputGroup

    override suspend fun parse(match: String, resources: Resources, fetchTools: FetchTools) =
        HttpClient(engine) {
            expectSuccess = true
            configureLogging(log)
            setDefaultTimeouts()
            rethrowExceptionsAsNetworkException(log)

            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }.use { client ->
            client
                .get("https://www.waze.com/row-rtserver/web/PickUpGetDriverInfo") {
                    buildUrl {
                        parameter("token", match)
                        parameter("getUserInfo", "true")
                        parameter("_", clock.now().toEpochMilliseconds().toString())
                        accept(ContentType.Application.Json)
                    }
                }
                .body<PickUpGetDriverInfo>()
        }.let { info ->
            parseResult {
                when (info.status) {
                    "error" ->
                        if (info.message?.startsWith("invalid token") == true) {
                            warningMessage = resources.getString(R.string.input_waze_warning_route_expired)
                        }

                    "ok" ->
                        if (info.route != null) {
                            points = buildList {
                                if (info.lat != null && info.lon != null) {
                                    add(WGS84Point(info.lat, info.lon, source = Source.API))
                                }
                                addAll(
                                    info.route
                                        .chunkedPairs()
                                        .removeRepeated { prev, curr -> prev?.first == curr.first && prev.second == curr.second }
                                        .map { (lon, lat) -> WGS84Point(lat, lon, source = Source.API) }
                                )
                                if (info.calculatedLocation != null) {
                                    add(
                                        WGS84Point(
                                            info.calculatedLocation.latitude, info.calculatedLocation.longitude,
                                            name = listOfNotNull(
                                                info.calculatedLocation.street,
                                                info.calculatedLocation.city
                                            )
                                                .takeIf { it.isNotEmpty() }
                                                ?.joinToString(", "),
                                            source = Source.API,
                                        )
                                    )
                                }
                            }.toImmutableList()
                        } else {
                            warningMessage = resources.getString(R.string.input_waze_warning_route_empty)
                        }
                }
            }
        }

    companion object {
        const val ID = "WazeApiInput"
    }
}
