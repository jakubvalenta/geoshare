package page.ooooo.geoshare.ui.components

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.AppOutputs
import page.ooooo.geoshare.data.OutputRepository
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.MimeType
import page.ooooo.geoshare.data.android.PackageNames
import page.ooooo.geoshare.data.android.TextActivity
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.UriScheme
import page.ooooo.geoshare.data.di.defaultFakeLinks
import page.ooooo.geoshare.data.di.fakeActivities
import page.ooooo.geoshare.data.di.getFakeAppDetails
import page.ooooo.geoshare.data.extensions.zipWithNextFirstNull
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.Geometries
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.DefaultLog
import page.ooooo.geoshare.data.outputs.DrawableIconDescriptor
import page.ooooo.geoshare.data.outputs.OpenUnknownUriOutput
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.PlaceholderIconDescriptor
import page.ooooo.geoshare.data.outputs.ResourceIconDescriptor
import page.ooooo.geoshare.data.outputs.SendStringOutput
import page.ooooo.geoshare.data.uri.DefaultUriQuote
import page.ooooo.geoshare.ui.ResultSheetState
import page.ooooo.geoshare.ui.theme.AppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultSheet(
    appDetails: StateFlow<AppDetails>,
    state: StateFlow<ResultSheetState?>,
    initialSheetValue: SheetValue = SheetValue.Hidden,
    onDismissRequest: () -> Unit,
    onExecute: (output: Output<*>) -> Unit,
) {
    val state by state.collectAsStateWithLifecycle()

    ResultSheet(
        appDetails = appDetails,
        state = state,
        initialSheetValue = initialSheetValue,
        onDismissRequest = onDismissRequest,
        onExecute = onExecute,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResultSheet(
    appDetails: StateFlow<AppDetails>,
    state: ResultSheetState?,
    initialSheetValue: SheetValue = SheetValue.Hidden,
    onDismissRequest: () -> Unit,
    onExecute: (output: Output<*>) -> Unit,
) {
    with(state) {
        when (this) {
            is ResultSheetState.PointCopy ->
                ResultSheet(
                    initialSheetValue = initialSheetValue,
                    onDismissRequest = onDismissRequest,
                ) { onHide ->
                    ResultSheetDefaultContent(
                        appDetails = appDetails,
                        outputs = outputs,
                        title = pointTitle(point, pointCount, pointIndex),
                        onHide = onHide,
                        onExecute = onExecute,
                    )
                }

            is ResultSheetState.PointOpen ->
                ResultSheet(
                    initialSheetValue = initialSheetValue,
                    onDismissRequest = onDismissRequest,
                ) { onHide ->
                    ResultSheetOpenPointContent(
                        appDetails = appDetails,
                        appsOutputs = appsOutputs,
                        title = pointTitle(point, pointCount, pointIndex),
                        onHide = onHide,
                        onExecute = onExecute,
                    )
                }

            is ResultSheetState.PointSave ->
                ResultSheet(
                    initialSheetValue = initialSheetValue,
                    onDismissRequest = onDismissRequest,
                ) { onHide ->
                    ResultSheetDefaultContent(
                        appDetails = appDetails,
                        outputs = outputs,
                        title = pointTitle(point, pointCount, pointIndex),
                        onHide = onHide,
                        onExecute = onExecute,
                    )
                }

            is ResultSheetState.PointsSave ->
                ResultSheet(
                    initialSheetValue = initialSheetValue,
                    onDismissRequest = onDismissRequest,
                ) { onHide ->
                    ResultSheetDefaultContent(
                        appDetails = appDetails,
                        outputs = outputs,
                        title = stringResource(R.string.conversion_succeeded_point_all, points.size),
                        onHide = onHide,
                        onExecute = onExecute,
                    )
                }

            is ResultSheetState.PointsShare ->
                ResultSheet(
                    initialSheetValue = initialSheetValue,
                    onDismissRequest = onDismissRequest,
                ) { onHide ->
                    ResultSheetDefaultContent(
                        appDetails = appDetails,
                        outputs = outputs,
                        title = stringResource(R.string.conversion_succeeded_point_all, points.size),
                        onHide = onHide,
                        onExecute = onExecute,
                    )
                }

            is ResultSheetState.SourceShare ->
                ResultSheet(
                    initialSheetValue = initialSheetValue,
                    onDismissRequest = onDismissRequest,
                ) { onHide ->
                    ResultSheetSourceContent(
                        appDetailsForSource = appDetailsForSource,
                        appsOutputs = appsOutputs,
                        copyOutput = copyOutput,
                        onHide = onHide,
                        onExecute = onExecute,
                    )
                }

            null -> {}
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResultSheet(
    initialSheetValue: SheetValue = SheetValue.Hidden,
    onDismissRequest: () -> Unit,
    content: @Composable (onHide: () -> Unit) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(initialSheetValue)

    ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = sheetState) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true }
                .testTag("geoShareResultSheet")
        ) {
            content {
                coroutineScope
                    .launch {
                        sheetState.hide()
                    }
                    .invokeOnCompletion {
                        if (!sheetState.isVisible) {
                            onDismissRequest()
                        }
                    }
            }
        }
    }
}

@Composable
private fun <T> ResultSheetDefaultContent(
    appDetails: StateFlow<AppDetails>,
    outputs: List<Output<T>>,
    title: String?,
    onExecute: (output: Output<*>) -> Unit,
    onHide: () -> Unit,
) {
    val resources = LocalResources.current

    val appDetails by appDetails.collectAsStateWithLifecycle()

    SheetSection(title = title) {
        outputs.zipWithNextFirstNull { prevOutput, output ->
            val enabled = output.isEnabled()
            SheetListItem(
                headlineText = output.getLabel(appDetails, resources),
                enabled = enabled,
                onClick = {
                    onHide()
                    onExecute(output)
                },
                supportingText = if (enabled) {
                    output.getDescription()
                } else {
                    stringResource(R.string.not_available)
                },
                icon = output.getLargeIcon(appDetails),
                prevIcon = prevOutput?.getLargeIcon(appDetails),
            )
        }
    }
}

@Composable
private fun ResultSheetOpenPointContent(
    appDetails: StateFlow<AppDetails>,
    appsOutputs: List<AppOutputs<Output<*>>>,
    title: String?,
    onExecute: (output: Output<*>) -> Unit,
    onHide: () -> Unit,
) {
    val appDetails by appDetails.collectAsStateWithLifecycle()

    SheetSection(title = title) {
        appsOutputs.forEach { appOutputs ->
            val defaultOutput = appOutputs.outputs.firstOrNull { it.isEnabled() } ?: return@forEach
            SheetListItem(
                headlineText = appDetails[appOutputs.packageName]?.label.orEmpty(),
                modifier = Modifier.testTag("geoSharePointOpenSheetItem_${defaultOutput.id}"),
                enabled = defaultOutput.isEnabled(),
                onClick = {
                    onHide()
                    onExecute(defaultOutput)
                },
                icon = appDetails[appOutputs.packageName]?.icon?.let { DrawableIconDescriptor(it) }
                    ?: PlaceholderIconDescriptor,
            )
        }
    }
}

@Composable
private fun ResultSheetSourceContent(
    appDetailsForSource: AppDetails,
    appsOutputs: List<AppOutputs<Output<String>>>,
    copyOutput: Output<String>,
    onHide: () -> Unit,
    onExecute: (output: Output<*>) -> Unit,
) {
    SheetSection(title = stringResource(R.string.conversion_succeeded_skip)) {
        OneLineSheetListItem(
            headlineText = copyOutput.getDescription().orEmpty(),
            onClick = {
                onHide()
                onExecute(copyOutput)
            },
            icon = ResourceIconDescriptor(R.drawable.content_copy_24px),
        )
    }
    if (appsOutputs.isNotEmpty()) {
        SheetSection(title = stringResource(R.string.main_source_open), first = false) {
            appsOutputs
                .sortedBy { appOutputs -> appDetailsForSource[appOutputs.packageName]?.label }
                .forEach { appOutputs ->
                    val defaultOutput = appOutputs.outputs.firstOrNull { it.isEnabled() } ?: return@forEach
                    key(defaultOutput.id) {
                        SheetListItem(
                            headlineText = appDetailsForSource[appOutputs.packageName]?.label.orEmpty(),
                            modifier = Modifier.testTag("geoShareResultSheetItem_${defaultOutput.id}"),
                            onClick = {
                                onHide()
                                onExecute(defaultOutput)
                            },
                            icon = defaultOutput.getLargeIcon(appDetailsForSource) ?: PlaceholderIconDescriptor,
                        )
                    }
                }
        }
    }
}

// Previews

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun CopyPointPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val point = WGS84Point(NaivePoint.example)
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.PointCopy(
                        point = point,
                        pointIndex = 0,
                        pointCount = 2,
                        outputs = outputRepository.getPointCopyOutputs(point, defaultFakeLinks),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DarkCopyPointPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val point = WGS84Point(NaivePoint.example)
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.PointCopy(
                        point = point,
                        pointIndex = 0,
                        pointCount = 2,
                        outputs = outputRepository.getPointCopyOutputs(point, defaultFakeLinks),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun OpenPointPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val activities = fakeActivities.filter {
                it.packageName in setOf(
                    PackageNames.COMAPS_FDROID,
                    PackageNames.CONVERSATIONS,
                    PackageNames.OSMAND_PLUS,
                )
            }
            val point = WGS84Point(NaivePoint.example)
            ResultSheet(
                appDetails = MutableStateFlow(getFakeAppDetails(context)),
                state = MutableStateFlow(
                    ResultSheetState.PointOpen(
                        point = point,
                        pointIndex = 2,
                        pointCount = 3,
                        appsOutputs = outputRepository.getPointOpenOutputs(point, activities, emptySet())
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun OpenPointLoadingPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val activities = fakeActivities.filter {
                it.packageName in setOf(
                    PackageNames.COMAPS_FDROID,
                    PackageNames.CONVERSATIONS,
                    PackageNames.OSMAND_PLUS,
                )
            }
            val point = WGS84Point(NaivePoint.example)
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.PointOpen(
                        point = point,
                        pointIndex = 2,
                        pointCount = 3,
                        appsOutputs = outputRepository.getPointOpenOutputs(point, activities, emptySet()),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun SavePointPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val point = WGS84Point(NaivePoint.example)
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.PointSave(
                        point = point,
                        pointIndex = 2,
                        pointCount = 3,
                        outputs = outputRepository.getPointSaveOutputs(point),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun SavePointsPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val points = persistentListOf(
                WGS84Point(NaivePoint.genRandomPoint()),
                WGS84Point(NaivePoint.genRandomPoint()),
                WGS84Point(NaivePoint.example),
            )
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.PointsSave(
                        points = points,
                        outputs = outputRepository.getPointsSaveOutputs(points),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun SharePointsPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val points = persistentListOf(
                WGS84Point(NaivePoint.genRandomPoint()),
                WGS84Point(NaivePoint.genRandomPoint()),
                WGS84Point(NaivePoint.example),
            )
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.PointsShare(
                        points = points,
                        outputs = outputRepository.getPointsShareOutputs(points),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun ShareSourcePreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val source = "https://maps.app.goo.gl/TmbeHMiLEfTBws9EA"
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.SourceShare(
                        source = source,
                        appDetailsForSource = getFakeAppDetails(context),
                        appsOutputs = listOf(
                            AppOutputs(
                                packageName = PackageNames.OSMAND_PLUS,
                                outputs = listOf(
                                    OpenUnknownUriOutput(
                                        source,
                                        UriActivity(packageName = PackageNames.OSMAND_PLUS, uriScheme = UriScheme.GEO),
                                    ),
                                ),
                            ),
                            AppOutputs(
                                packageName = PackageNames.CONVERSATIONS,
                                outputs = listOf(
                                    SendStringOutput(
                                        source,
                                        TextActivity(
                                            packageName = PackageNames.CONVERSATIONS,
                                            mimeType = MimeType.TEXT_PLAIN,
                                        ),
                                    ),
                                ),
                            ),
                        ),
                        copyOutput = outputRepository.getSourceCopyOutput(source),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun ShareSourceLoadingPreview() {
    AppTheme {
        @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold {
            val context = LocalContext.current
            val geometries = Geometries(context)
            val coordinateConverter = CoordinateConverter(geometries)
            val log = DefaultLog
            val uriQuote = DefaultUriQuote
            val outputRepository = OutputRepository(
                coordinateConverter = coordinateConverter,
                log = log,
                uriQuote = uriQuote,
            )
            val source = "https://maps.app.goo.gl/TmbeHMiLEfTBws9EA"
            ResultSheet(
                appDetails = MutableStateFlow(emptyMap()),
                state = MutableStateFlow(
                    ResultSheetState.SourceShare(
                        source = source,
                        appDetailsForSource = emptyMap(),
                        appsOutputs = listOf(
                            AppOutputs(
                                packageName = PackageNames.OSMAND_PLUS,
                                outputs = listOf(
                                    OpenUnknownUriOutput(
                                        source,
                                        UriActivity(packageName = PackageNames.OSMAND_PLUS, uriScheme = UriScheme.GEO),
                                    ),
                                ),
                            ),
                            AppOutputs(
                                packageName = PackageNames.CONVERSATIONS,
                                outputs = listOf(
                                    SendStringOutput(
                                        source,
                                        TextActivity(
                                            packageName = PackageNames.CONVERSATIONS,
                                            mimeType = MimeType.TEXT_PLAIN,
                                        ),
                                    ),
                                ),
                            ),
                        ),
                        copyOutput = outputRepository.getSourceCopyOutput(source),
                    )
                ),
                initialSheetValue = SheetValue.Expanded,
                onDismissRequest = {},
                onExecute = {},
            )
        }
    }
}
