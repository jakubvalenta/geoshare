package page.ooooo.geoshare.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.AppOutputs
import page.ooooo.geoshare.data.AppRepository
import page.ooooo.geoshare.data.AppsOutputs
import page.ooooo.geoshare.data.InputRepository
import page.ooooo.geoshare.data.LinkOutputs
import page.ooooo.geoshare.data.LinkRepository
import page.ooooo.geoshare.data.OutputRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.getUriString
import page.ooooo.geoshare.data.extensions.zipWithNextLastNull
import page.ooooo.geoshare.data.geo.CoordinateConverter
import page.ooooo.geoshare.data.geo.NaivePoint
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.geo.WGS84Point
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.outputs.Output
import page.ooooo.geoshare.data.outputs.OutputResult
import page.ooooo.geoshare.data.preferences.FinishPreference
import page.ooooo.geoshare.data.preferences.shouldAppFinish
import page.ooooo.geoshare.data.state.ActivityOutputReady
import page.ooooo.geoshare.data.state.AppFinishRequested
import page.ooooo.geoshare.data.state.AutomationRequested
import page.ooooo.geoshare.data.state.BasicOutputReady
import page.ooooo.geoshare.data.state.ConversionFailed
import page.ooooo.geoshare.data.state.ConversionState
import page.ooooo.geoshare.data.state.ConversionStateContext
import page.ooooo.geoshare.data.state.ConversionSucceeded
import page.ooooo.geoshare.data.state.ExtendedStateLog
import page.ooooo.geoshare.data.state.ExtendedStateLogItem
import page.ooooo.geoshare.data.state.FileOutputReady
import page.ooooo.geoshare.data.state.FileUriRequested
import page.ooooo.geoshare.data.state.LocationActivityOutputReady
import page.ooooo.geoshare.data.state.LocationPermissionReceived
import page.ooooo.geoshare.data.state.LocationRationaleConfirmed
import page.ooooo.geoshare.data.state.LocationRationaleShown
import page.ooooo.geoshare.data.state.LocationReceived
import page.ooooo.geoshare.data.state.ManualConversionState
import page.ooooo.geoshare.data.state.ManualOutputState
import page.ooooo.geoshare.data.state.OutputCompleted
import page.ooooo.geoshare.data.state.OutputException
import page.ooooo.geoshare.data.state.OutputMessage
import page.ooooo.geoshare.data.state.OutputReady
import page.ooooo.geoshare.data.state.OutputState
import page.ooooo.geoshare.data.state.OutputStateContext
import page.ooooo.geoshare.data.state.SourceReceived
import page.ooooo.geoshare.data.state.StateLog
import page.ooooo.geoshare.data.state.append
import page.ooooo.geoshare.data.state.transitionRecursively
import javax.inject.Inject
import kotlin.time.ComparableTimeMark

data class ResultAppsState(
    val appsOutputs: AppsOutputs = AppsOutputs(),
    val shareOutputs: List<Output<*>>? = null,
)

data class ResultCoordinatesState(
    val chipsOutputs: List<Output<Point>> = emptyList(),
)

data class ResultLinksState(
    val linksOutputs: List<LinkOutputs> = emptyList(),
)

data class ResultPointsState(
    val chipsOutputs: List<Output<Points>> = emptyList(),
)

sealed interface ResultSheetState {
    class PointCopy(
        val point: Point,
        val pointIndex: Int,
        val pointCount: Int,
        val outputs: List<Output<Point>>,
    ) : ResultSheetState

    class PointOpen(
        val point: Point,
        val pointIndex: Int,
        val pointCount: Int,
        val appsOutputs: List<AppOutputs<Output<*>>>,
    ) : ResultSheetState

    class PointSave(
        val point: Point,
        val pointIndex: Int,
        val pointCount: Int,
        val outputs: List<Output<Point>>,
    ) : ResultSheetState

    class PointsSave(
        val points: Points,
        val outputs: List<Output<Points>>,
    ) : ResultSheetState

    class PointsShare(
        val points: Points,
        val outputs: List<Output<Points>>,
    ) : ResultSheetState

    class SourceShare(
        val source: String,
        val appDetailsForSource: AppDetails,
        val appsOutputs: List<AppOutputs<Output<String>>>,
        val copyOutput: Output<String>,
    ) : ResultSheetState
}

@OptIn(SavedStateHandleSaveableApi::class)
@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val outputStateContext: OutputStateContext,
    private val appRepository: AppRepository,
    private val conversionStateContext: ConversionStateContext,
    private val inputRepository: InputRepository,
    private val linkRepository: LinkRepository,
    private val log: Log,
    private val outputRepository: OutputRepository,
    private val userPreferenceRepository: UserPreferenceRepository,
    savedStateHandle: SavedStateHandle,
    val coordinateConverter: CoordinateConverter,
) : ViewModel() {

    // Source

    val source = savedStateHandle.saveable(key = "source", saver = TextFieldState.Saver) { TextFieldState() }

    private val _sourceComesFromIntent = savedStateHandle.getMutableStateFlow("sourceComesFromIntent", false)
    val sourceComesFromIntent: StateFlow<Boolean> = _sourceComesFromIntent.asStateFlow()

    private val _sourceFlow: MutableSharedFlow<String> = MutableSharedFlow(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST, // Make sure slow subscribers of the flow get the latest value
    )

    /**
     * Flow that emits everytime a new conversion starts. Even when the source is the same as the previously converted
     * one.
     */
    val receivedSource: SharedFlow<String> = _sourceFlow.asSharedFlow()

    fun setSource(newSource: String) {
        source.setTextAndPlaceCursorAtEnd(newSource)
    }

    fun setRandomSource() {
        inputRepository.genRandomSource(
            WGS84Point(
                NaivePoint.genRandomPoint(
                    name = context.resources.getString(R.string.intro_how_to_share_google_maps_screenshot_place)
                )
            )
        )?.let { newSource -> setSource(newSource) }
    }

    // Conversion

    private var _conversionState: MutableStateFlow<ConversionState> = MutableStateFlow(ConversionState.Initial)
    val conversionState: StateFlow<ConversionState> = _conversionState.asStateFlow()
    private var conversionJob: Job? = null
    private val conversionExceptionHandler = CoroutineExceptionHandler { _, tr ->
        log.e(TAG, "Exception when transitioning conversion state", tr)
        val newState = ConversionFailed(
            source.text.toString(),
            conversionStateContext.resources.getString(R.string.conversion_failed_reason_exception),
            stackTrace = tr.stackTraceToString(),
        )
        _conversionState.value = newState
        _conversionStateLog.append(newState)
    }

    private fun transitionConversion(clearLog: Boolean = false, newState: (suspend () -> ConversionState)) {
        conversionJob?.cancel()
        conversionJob = viewModelScope.launch(conversionExceptionHandler) {
            val newState = newState()
            _conversionState.value = newState
            log.d(TAG, "Set conversion state to $newState")
            _conversionStateLog.append(newState, clear = clearLog)
            newState.transitionRecursively(conversionStateContext) { newState ->
                _conversionState.value = newState as ConversionState
                log.d(TAG, "Transitioned conversion state to $newState")
                _conversionStateLog.append(newState)
            }
        }
    }

    fun start(sourceComesFromIntent: Boolean) {
        val newSource = source.text.toString()
        _sourceComesFromIntent.value = sourceComesFromIntent
        _sourceFlow.tryEmit(newSource)
        transitionConversion(clearLog = true) { SourceReceived(newSource) }
    }

    fun grantConversion(doNotAsk: Boolean) {
        (_conversionState.value as? ManualConversionState.HasPermission)?.apply {
            transitionConversion { grant(conversionStateContext, doNotAsk) }
        }
    }

    fun denyConversion(doNotAsk: Boolean) {
        (_conversionState.value as? ManualConversionState.HasPermission)?.apply {
            transitionConversion { deny(conversionStateContext, doNotAsk) }
        }
    }

    fun cancelConversion() {
        conversionJob?.cancel()
    }

    fun reset() {
        transitionConversion(clearLog = true) { ConversionState.Initial }
    }

    fun retry() {
        (_conversionState.value as? ConversionState.HasSource)?.apply {
            transitionConversion { SourceReceived(source) }
        }
    }

    // Conversion state log

    private var _conversionStateLog: MutableStateFlow<StateLog<ConversionState>> = MutableStateFlow(emptyList())
    private val conversionStateLog: StateFlow<StateLog<ConversionState>> = _conversionStateLog.asStateFlow()
    val extendedConversionStateLog: StateFlow<ExtendedStateLog<ConversionState.HasDescription>> = _conversionStateLog
        .map { it.toExtendedLog() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val conversionStart: StateFlow<ComparableTimeMark?> = conversionStateLog
        .map { it.firstOrNull()?.start }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Output

    private var _outputState: MutableStateFlow<OutputState> = MutableStateFlow(OutputState.Initial)
    val manualOutputState: StateFlow<ManualOutputState> = _outputState
        .filterIsInstance<ManualOutputState>()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), OutputState.Initial)
    private var outputJob: Job? = null
    private val outputExceptionHandler = CoroutineExceptionHandler { _, tr ->
        log.e(TAG, "Exception when transitioning output state", tr)
        val newState = OutputException(
            text = conversionStateContext.resources.getString(R.string.conversion_failed_reason_exception),
        )
        _outputState.value = newState
    }

    private fun transitionOutput(newState: (suspend () -> OutputState)) {
        outputJob?.cancel()
        outputJob = viewModelScope.launch(outputExceptionHandler) {
            val newState = newState()
            _outputState.value = newState
            log.d(TAG, "Set output state to $newState")
            newState.transitionRecursively(outputStateContext) { newState ->
                log.d(TAG, "Transitioned output state to $newState")
                _outputState.value = newState as OutputState
            }
        }
    }

    init {
        // Start automation when conversion succeeds
        _conversionState
            .filterIsInstance<ConversionSucceeded>()
            .onEach { conversionState ->
                transitionOutput { AutomationRequested(conversionState.points) }
            }
            .launchIn(viewModelScope)
    }

    init {
        // Finish activity when output completes and conversion is not in progress
        _outputState
            .filterIsInstance<OutputCompleted>()
            .onEach { outputState ->
                if (_conversionState.value is ConversionState.HasResult) {
                    val finish = userPreferenceRepository.values.map { it.finish }.firstOrNull()
                        ?: FinishPreference.default
                    if (finish.shouldAppFinish(outputState.result)) {
                        transitionOutput { AppFinishRequested }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    // Any output

    fun startOutput(output: Output<*>) {
        transitionOutput { OutputReady(output, isAutomation = false) }
    }

    fun grantOutput(doNotAsk: Boolean) {
        (_outputState.value as? ManualOutputState.HasPermission)?.apply {
            transitionOutput { grant(outputStateContext, doNotAsk) }
        }
    }

    fun denyOutput(doNotAsk: Boolean) {
        (_outputState.value as? ManualOutputState.HasPermission)?.apply {
            transitionOutput { deny(outputStateContext, doNotAsk) }
        }
    }

    fun cancelOutput() {
        outputJob?.cancel()
    }

    // Activity output

    /**
     * Provide activity [context] from the UI to the output, because the application context available in ViewModel
     * cannot be used to start another activity in the same task.
     */
    fun executeActivityOutput(context: Context) {
        (_outputState.value as? ActivityOutputReady)?.apply {
            transitionOutput { execute(context) }
        }
    }

    // Basic output

    /**
     * See [executeActivityOutput]
     */
    fun executeBasicOutput(context: Context) {
        (_outputState.value as? BasicOutputReady)?.apply {
            transitionOutput { execute(context) }
        }
    }

    // File output

    fun receiveFileUri(uri: Uri) {
        (_outputState.value as? FileUriRequested)?.apply {
            transitionOutput { FileOutputReady(output, isAutomation, uri) }
        }
    }

    /**
     * See [executeActivityOutput]
     */
    fun executeFileOutput(context: Context) {
        (_outputState.value as? FileOutputReady)?.apply {
            transitionOutput { execute(context) }
        }
    }

    fun cancelFileUriRequest() {
        (_outputState.value as? FileUriRequested)?.apply {
            transitionOutput { OutputCompleted(output, OutputResult.FAILED, isAutomation) }
        }
    }

    // Location output

    fun showLocationRationale(output: LocationActivityOutput<*>, isAutomation: Boolean) {
        transitionOutput { LocationRationaleShown(output, isAutomation) }
    }

    fun skipLocationRationale(output: LocationActivityOutput<*>, isAutomation: Boolean) {
        transitionOutput { LocationPermissionReceived(output, isAutomation) }
    }

    fun receiveLocationPermission() {
        (_outputState.value as? LocationRationaleConfirmed)?.apply {
            transitionOutput { LocationPermissionReceived(output, isAutomation) }
        }
    }

    fun receiveLocation(output: LocationActivityOutput<*>, isAutomation: Boolean, location: Point?) {
        transitionOutput { LocationReceived(output, isAutomation, location) }
    }

    /**
     * See [executeActivityOutput]
     */
    fun executeLocationActivityOutput(context: Context) {
        (_outputState.value as? LocationActivityOutputReady)?.apply {
            transitionOutput { execute(context) }
        }
    }

    fun cancelLocationFinding() {
        (_outputState.value as? LocationPermissionReceived)?.apply {
            transitionOutput { OutputCompleted(output, OutputResult.FAILED, isAutomation) }
        }
    }

    // Output message

    private val _outputMessage: MutableStateFlow<OutputMessage?> = MutableStateFlow(null)
    val outputMessage: StateFlow<OutputMessage?> = _outputMessage.asStateFlow()

    init {
        // Show output message
        _outputState
            .onEach { outputState ->
                _outputMessage.value = (outputState as? OutputState.HasMessage)?.getMessage(outputStateContext)
            }
            .launchIn(viewModelScope)
    }

    fun dismissOutputMessage() {
        _outputMessage.value = null
    }

    // Result

    private val points: Flow<Points> = conversionState
        .filterIsInstance<ConversionState.HasResult>()
        .map { conversionState -> conversionState.points }
        .distinctUntilChanged()
    private val lastPoint: Flow<Point> = points
        .mapNotNull { points -> points.lastOrNull() }

    val appDetails: StateFlow<AppDetails> =
        appRepository.appDetails
            .filterNotNull()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyMap(),
            )

    val resultAppsState: StateFlow<ResultAppsState> =
        combine(
            conversionState
                .filterIsInstance<ConversionState.HasSource>()
                .map { conversionState -> conversionState.source }
                .distinctUntilChanged(),
            points
                .mapNotNull { points ->
                    val lastPoint = points.lastOrNull()
                    if (lastPoint != null) {
                        lastPoint to points
                    } else {
                        null
                    }
                }
                .distinctUntilChanged(),
            appRepository.activities
                .filterNotNull(),
            userPreferenceRepository.values
                .map { it.hiddenApps }
                .distinctUntilChanged()
        ) { source, (point, points), activities, hiddenApps ->
            ResultAppsState(
                appsOutputs = outputRepository.getAppsOutputs(point, points, source, activities, hiddenApps),
                shareOutputs = outputRepository.getShareOutputs(point, points),
            )
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                ResultAppsState(),
            )

    val resultCoordinatesState: StateFlow<ResultCoordinatesState> =
        combine(
            lastPoint,
            linkRepository.all,
        ) { point, links ->
            ResultCoordinatesState(chipsOutputs = outputRepository.getPointChipsOutputs(point, links))
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                ResultCoordinatesState(),
            )

    val resultPointsState: StateFlow<ResultPointsState> =
        points
            .map { points ->
                ResultPointsState(chipsOutputs = outputRepository.getPointsChipsOutputs(points))
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                ResultPointsState(),
            )

    val resultLinksState: StateFlow<ResultLinksState> =
        combine(
            lastPoint,
            linkRepository.all,
        ) { point, links ->
            ResultLinksState(outputRepository.getLinksOutputs(point, links))
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                ResultLinksState(),
            )

    private var resultSheetJob: Job? = null

    private val _resultSheetState: MutableStateFlow<ResultSheetState?> = MutableStateFlow(null)
    val resultSheetState: StateFlow<ResultSheetState?> = _resultSheetState.asStateFlow()

    fun copyPoint(point: Point, pointCount: Int, pointIndex: Int) {
        cancelOutput()
        resultSheetJob?.cancel()
        resultSheetJob = viewModelScope.launch {
            val links = linkRepository.all.firstOrNull() ?: emptyList()
            _resultSheetState.value = ResultSheetState.PointCopy(
                point = point,
                pointIndex = pointIndex,
                pointCount = pointCount,
                outputs = outputRepository.getPointCopyOutputs(point, links),
            )
        }
    }

    fun openPoint(point: Point, pointCount: Int, pointIndex: Int) {
        cancelOutput()
        resultSheetJob?.cancel()
        resultSheetJob = viewModelScope.launch {
            val activities = appRepository.activities.filterNotNull().firstOrNull() ?: emptyList()
            val hiddenApps = userPreferenceRepository.values.map { it.hiddenApps }.firstOrNull() ?: emptySet()
            _resultSheetState.value = ResultSheetState.PointOpen(
                point = point,
                pointIndex = pointIndex,
                pointCount = pointCount,
                appsOutputs = outputRepository.getPointOpenOutputs(point, activities, hiddenApps),
            )
        }
    }

    fun savePoint(point: Point, pointCount: Int, pointIndex: Int) {
        cancelOutput()
        resultSheetJob?.cancel()
        resultSheetJob = viewModelScope.launch {
            _resultSheetState.value = ResultSheetState.PointSave(
                point = point,
                pointIndex = pointIndex,
                pointCount = pointCount,
                outputs = outputRepository.getPointSaveOutputs(point),
            )
        }
    }

    fun savePoints(points: Points) {
        cancelOutput()
        resultSheetJob?.cancel()
        resultSheetJob = viewModelScope.launch {
            _resultSheetState.value = ResultSheetState.PointsSave(
                points = points,
                outputs = outputRepository.getPointsSaveOutputs(points),
            )
        }
    }

    fun sharePoints(points: Points) {
        cancelOutput()
        resultSheetJob?.cancel()
        resultSheetJob = viewModelScope.launch {
            _resultSheetState.value = ResultSheetState.PointsShare(
                points = points,
                outputs = outputRepository.getPointsShareOutputs(points),
            )
        }
    }

    fun shareSource(source: String) {
        // Notice that sharing source does not cancel output
        resultSheetJob?.cancel()
        resultSheetJob = viewModelScope.launch {
            // First load only activities and outputs
            val activitiesForUri = appRepository.queryActivitiesForUri(source)
            val appsOutputs = outputRepository.getSourceAppsOutputs(source, activitiesForUri)
            _resultSheetState.value = ResultSheetState.SourceShare(
                source = source,
                appDetailsForSource = emptyMap(),
                appsOutputs = appsOutputs,
                copyOutput = outputRepository.getSourceCopyOutput(source),
            )
            // Then load app details
            val appDetailsForSource = appRepository.queryAppDetails(activitiesForUri)
            _resultSheetState.value = ResultSheetState.SourceShare(
                source = source,
                appDetailsForSource = appDetailsForSource,
                appsOutputs = appsOutputs,
                copyOutput = outputRepository.getSourceCopyOutput(source),
            )
        }
    }

    fun hideSheet() {
        resultSheetJob?.cancel()
        _resultSheetState.value = null
    }

    // Lifecycle

    fun consumeIntent(intent: Intent) {
        val newSource = intent.getUriString()
        intent.action = null // Consume
        if (newSource != null) {
            setSource(newSource)
            start(true)
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}

fun StateLog<ConversionState>.toExtendedLog(): ExtendedStateLog<ConversionState.HasDescription> =
    zipWithNextLastNull { logItem, nextLogItem ->
        if (logItem.state is ConversionState.HasDescription) {
            if (nextLogItem != null) {
                ExtendedStateLogItem.Finished<ConversionState.HasDescription>(
                    id = logItem.id,
                    state = logItem.state,
                    start = logItem.start,
                    end = nextLogItem.start,
                    succeeded = when (nextLogItem.state) {
                        is ConversionState.HasError -> false
                        is ConversionState.HasAttempt if nextLogItem.state.lastAttempt != null -> false
                        else -> true
                    },
                )
            } else {
                ExtendedStateLogItem.Pending<ConversionState.HasDescription>(
                    id = logItem.id,
                    state = logItem.state,
                    start = logItem.start,
                )
            }
        } else {
            null
        }
    }
        .filterNotNull()
