package page.ooooo.geoshare.data

import kotlinx.collections.immutable.persistentListOf
import page.ooooo.geoshare.data.android.AppActivity
import page.ooooo.geoshare.data.android.AppCategory
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.FileType
import page.ooooo.geoshare.data.android.IgoActivity
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.android.sorted
import page.ooooo.geoshare.data.database.Link
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.outputs.CopyCoordsDecOutput
import page.ooooo.geoshare.data.outputs.CopyCoordsDegMinSecOutput
import page.ooooo.geoshare.data.outputs.CopyGeoUriOutput
import page.ooooo.geoshare.data.outputs.CopyLinkUriOutput
import page.ooooo.geoshare.data.outputs.CopyNameOutput
import page.ooooo.geoshare.data.outputs.CopyStringOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayCartesIGNUrlOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.OpenDisplayMagicEarthUriOutput
import page.ooooo.geoshare.data.outputs.OpenIgoOutput
import page.ooooo.geoshare.data.outputs.OpenNavigationGoogleUriOutput
import page.ooooo.geoshare.data.outputs.OpenNavigationMagicEarthUriOutput
import page.ooooo.geoshare.data.outputs.OpenPointsGpxOutput
import page.ooooo.geoshare.data.outputs.OpenRouteGpxOutput
import page.ooooo.geoshare.data.outputs.OpenRouteOnePointGpxOutput
import page.ooooo.geoshare.data.outputs.OpenStreetViewGoogleUriOutput
import page.ooooo.geoshare.data.outputs.OpenUnknownUriOutput
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.SavePointGpxOutput
import page.ooooo.geoshare.data.outputs.SavePointToContactOutput
import page.ooooo.geoshare.data.outputs.SavePointsGpxOutput
import page.ooooo.geoshare.data.outputs.SaveRouteGpxOutput
import page.ooooo.geoshare.data.outputs.SendPointOutput
import page.ooooo.geoshare.data.outputs.SendStringOutput
import page.ooooo.geoshare.data.outputs.ShareDisplayGeoUriOutput
import page.ooooo.geoshare.data.outputs.ShareLinkUriOutput
import page.ooooo.geoshare.data.outputs.ShareNavigationGoogleUriOutput
import page.ooooo.geoshare.data.outputs.SharePointsGpxOutput
import page.ooooo.geoshare.data.outputs.ShareRouteGpxOutput
import page.ooooo.geoshare.data.outputs.ShareStreetViewGoogleUriOutput
import page.ooooo.geoshare.data.uri.UriQuote
import javax.inject.Inject
import javax.inject.Singleton

data class AppOutputs<T>(
    val packageName: String,
    val outputs: List<T>,
)

data class AppsOutputs(
    val mapAppsOutputs: List<AppOutputs<Output<*>>> = emptyList(),
    val messagingAppsOutputs: List<AppOutputs<Output<*>>> = emptyList(),
    val exampleAppOutputs: AppOutputs<Output<*>>? = null,
)

data class LinkOutputs(
    val group: String,
    val outputs: List<Output<Point>>,
)

@Singleton
class OutputRepository @Inject constructor(
    private val coordinateConverter: CoordinateConverter,
    private val log: Log,
    private val uriQuote: UriQuote,
) {
    fun getPointCopyOutputs(point: Point, links: List<Link>): List<Output<Point>> =
        listOf(
            CopyCoordsDecOutput(point, coordinateConverter),
            CopyCoordsDegMinSecOutput(point, coordinateConverter),
            CopyNameOutput(point),
            CopyGeoUriOutput(point, coordinateConverter, uriQuote),
            *links
                .filter { it.sheetEnabled }
                .groupBy { it.groupOrName }
                .toSortedMap()
                .values
                .flatten()
                .map { link -> CopyLinkUriOutput(point, link, coordinateConverter, uriQuote) }
                .toTypedArray(),
        )

    fun getPointOpenOutputs(
        point: Point,
        activities: List<AppActivity>,
        hiddenApps: Set<String>?,
    ): List<AppOutputs<Output<*>>> {
        val points: Points = persistentListOf()
        val source = ""
        return activities
            .groupBy { it.packageName }
            .filterKeys { packageName -> hiddenApps?.contains(packageName) != true }
            .values
            .mapNotNull { activities ->
                activities.firstNotNullOfOrNull { activity ->
                    activity
                        .toOutputs(point, points, source)
                        .firstOrNull { output -> output.value is Point }
                        ?.let { firstPointOutput ->
                            AppOutputs(packageName = activity.packageName, outputs = listOf(firstPointOutput))
                        }
                }
            }
    }

    fun getPointSaveOutputs(point: Point): List<Output<Point>> =
        listOf(
            SavePointGpxOutput(point, coordinateConverter),
            SavePointToContactOutput(point, coordinateConverter),
        )

    fun getPointsSaveOutputs(points: Points): List<Output<Points>> =
        listOf(
            SaveRouteGpxOutput(points, coordinateConverter),
            SavePointsGpxOutput(points, coordinateConverter),
        )

    fun getPointsShareOutputs(points: Points): List<Output<Points>> =
        listOf(
            ShareRouteGpxOutput(points, coordinateConverter),
            SharePointsGpxOutput(points, coordinateConverter),
        )

    fun getAppsOutputs(
        point: Point,
        points: Points,
        source: String,
        activities: List<AppActivity>,
        hiddenApps: Set<String>?,
    ): AppsOutputs =
        activities
            .partition { activity ->
                when (activity.category) {
                    AppCategory.MAP -> true
                    AppCategory.MESSAGING -> false
                }
            }
            .let { (mapActivities, messagingActivities) ->
                val mapAppsOutputs = mapActivities.toOutputsForApps(point, points, source, hiddenApps)
                AppsOutputs(
                    mapAppsOutputs = mapAppsOutputs,
                    messagingAppsOutputs = messagingActivities.toOutputsForApps(point, points, source, hiddenApps),
                    exampleAppOutputs = PackageNames.examples.firstNotNullOfOrNull { packageName ->
                        mapAppsOutputs.firstOrNull { appOutputs -> appOutputs.packageName == packageName }
                    },
                )
            }

    fun getShareOutputs(point: Point, points: Points): List<Output<*>> =
        listOf(
            ShareDisplayGeoUriOutput(point, coordinateConverter, uriQuote),
            ShareNavigationGoogleUriOutput(point, coordinateConverter, uriQuote),
            ShareStreetViewGoogleUriOutput(point, coordinateConverter, uriQuote),
            ShareRouteGpxOutput(points, coordinateConverter),
            SharePointsGpxOutput(points, coordinateConverter),
            SavePointToContactOutput(point, coordinateConverter),
        )

    fun getLinksOutputs(point: Point, links: List<Link>): List<LinkOutputs> =
        links
            .filter { it.appEnabled }
            .groupBy { it.groupOrName }
            .toSortedMap()
            .mapNotNull { (group, links) ->
                LinkOutputs(
                    group = group,
                    outputs = listOf(
                        *links.map { link -> ShareLinkUriOutput(point, link, coordinateConverter, uriQuote) }
                            .toTypedArray(),
                        *links.map { link -> CopyLinkUriOutput(point, link, coordinateConverter, uriQuote) }
                            .toTypedArray(),
                    ),
                )
            }

    fun getPointChipsOutputs(point: Point, links: List<Link>): List<Output<Point>> =
        listOf(
            CopyGeoUriOutput(point, coordinateConverter, uriQuote),
            *links
                .filter { it.chipEnabled }
                .sortedBy { it.name }
                .map { link -> CopyLinkUriOutput(point, link, coordinateConverter, uriQuote) }
                .toTypedArray(),
        )

    fun getPointsChipsOutputs(points: Points): List<Output<Points>> =
        listOf(
            ShareRouteGpxOutput(points, coordinateConverter),
            SaveRouteGpxOutput(points, coordinateConverter),
            SavePointsGpxOutput(points, coordinateConverter),
        )

    fun getSourceCopyOutput(source: String): Output<String> =
        CopyStringOutput(source)

    fun getSourceAppsOutputs(source: String, activities: List<AppActivity>): List<AppOutputs<Output<String>>> =
        activities.mapNotNull { activity ->
            when (activity) {
                // Don't show an item for file or Igo activities, because we don't know how to create a file or Igo
                // Intent from the source, which is a URI or a text
                is FileActivity, is IgoActivity -> null

                is TextActivity -> AppOutputs(
                    packageName = activity.packageName,
                    outputs = listOf(SendStringOutput(source, activity)),
                )

                is UriActivity -> AppOutputs(
                    packageName = activity.packageName,
                    outputs = listOf(OpenUnknownUriOutput(source, activity)),
                )
            }
        }

    private fun List<AppActivity>.toOutputsForApps(
        point: Point,
        points: Points,
        source: String,
        hiddenApps: Set<String>?,
    ): List<AppOutputs<Output<*>>> =
        groupBy { it.packageName }
            .filterKeys { packageName -> hiddenApps?.contains(packageName) != true }
            .map { (packageName, activities) ->
                AppOutputs(
                    packageName = packageName,
                    outputs = activities
                        .sorted()
                        .flatMap { activity -> activity.toOutputs(point, points, source) },
                )
            }

    private fun AppActivity.toOutputs(point: Point, points: Points, source: String): List<Output<*>> =
        when (val activity = this) {
            is IgoActivity -> listOf(
                OpenIgoOutput(point, activity, coordinateConverter),
            )

            is FileActivity ->
                when (fileType) {
                    FileType.GPX -> listOf(
                        OpenRouteGpxOutput(points, activity, coordinateConverter, log),
                        OpenPointsGpxOutput(points, activity, coordinateConverter, log),
                    )

                    FileType.GPX_ONE_POINT -> listOf(
                        OpenRouteOnePointGpxOutput(point, activity, coordinateConverter, log),
                    )
                }

            is TextActivity -> listOf(
                SendPointOutput(point, activity, coordinateConverter, uriQuote),
            )

            is UriActivity ->
                when (uriScheme) {
                    UriScheme.CARTES_IGN -> listOf(
                        OpenDisplayCartesIGNUrlOutput(point, activity, coordinateConverter, uriQuote),
                    )

                    UriScheme.GEO -> listOf(
                        OpenDisplayGeoUriOutput(point, activity, coordinateConverter, uriQuote),
                    )

                    UriScheme.GOOGLE_NAVIGATION -> listOf(
                        OpenNavigationGoogleUriOutput(point, activity, coordinateConverter, uriQuote),
                    )

                    UriScheme.GOOGLE_STREET_VIEW -> listOf(
                        OpenStreetViewGoogleUriOutput(point, activity, coordinateConverter, uriQuote),
                    )

                    UriScheme.MAGIC_EARTH -> listOf(
                        OpenDisplayMagicEarthUriOutput(point, activity, coordinateConverter, uriQuote),
                        OpenNavigationMagicEarthUriOutput(point, activity, coordinateConverter, uriQuote),
                    )

                    UriScheme.UNKNOWN -> listOf(
                        OpenUnknownUriOutput(source, activity),
                    )
                }
        }
}
