package page.ooooo.geoshare.data.inputs

import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Test
import page.ooooo.geoshare.data.geo.Source
import page.ooooo.geoshare.data.geo.WGS84Point

class ParseResultTest {
    private val emptyResult = ParseResult.Success()
    private val coordinatesAndZoomAndNameResult = ParseResult.Success(
        persistentListOf(
            WGS84Point(3.0, 4.0, source = Source.URI),
            WGS84Point(1.0, 2.0, z = 3.14, name = "coordinatesAndZoomAndName", source = Source.URI),
        ),
        nextInputId = GoogleMapsHtmlInput.ID,
        nextMatch =  "coordinatesAndZoomAndNameMatch",
    )
    private val coordinatesResult = ParseResult.Success(
        persistentListOf(
            WGS84Point(3.0, 4.0, source = Source.URI),
            WGS84Point(1.0, 2.0, source = Source.URI),
        ),
        nextInputId = GoogleMapsHtmlInput.ID,
        nextMatch =  "coordinatesMatch",
    )
    private val zoomResult = ParseResult.Success(
        persistentListOf(
            WGS84Point(7.0, 8.0, source = Source.URI),
            WGS84Point(z = 3.14, source = Source.URI),
        ),
        nextInputId = GoogleMapsHtmlInput.ID,
        nextMatch =  "zoomMatch",
    )
    private val nameResult = ParseResult.Success(
        persistentListOf(
            WGS84Point(5.0, 6.0, source = Source.URI),
            WGS84Point(name = "nameResult", source = Source.URI),
        ),
        nextInputId = GoogleMapsHtmlInput.ID,
        nextMatch =  "nameMatch",
    )
    private val zoomAndNameResult = ParseResult.Success(
        persistentListOf(
            WGS84Point(9.0, 10.0, source = Source.URI),
            WGS84Point(name = "zoomAndNameResult", z = 3.14, source = Source.URI),
        ),
        nextInputId = GoogleMapsHtmlInput.ID,
        nextMatch =  "zoomAndNameMatch",
    )

    @Test
    fun merge_whenListIsEmpty_returnsEmptyResult() {
        assertEquals(
            emptyResult,
            emptyList<ParseResult.Success>().merge()
        )
    }

    @Test
    fun merge_whenListHasFirstResultWithCoordinatesOnly_returnsFirstResultUnchanged() {
        assertEquals(
            coordinatesResult,
            listOf(coordinatesResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasFirstResultWithNameOnly_returnsFirstResultUnchanged() {
        assertEquals(
            nameResult,
            listOf(nameResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasFirstResultWithCoordinatesAndZoomAndName_andSecondResultWithZoomAndName_returnsFirstResultUnchanged() {
        assertEquals(
            coordinatesAndZoomAndNameResult,
            listOf(coordinatesAndZoomAndNameResult, zoomAndNameResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasFirstResultWithCoordinatesOnlyAndSecondResultWithZoomOnly_returnsMergedResult() {
        assertEquals(
            ParseResult.Success(
                persistentListOf(
                    WGS84Point(3.0, 4.0, source = Source.URI),
                    WGS84Point(1.0, 2.0, z = 3.14, source = Source.URI),
                ),
                nextInputId = coordinatesResult.nextInputId,
                nextMatch = coordinatesResult.nextMatch,
            ),
            listOf(coordinatesResult, zoomResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasFirstResultWithCoordinatesOnlyAndSecondResultWithNameOnly_returnsMergedResult() {
        assertEquals(
            ParseResult.Success(
                persistentListOf(
                    WGS84Point(3.0, 4.0, source = Source.URI),
                    WGS84Point(1.0, 2.0, name = "nameResult", source = Source.URI),
                ),
                nextInputId = coordinatesResult.nextInputId,
                nextMatch = coordinatesResult.nextMatch,
            ),
            listOf(coordinatesResult, nameResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasFirstResultWithCoordinatesOnlyAndThirdResultWithZoomAndName_returnsMergedResult() {
        assertEquals(
            ParseResult.Success(
                persistentListOf(
                    WGS84Point(3.0, 4.0, source = Source.URI),
                    WGS84Point(1.0, 2.0, z = 3.14, name = "zoomAndNameResult", source = Source.URI),
                ),
                nextInputId = coordinatesResult.nextInputId,
                nextMatch = coordinatesResult.nextMatch,
            ),
            listOf(coordinatesResult, emptyResult, zoomAndNameResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasEmptyFirstResult_returnsFirstResultUnchanged() {
        assertEquals(
            emptyResult,
            listOf(emptyResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasEmptyFirstResultAndSecondResultWithCoordinatesOnly_returnsFirstResultUnchanged() {
        assertEquals(
            emptyResult,
            listOf(emptyResult, coordinatesResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasEmptyFirstResultAndSecondResultWithZoomOnly_returnsMergedResult() {
        assertEquals(
            ParseResult.Success(
                persistentListOf(
                    WGS84Point(z = 3.14, source = Source.URI),
                )
            ),
            listOf(emptyResult, zoomResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasEmptyFirstResultAndSecondResultWithNameOnly_returnsMergedResult() {
        assertEquals(
            ParseResult.Success(
                persistentListOf(
                    WGS84Point(name = "nameResult", source = Source.URI),
                )
            ),
            listOf(emptyResult, nameResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasEmptyFirstResultAndThirdResultWithZoomAndName_returnsMergedResult() {
        assertEquals(
            ParseResult.Success(
                persistentListOf(
                    WGS84Point(z = 3.14, name = "zoomAndNameResult", source = Source.URI),
                )
            ),
            listOf(emptyResult, emptyResult, zoomAndNameResult).merge(),
        )
    }

    @Test
    fun merge_whenListHasEmptyFirstResultAndEmptySecondResult_returnsFirstResultUnchanged() {
        assertEquals(
            emptyResult,
            listOf(emptyResult, emptyResult).merge(),
        )
    }
}
