package page.ooooo.geoshare.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import page.ooooo.geoshare.data.InputRepository
import page.ooooo.geoshare.data.ServerRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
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
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.network.ServerHttpClientFactory
import page.ooooo.geoshare.data.uri.FakeUriQuote
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Singleton
import kotlin.time.Clock

@Module
@InstallIn(SingletonComponent::class)
object InputRepositoryModule {

    @Singleton
    @Provides
    fun provideInputRepository(
        amapShortLinkInput: AmapShortLinkInput,
        amapUriInput: AmapUriInput,
        appleMapsHtmlInput: AppleMapsHtmlInput,
        appleMapsUriInput: AppleMapsUriInput,
        baiduMapShortLinkInput: BaiduMapShortLinkInput,
        baiduMapUriInput: BaiduMapUriInput,
        baiduMapWebViewInput: BaiduMapWebViewInput,
        cartesIGNUriInput: CartesIGNUriInput,
        geoUriInput: GeoUriInput,
        googleMapsAddressApiInput: GoogleMapsAddressApiInput,
        googleMapsHtmlInput: GoogleMapsHtmlInput,
        googleMapsPlaceApiInput: GoogleMapsPlaceApiInput,
        googleMapsPlaceListInput: GoogleMapsPlaceListInput,
        googleMapsShortLinkInput: GoogleMapsShortLinkInput,
        googleMapsUriInput: GoogleMapsUriInput,
        googleNavigationUriInput: GoogleNavigationUriInput,
        hereWeGoUriInput: HereWeGoUriInput,
        kagiMapsUriInput: KagiMapsUriInput,
        magicEarthUriInput: MagicEarthUriInput,
        mapQuestHtmlInput: MapQuestHtmlInput,
        mapQuestUriInput: MapQuestUriInput,
        mapsMeUriInput: MapsMeUriInput,
        mapyComShortLinkInput: MapyComShortLinkInput,
        mapyComUriInput: MapyComUriInput,
        openStreetMapApiInput: OpenStreetMapApiInput,
        openStreetMapUriInput: OpenStreetMapUriInput,
        osmAndUriInput: OsmAndUriInput,
        plusCodeUriInput: PlusCodeUriInput,
        urbiHtmlInput: UrbiHtmlInput,
        urbiUriInput: UrbiUriInput,
        wazeApiInput: WazeApiInput,
        wazeHtmlInput: WazeHtmlInput,
        wazeUriInput: WazeUriInput,
        yahooMapsShortLinkInput: YahooMapsShortLinkInput,
        yahooMapsUriInput: YahooMapsUriInput,
        yahooMapsWebViewInput: YahooMapsWebViewInput,
        yandexMapsHtmlInput: YandexMapsHtmlInput,
        yandexMapsShortLinkInput: YandexMapsShortLinkInput,
        yandexMapsUriInput: YandexMapsUriInput,
    ): InputRepository =
        InputRepository(
            amapShortLinkInput = amapShortLinkInput,
            amapUriInput = amapUriInput,
            appleMapsHtmlInput = appleMapsHtmlInput,
            appleMapsUriInput = appleMapsUriInput,
            baiduMapShortLinkInput = baiduMapShortLinkInput,
            baiduMapUriInput = baiduMapUriInput,
            baiduMapWebViewInput = baiduMapWebViewInput,
            cartesIGNUriInput = cartesIGNUriInput,
            coordinateInput = CoordinateInput,
            debugUriInput = DebugUriInput,
            debugWebViewInput = DebugWebViewInput,
            geoUriInput = geoUriInput,
            googleMapsAddressApiInput = googleMapsAddressApiInput,
            googleMapsHtmlInput = googleMapsHtmlInput,
            googleMapsPlaceApiInput = googleMapsPlaceApiInput,
            googleMapsPlaceListInput = googleMapsPlaceListInput,
            googleMapsShortLinkInput = googleMapsShortLinkInput,
            googleMapsUriInput = googleMapsUriInput,
            googleNavigationUriInput = googleNavigationUriInput,
            googleSearchUriInput = GoogleSearchUriInput,
            hereWeGoUriInput = hereWeGoUriInput,
            kagiMapsUriInput = kagiMapsUriInput,
            magicEarthUriInput = magicEarthUriInput,
            mapQuestHtmlInput = mapQuestHtmlInput,
            mapQuestUriInput = mapQuestUriInput,
            mapsMeUriInput = mapsMeUriInput,
            mapyComShortLinkInput = mapyComShortLinkInput,
            mapyComUriInput = mapyComUriInput,
            openStreetMapApiInput = openStreetMapApiInput,
            openStreetMapUriInput = openStreetMapUriInput,
            osmAndUriInput = osmAndUriInput,
            plusCodeTextInput = PlusCodeTextInput,
            plusCodeUriInput = plusCodeUriInput,
            urbiHtmlInput = urbiHtmlInput,
            urbiUriInput = urbiUriInput,
            wazeApiInput = wazeApiInput,
            wazeHtmlInput = wazeHtmlInput,
            wazeUriInput = wazeUriInput,
            yahooMapsShortLinkInput = yahooMapsShortLinkInput,
            yahooMapsUriInput = yahooMapsUriInput,
            yahooMapsWebViewInput = yahooMapsWebViewInput,
            yandexMapsHtmlInput = yandexMapsHtmlInput,
            yandexMapsShortLinkInput = yandexMapsShortLinkInput,
            yandexMapsUriInput = yandexMapsUriInput,
        )
}

val fakeInputRepository: InputRepository by lazy {
    val engine: HttpClientEngine = MockEngine { throw NotImplementedError() }
    val log: Log = FakeLog
    val serverRepository: ServerRepository = FakeServerRepository()
    val uriQuote: UriQuote = FakeUriQuote
    val userPreferenceRepository: UserPreferenceRepository = FakeUserPreferenceRepository()
    val serverHttpClientFactory = ServerHttpClientFactory(
        engine = engine,
        keyStoreTools = FakeKeyStoreTools(),
        log = log,
        userPreferenceRepository = userPreferenceRepository,
    )
    val amapShortLinkInput = AmapShortLinkInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val amapUriInput = AmapUriInput(
        uriQuote = uriQuote,
    )
    val appleMapsUriInput = AppleMapsUriInput(
        uriQuote = uriQuote,
    )
    val appleMapsHtmlInput = AppleMapsHtmlInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val baiduMapShortLinkInput = BaiduMapShortLinkInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val baiduMapUriInput = BaiduMapUriInput(
        uriQuote = uriQuote,
    )
    val baiduMapWebViewInput = BaiduMapWebViewInput(
        log = log,
    )
    val cartesIGNUriInput = CartesIGNUriInput(
        uriQuote = uriQuote,
    )
    val geoUriInput = GeoUriInput(
        uriQuote = uriQuote,
    )
    val googleMapsShortLinkInput = GoogleMapsShortLinkInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val googleMapsUriInput = GoogleMapsUriInput(
        uriQuote = uriQuote,
    )
    val googleMapsAddressApiInput = GoogleMapsAddressApiInput(
        serverHttpClientFactory = serverHttpClientFactory,
        serverRepository = serverRepository,
        uriQuote = uriQuote,
    )
    val googleMapsPlaceApiInput = GoogleMapsPlaceApiInput(
        serverHttpClientFactory = serverHttpClientFactory,
        serverRepository = serverRepository,
        uriQuote = uriQuote,
    )
    val googleMapsHtmlInput = object : GoogleMapsHtmlInput {}
    val googleMapsPlaceListInput = object : GoogleMapsPlaceListInput {}
    val googleNavigationUriInput = GoogleNavigationUriInput(
        uriQuote = uriQuote,
    )
    val hereWeGoUriInput = HereWeGoUriInput(
        uriQuote = uriQuote,
    )
    val magicEarthUriInput = MagicEarthUriInput(
        uriQuote = uriQuote,
    )
    val mapQuestHtmlInput = MapQuestHtmlInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val mapQuestUriInput = MapQuestUriInput(
        uriQuote = uriQuote,
    )
    val mapsMeUriInput = MapsMeUriInput(
        uriQuote = uriQuote,
    )
    val mapyComShortLinkInput = MapyComShortLinkInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val mapyComUriInput = MapyComUriInput(
        uriQuote = uriQuote,
    )
    val openStreetMapUriInput = OpenStreetMapUriInput(
        uriQuote = uriQuote,
    )
    val openStreetMapApiInput = OpenStreetMapApiInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val kagiMapsUriInput = KagiMapsUriInput(
        uriQuote = uriQuote,
    )
    val osmAndUriInput = OsmAndUriInput(
        uriQuote = uriQuote,
    )
    val plusCodeUriInput = PlusCodeUriInput(
        uriQuote = uriQuote,
    )
    val urbiUriInput = UrbiUriInput(
        uriQuote = uriQuote,
    )
    val urbiHtmlInput = UrbiHtmlInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val wazeApiInput = WazeApiInput(
        clock = Clock.System,
        engine = engine,
        log = log,
    )
    val wazeUriInput = WazeUriInput(
        uriQuote = uriQuote
    )
    val wazeHtmlInput = WazeHtmlInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val yahooMapsShortLinkInput = YahooMapsShortLinkInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val yahooMapsUriInput = YahooMapsUriInput(
        uriQuote = uriQuote,
    )
    val yahooMapsWebViewInput = YahooMapsWebViewInput(
        log = log,
    )
    val yandexMapsShortLinkInput = YandexMapsShortLinkInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    val yandexMapsUriInput = YandexMapsUriInput(
        uriQuote = uriQuote,
    )
    val yandexMapsHtmlInput = YandexMapsHtmlInput(
        engine = engine,
        log = log,
        uriQuote = uriQuote,
    )
    InputRepository(
        amapShortLinkInput = amapShortLinkInput,
        amapUriInput = amapUriInput,
        appleMapsHtmlInput = appleMapsHtmlInput,
        appleMapsUriInput = appleMapsUriInput,
        baiduMapShortLinkInput = baiduMapShortLinkInput,
        baiduMapUriInput = baiduMapUriInput,
        baiduMapWebViewInput = baiduMapWebViewInput,
        cartesIGNUriInput = cartesIGNUriInput,
        coordinateInput = CoordinateInput,
        debugUriInput = DebugUriInput,
        debugWebViewInput = DebugWebViewInput,
        geoUriInput = geoUriInput,
        googleMapsAddressApiInput = googleMapsAddressApiInput,
        googleMapsHtmlInput = googleMapsHtmlInput,
        googleMapsPlaceApiInput = googleMapsPlaceApiInput,
        googleMapsPlaceListInput = googleMapsPlaceListInput,
        googleMapsShortLinkInput = googleMapsShortLinkInput,
        googleMapsUriInput = googleMapsUriInput,
        googleNavigationUriInput = googleNavigationUriInput,
        googleSearchUriInput = GoogleSearchUriInput,
        hereWeGoUriInput = hereWeGoUriInput,
        kagiMapsUriInput = kagiMapsUriInput,
        magicEarthUriInput = magicEarthUriInput,
        mapQuestHtmlInput = mapQuestHtmlInput,
        mapQuestUriInput = mapQuestUriInput,
        mapsMeUriInput = mapsMeUriInput,
        mapyComShortLinkInput = mapyComShortLinkInput,
        mapyComUriInput = mapyComUriInput,
        openStreetMapApiInput = openStreetMapApiInput,
        openStreetMapUriInput = openStreetMapUriInput,
        osmAndUriInput = osmAndUriInput,
        plusCodeTextInput = PlusCodeTextInput,
        plusCodeUriInput = plusCodeUriInput,
        urbiHtmlInput = urbiHtmlInput,
        urbiUriInput = urbiUriInput,
        wazeApiInput = wazeApiInput,
        wazeHtmlInput = wazeHtmlInput,
        wazeUriInput = wazeUriInput,
        yahooMapsShortLinkInput = yahooMapsShortLinkInput,
        yahooMapsUriInput = yahooMapsUriInput,
        yahooMapsWebViewInput = yahooMapsWebViewInput,
        yandexMapsHtmlInput = yandexMapsHtmlInput,
        yandexMapsShortLinkInput = yandexMapsShortLinkInput,
        yandexMapsUriInput = yandexMapsUriInput,
    )
}
