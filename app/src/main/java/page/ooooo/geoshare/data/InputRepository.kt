package page.ooooo.geoshare.data

import page.ooooo.geoshare.BuildConfig
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.inputs.AmapShortLinkInput
import page.ooooo.geoshare.data.inputs.AmapUriInput
import page.ooooo.geoshare.data.inputs.AppleMapsHtmlInput
import page.ooooo.geoshare.data.inputs.AppleMapsUriInput
import page.ooooo.geoshare.data.inputs.BaiduMapShortLinkInput
import page.ooooo.geoshare.data.inputs.BaiduMapUriInput
import page.ooooo.geoshare.data.inputs.BaiduMapWebViewInput
import page.ooooo.geoshare.data.inputs.CartesIGNUriInput
import page.ooooo.geoshare.data.inputs.CoordinateInput
import page.ooooo.geoshare.data.inputs.DebugUriInput
import page.ooooo.geoshare.data.inputs.DebugWebViewInput
import page.ooooo.geoshare.data.inputs.GeoUriInput
import page.ooooo.geoshare.data.inputs.GoogleMapsAddressApiInput
import page.ooooo.geoshare.data.inputs.GoogleMapsHtmlInput
import page.ooooo.geoshare.data.inputs.GoogleMapsPlaceApiInput
import page.ooooo.geoshare.data.inputs.GoogleMapsPlaceListInput
import page.ooooo.geoshare.data.inputs.GoogleMapsShortLinkInput
import page.ooooo.geoshare.data.inputs.GoogleMapsUriInput
import page.ooooo.geoshare.data.inputs.GoogleNavigationUriInput
import page.ooooo.geoshare.data.inputs.GoogleSearchUriInput
import page.ooooo.geoshare.data.inputs.HereWeGoUriInput
import page.ooooo.geoshare.data.inputs.Input
import page.ooooo.geoshare.data.inputs.InputGroup
import page.ooooo.geoshare.data.inputs.InputId
import page.ooooo.geoshare.data.inputs.KagiMapsUriInput
import page.ooooo.geoshare.data.inputs.MagicEarthUriInput
import page.ooooo.geoshare.data.inputs.MapQuestHtmlInput
import page.ooooo.geoshare.data.inputs.MapQuestUriInput
import page.ooooo.geoshare.data.inputs.MapsMeUriInput
import page.ooooo.geoshare.data.inputs.MapyComShortLinkInput
import page.ooooo.geoshare.data.inputs.MapyComUriInput
import page.ooooo.geoshare.data.inputs.OpenStreetMapApiInput
import page.ooooo.geoshare.data.inputs.OpenStreetMapUriInput
import page.ooooo.geoshare.data.inputs.OsmAndUriInput
import page.ooooo.geoshare.data.inputs.PlusCodeTextInput
import page.ooooo.geoshare.data.inputs.PlusCodeUriInput
import page.ooooo.geoshare.data.inputs.UrbiHtmlInput
import page.ooooo.geoshare.data.inputs.UrbiUriInput
import page.ooooo.geoshare.data.inputs.WazeApiInput
import page.ooooo.geoshare.data.inputs.WazeHtmlInput
import page.ooooo.geoshare.data.inputs.WazeUriInput
import page.ooooo.geoshare.data.inputs.YahooMapsShortLinkInput
import page.ooooo.geoshare.data.inputs.YahooMapsUriInput
import page.ooooo.geoshare.data.inputs.YahooMapsWebViewInput
import page.ooooo.geoshare.data.inputs.YandexMapsHtmlInput
import page.ooooo.geoshare.data.inputs.YandexMapsShortLinkInput
import page.ooooo.geoshare.data.inputs.YandexMapsUriInput
import page.ooooo.geoshare.data.inputs.extraInputs
import javax.inject.Singleton

@Singleton
class InputRepository(
    val amapShortLinkInput: AmapShortLinkInput,
    val amapUriInput: AmapUriInput,
    val appleMapsHtmlInput: AppleMapsHtmlInput,
    val appleMapsUriInput: AppleMapsUriInput,
    val baiduMapShortLinkInput: BaiduMapShortLinkInput,
    val baiduMapUriInput: BaiduMapUriInput,
    val baiduMapWebViewInput: BaiduMapWebViewInput,
    val cartesIGNUriInput: CartesIGNUriInput,
    val coordinateInput: CoordinateInput,
    val debugUriInput: DebugUriInput,
    val debugWebViewInput: DebugWebViewInput,
    val geoUriInput: GeoUriInput,
    val googleMapsAddressApiInput: GoogleMapsAddressApiInput,
    val googleMapsHtmlInput: GoogleMapsHtmlInput,
    val googleMapsPlaceApiInput: GoogleMapsPlaceApiInput,
    val googleMapsPlaceListInput: GoogleMapsPlaceListInput,
    val googleMapsShortLinkInput: GoogleMapsShortLinkInput,
    val googleMapsUriInput: GoogleMapsUriInput,
    val googleNavigationUriInput: GoogleNavigationUriInput,
    val googleSearchUriInput: GoogleSearchUriInput,
    val hereWeGoUriInput: HereWeGoUriInput,
    val kagiMapsUriInput: KagiMapsUriInput,
    val magicEarthUriInput: MagicEarthUriInput,
    val mapQuestHtmlInput: MapQuestHtmlInput,
    val mapQuestUriInput: MapQuestUriInput,
    val mapsMeUriInput: MapsMeUriInput,
    val mapyComShortLinkInput: MapyComShortLinkInput,
    val mapyComUriInput: MapyComUriInput,
    val openStreetMapApiInput: OpenStreetMapApiInput,
    val openStreetMapUriInput: OpenStreetMapUriInput,
    val osmAndUriInput: OsmAndUriInput,
    val plusCodeTextInput: PlusCodeTextInput,
    val plusCodeUriInput: PlusCodeUriInput,
    val urbiHtmlInput: UrbiHtmlInput,
    val urbiUriInput: UrbiUriInput,
    val wazeApiInput: WazeApiInput,
    val wazeHtmlInput: WazeHtmlInput,
    val wazeUriInput: WazeUriInput,
    val yahooMapsShortLinkInput: YahooMapsShortLinkInput,
    val yahooMapsUriInput: YahooMapsUriInput,
    val yahooMapsWebViewInput: YahooMapsWebViewInput,
    val yandexMapsHtmlInput: YandexMapsHtmlInput,
    val yandexMapsShortLinkInput: YandexMapsShortLinkInput,
    val yandexMapsUriInput: YandexMapsUriInput,
) {
    private val all: Map<InputId, Input> = mapOf(
        AmapShortLinkInput.ID to amapShortLinkInput,
        AmapUriInput.ID to amapUriInput,
        AppleMapsHtmlInput.ID to appleMapsHtmlInput,
        AppleMapsUriInput.ID to appleMapsUriInput,
        BaiduMapShortLinkInput.ID to baiduMapShortLinkInput,
        BaiduMapUriInput.ID to baiduMapUriInput,
        BaiduMapWebViewInput.ID to baiduMapWebViewInput,
        CartesIGNUriInput.ID to cartesIGNUriInput,
        CoordinateInput.ID to coordinateInput,
        DebugUriInput.ID to debugUriInput,
        DebugWebViewInput.ID to debugWebViewInput,
        GeoUriInput.ID to geoUriInput,
        GoogleMapsAddressApiInput.ID to googleMapsAddressApiInput,
        GoogleMapsHtmlInput.ID to googleMapsHtmlInput,
        GoogleMapsPlaceApiInput.ID to googleMapsPlaceApiInput,
        GoogleMapsPlaceListInput.ID to googleMapsPlaceListInput,
        GoogleMapsShortLinkInput.ID to googleMapsShortLinkInput,
        GoogleMapsUriInput.ID to googleMapsUriInput,
        GoogleNavigationUriInput.ID to googleNavigationUriInput,
        GoogleSearchUriInput.ID to googleSearchUriInput,
        HereWeGoUriInput.ID to hereWeGoUriInput,
        KagiMapsUriInput.ID to kagiMapsUriInput,
        MagicEarthUriInput.ID to magicEarthUriInput,
        MapQuestHtmlInput.ID to mapQuestHtmlInput,
        MapQuestUriInput.ID to mapQuestUriInput,
        MapsMeUriInput.ID to mapsMeUriInput,
        MapyComShortLinkInput.ID to mapyComShortLinkInput,
        MapyComUriInput.ID to mapyComUriInput,
        OpenStreetMapApiInput.ID to openStreetMapApiInput,
        OpenStreetMapUriInput.ID to openStreetMapUriInput,
        OsmAndUriInput.ID to osmAndUriInput,
        PlusCodeTextInput.ID to plusCodeTextInput,
        PlusCodeUriInput.ID to plusCodeUriInput,
        UrbiHtmlInput.ID to urbiHtmlInput,
        UrbiUriInput.ID to urbiUriInput,
        WazeApiInput.ID to wazeApiInput,
        WazeHtmlInput.ID to wazeHtmlInput,
        WazeUriInput.ID to wazeUriInput,
        YahooMapsShortLinkInput.ID to yahooMapsShortLinkInput,
        YahooMapsUriInput.ID to yahooMapsUriInput,
        YahooMapsWebViewInput.ID to yahooMapsWebViewInput,
        YandexMapsHtmlInput.ID to yandexMapsHtmlInput,
        YandexMapsShortLinkInput.ID to yandexMapsShortLinkInput,
        YandexMapsUriInput.ID to yandexMapsUriInput,
    ) + extraInputs

    /**
     * Input objects that the conversion code should try when processing a map link
     */
    val orderedConversionInputs: Map<InputId, Input> = mapOf(
        GeoUriInput.ID to geoUriInput,
        GoogleMapsShortLinkInput.ID to googleMapsShortLinkInput,
        GoogleSearchUriInput.ID to googleSearchUriInput,
        GoogleMapsUriInput.ID to googleMapsUriInput,
        GoogleNavigationUriInput.ID to googleNavigationUriInput,
        AppleMapsUriInput.ID to appleMapsUriInput,
        AmapShortLinkInput.ID to amapShortLinkInput,
        AmapUriInput.ID to amapUriInput,
        BaiduMapShortLinkInput.ID to baiduMapShortLinkInput,
        BaiduMapUriInput.ID to baiduMapUriInput,
        CartesIGNUriInput.ID to cartesIGNUriInput,
        HereWeGoUriInput.ID to hereWeGoUriInput,
        KagiMapsUriInput.ID to kagiMapsUriInput,
        MagicEarthUriInput.ID to magicEarthUriInput,
        MapQuestHtmlInput.ID to mapQuestHtmlInput,
        MapQuestUriInput.ID to mapQuestUriInput,
        MapsMeUriInput.ID to mapsMeUriInput,
        MapyComShortLinkInput.ID to mapyComShortLinkInput,
        MapyComUriInput.ID to mapyComUriInput,
        OpenStreetMapUriInput.ID to openStreetMapUriInput,
        OsmAndUriInput.ID to osmAndUriInput,
        PlusCodeTextInput.ID to plusCodeTextInput,
        PlusCodeUriInput.ID to plusCodeUriInput,
        UrbiUriInput.ID to urbiUriInput,
        WazeUriInput.ID to wazeUriInput,
        YahooMapsShortLinkInput.ID to yahooMapsShortLinkInput,
        YahooMapsUriInput.ID to yahooMapsUriInput,
        YandexMapsShortLinkInput.ID to yandexMapsShortLinkInput,
        YandexMapsUriInput.ID to yandexMapsUriInput,
        CoordinateInput.ID to coordinateInput,
        *(if (BuildConfig.DEBUG) listOf(DebugUriInput.ID to debugUriInput) else emptyList()).toTypedArray(),
    )

    val grouped: Map<InputGroup, List<Input>> by lazy {
        all.values.groupBy { it.group }
    }

    operator fun get(inputId: InputId): Input? = all[inputId]

    fun genPlaceholderUris(randomPoint: Point): List<String> =
        listOf(
            googleMapsShortLinkInput,
            googleMapsUriInput,
            appleMapsUriInput,
            *all.values
                .filterIsInstance<Input.HasRandomSource>()
                .shuffled()
                .toTypedArray()
        )
            .mapNotNull { it.genRandomSource(randomPoint) }

    fun genRandomSource(randomPoint: Point): String? =
        all.values
            .filterIsInstance<Input.HasRandomSource>()
            .shuffled()
            .firstNotNullOfOrNull { it.genRandomSource(randomPoint) }

    fun getNewestVersionCode(): Int? =
        all.values.maxOfOrNull { input -> input.changelog.maxOfOrNull { it.addedInVersionCode } ?: 0 }
}
