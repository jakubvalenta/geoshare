package page.ooooo.geoshare.ui

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.LineBreak
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.android.getLocation
import page.ooooo.geoshare.data.android.hasLocationPermission
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.outputs.LocationActivityOutput
import page.ooooo.geoshare.data.state.ActivityOutputReady
import page.ooooo.geoshare.data.state.AppFinishRequested
import page.ooooo.geoshare.data.state.BasicOutputReady
import page.ooooo.geoshare.data.state.FileOutputReady
import page.ooooo.geoshare.data.state.FileUriRequested
import page.ooooo.geoshare.data.state.LocationActivityOutputReady
import page.ooooo.geoshare.data.state.LocationPermissionReceived
import page.ooooo.geoshare.data.state.LocationRationaleConfirmed
import page.ooooo.geoshare.data.state.LocationRationaleRequested
import page.ooooo.geoshare.data.state.LocationRationaleShown
import page.ooooo.geoshare.data.state.ManualOutputState
import page.ooooo.geoshare.data.state.OutputCompleted
import page.ooooo.geoshare.data.state.OutputException
import page.ooooo.geoshare.data.state.OutputState
import page.ooooo.geoshare.ui.components.ConfirmationDialog

@Composable
fun MainOutputLauncher(
    mainViewModel: MainViewModel,
    onFinish: () -> Unit,
) {
    MainOutputLauncher(
        manualOutputState = mainViewModel.manualOutputState,
        onCancelFileUriRequest = mainViewModel::cancelFileUriRequest,
        onCancelLocationFinding = mainViewModel::cancelLocationFinding,
        onDenyOutput = mainViewModel::denyOutput,
        onExecuteActivityOutput = mainViewModel::executeActivityOutput,
        onExecuteBasicOutput = mainViewModel::executeBasicOutput,
        onExecuteFileOutput = mainViewModel::executeFileOutput,
        onExecuteLocationActivityOutput = mainViewModel::executeLocationActivityOutput,
        onFinish = onFinish,
        onGrantOutput = mainViewModel::grantOutput,
        onReceiveFileUri = mainViewModel::receiveFileUri,
        onReceiveLocation = mainViewModel::receiveLocation,
        onReceiveLocationPermission = mainViewModel::receiveLocationPermission,
        onShowLocationRationale = mainViewModel::showLocationRationale,
        onSkipLocationRationale = mainViewModel::skipLocationRationale,
    )
}

@Composable
private fun MainOutputLauncher(
    manualOutputState: StateFlow<ManualOutputState>,
    onCancelFileUriRequest: () -> Unit,
    onCancelLocationFinding: () -> Unit,
    onDenyOutput: (doNotAsk: Boolean) -> Unit,
    onExecuteActivityOutput: (context: Context) -> Unit,
    onExecuteBasicOutput: (context: Context) -> Unit,
    onExecuteFileOutput: (context: Context) -> Unit,
    onExecuteLocationActivityOutput: (context: Context) -> Unit,
    onFinish: () -> Unit,
    onGrantOutput: (doNotAsk: Boolean) -> Unit,
    onReceiveFileUri: (uri: Uri) -> Unit,
    onReceiveLocation: (output: LocationActivityOutput<*>, isAutomation: Boolean, location: Point?) -> Unit,
    onReceiveLocationPermission: () -> Unit,
    onShowLocationRationale: (output: LocationActivityOutput<*>, isAutomation: Boolean) -> Unit,
    onSkipLocationRationale: (output: LocationActivityOutput<*>, isAutomation: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val resources = LocalResources.current

    val outputState by manualOutputState.collectAsStateWithLifecycle()
    var locationJob by remember { mutableStateOf<Job?>(null) }
    val locationPermissionRequest =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            onReceiveLocationPermission()
        }
    val saveFileLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result.data?.data?.takeIf { result.resultCode == Activity.RESULT_OK }?.let { uri ->
                onReceiveFileUri(uri)
            } ?: onCancelFileUriRequest()
        }

    LaunchedEffect(outputState) {
        with(outputState) {
            when (this) {
                is OutputCompleted,
                is OutputException -> {
                    // Cancel location finding when the output completes or fails, which might be because the user
                    // canceled the output during the waiting delay
                    locationJob?.cancel()
                }

                is AppFinishRequested -> {
                    onFinish()
                }

                // Activity output

                is ActivityOutputReady -> {
                    onExecuteActivityOutput(context)
                }

                // Basic output

                is BasicOutputReady -> {
                    onExecuteBasicOutput(context)
                }

                // File output

                is FileUriRequested -> {
                    try {
                        saveFileLauncher.launch(
                            Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                                addCategory(Intent.CATEGORY_OPENABLE)
                                type = this@with.output.mimeType
                                putExtra(Intent.EXTRA_TITLE, this@with.output.getFilename(resources))
                            }
                        )
                    } catch (_: ActivityNotFoundException) {
                        onCancelFileUriRequest()
                    }
                }

                is FileOutputReady -> {
                    onExecuteFileOutput(context)
                }

                // Location output

                is LocationRationaleRequested -> {
                    if (context.hasLocationPermission()) {
                        onSkipLocationRationale(output, isAutomation)
                    } else {
                        onShowLocationRationale(output, isAutomation)
                    }
                }

                is LocationRationaleConfirmed -> {
                    locationPermissionRequest.launch(
                        arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION),
                    )
                }

                is LocationPermissionReceived -> {
                    locationJob?.cancel()
                    locationJob = coroutineScope.launch(Dispatchers.IO) {
                        val location = try {
                            context.getLocation()
                        } catch (_: CancellationException) {
                            onCancelLocationFinding()
                            return@launch
                        }
                        onReceiveLocation(output, isAutomation, location)
                    }
                }

                is LocationActivityOutputReady -> {
                    onExecuteLocationActivityOutput(context)
                }

                // Rest

                OutputState.Initial,
                is LocationRationaleShown,
                    -> {
                }
            }
        }
    }

    outputState.let { outputState ->
        if (outputState is LocationRationaleShown) {
            ConfirmationDialog(
                title = stringResource(R.string.conversion_succeeded_location_rationale_dialog_title),
                confirmText = stringResource(R.string.conversion_permission_common_grant),
                dismissText = stringResource(R.string.conversion_permission_common_deny),
                onConfirmation = { onGrantOutput(false) },
                onDismissRequest = { onDenyOutput(false) },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("geoShareLocationRationaleDialog"),
            ) {
                Text(
                    AnnotatedString.fromHtml(outputState.output.getPermissionText(resources)),
                    style = TextStyle(lineBreak = LineBreak.Paragraph),
                )
            }
        }
    }
}
