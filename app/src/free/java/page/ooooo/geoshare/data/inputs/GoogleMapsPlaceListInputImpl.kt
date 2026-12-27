package page.ooooo.geoshare.data.inputs

import android.content.res.Resources
import android.webkit.WebSettings
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.geo.GCJ02MainlandChinaPoint
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.log.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleMapsPlaceListInputImpl @Inject constructor(
    private val log: Log,
) : GoogleMapsPlaceListInput, WebViewInput {
    @Serializable
    private data class ClientPoint(val lat: Double?, val lon: Double?)

    override val group = GoogleMapsInputGroup
    override fun getName(resources: Resources) = resources.getString(R.string.input_google_maps_place_list_name)

    override val allowedUrlPattern = GoogleMapsWebViewInput.allowedUrlPattern

    /**
     * Reads point from the page JavaScript state.
     *
     * It takes coordinates from the `APP_INITIALIZATION_STATE` global variable, which has this structure:
     *
     * ```
     * [
     *    { Uf: ..., Oa: ... },
     *    { Uf: ... },
     *    null,
     *    { Uf: [
     *        null,
     *        null,
     *        ...
     *        "...[null,[null,null,"",null,"",[null,null,52.50918,13.40685],..."
     *    ] },
     *    ...
     * ]
     * ```
     */
    // language=JavaScript
    override val unsafeClientJavaScript = $$"""
        () => {
            function findPointsInAppInitState(obj) {
                const MAX_PRECISION = 17;
                const LAT_NUM = `-?\\d{1,2}(?:\\.\\d{1,${MAX_PRECISION}})?`;
                const LON_NUM = `-?\\d{1,3}(?:\\.\\d{1,${MAX_PRECISION}})?`;
                const LAT = `[+ ]?(${LAT_NUM})`;
                const LON = `[+ ]?(${LON_NUM})`;
                const regexp = new RegExp(`\\[(?:null,null,|null,\\[)${LAT},${LON}]`, 'g');
                if (Array.isArray(obj)) {
                    for (const level1 of obj) {
                        if (level1 !== null && typeof(level1) === 'object' && !Array.isArray(level1)) {
                            for (const prop in level1) {
                                if (Object.hasOwn(level1, prop)) {
                                    const level2 = level1[prop];
                                    if (Array.isArray(level2)) {
                                        for (const level3 of level2) {
                                            if (typeof level3 === 'string') {
                                                const matches = [...level3.matchAll(regexp)];
                                                if (matches.length) {
                                                    return matches.map(m => ({ lat: m[1], lon: m[2] }));
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                return undefined;
            }
            const points = findPointsInAppInitState(window.APP_INITIALIZATION_STATE);
            if (points && points.length) {
                return JSON.stringify(points);
            }
            return undefined;
        }
    """.trimIndent()

    override fun parse(data: String, match: String, resources: Resources) = parseResult {
        val json = Json {
            explicitNulls = false
        }
        try {
            json.decodeFromString<List<ClientPoint>>(data)
        } catch (tr: IllegalArgumentException) {
            log.e(TAG, "Deserialization error", tr)
            null
        }?.run {
            points = map { GCJ02MainlandChinaPoint(it.lat, it.lon, source = Source.JAVASCRIPT_STATE) }
                .toImmutableList()
        }
    }

    override fun extendWebSettings(settings: WebSettings) =
        GoogleMapsWebViewInput.extendWebSettings(settings)

    override fun shouldInterceptRequest(requestUrlString: String) =
        GoogleMapsWebViewInput.shouldInterceptRequest(requestUrlString)

    companion object {
        const val ID = "GoogleMapsPlaceListInput"

        private const val TAG = ID
    }
}
