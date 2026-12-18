package page.ooooo.geoshare.data.outputs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.core.content.getSystemService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.android.FileActivity
import page.ooooo.geoshare.data.android.UriActivity
import page.ooooo.geoshare.data.android.openFileInApp
import page.ooooo.geoshare.data.android.openFileWithChooser
import page.ooooo.geoshare.data.android.openUriInApp
import page.ooooo.geoshare.data.android.openUriWithChooser
import page.ooooo.geoshare.data.android.writeToContentProvider
import page.ooooo.geoshare.data.geo.Point
import page.ooooo.geoshare.data.geo.Points
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.uri.UriQuote
import java.io.File

sealed interface CopyPointTextOutput : PointOutput.WithoutLocation {
    val uriQuote: UriQuote

    fun getText(value: Point): String? = null

    override fun isEnabled(value: Point) =
        !getText(value).isNullOrEmpty()

    override suspend fun execute(value: Point, context: Context) =
        getText(value)?.let { text ->
            context.getSystemService<ClipboardManager>()
                ?.setPrimaryClip(ClipData.newPlainText(null, text))
                ?.let { true }
        }
            .toActionResult()

    override fun getDescription(value: Point) =
        getText(value)
}

sealed interface OpenPointUriOutput : PointOutput.WithoutLocation, Output.HasActivity<UriActivity> {
    override val activity: UriActivity

    fun getUriString(value: Point): String? = null

    override suspend fun execute(value: Point, context: Context) =
        getUriString(value)
            ?.let { uriString -> context.openUriInApp(uriString, activity.packageName) }
            .toActionResult(openedApp = true)

    override fun getIcon(appDetails: AppDetails) =
        appDetails[activity.packageName]?.let { DrawableIconDescriptor(it.icon) }
}

sealed interface OpenPointsFileOutput : Output.HasActivity<FileActivity>, PointsOutput.WithoutLocation {
    override val activity: FileActivity
    val log: Log

    fun write(value: Points, writer: Appendable)

    override suspend fun execute(value: Points, context: Context) =
        File(context.filesDir, "points")
            .deleteAllAndWriteFile("${System.currentTimeMillis()}.gpx") {
                write(value, this)
            }
            ?.let { file -> context.openFileInApp(file, activity.packageName, log) }
            .toActionResult(openedApp = true)
}

sealed interface SavePointFileOutput : PointOutput.WithFile {
    fun write(value: Point, writer: Appendable)

    override suspend fun execute(uri: Uri, value: Point, context: Context) = withContext(Dispatchers.IO) {
        context.writeToContentProvider(uri) {
            write(value, this)
        }
            .toActionResult()
    }
}

sealed interface SavePointsFileOutput : PointsOutput.WithFile {
    fun write(value: Points, writer: Appendable)

    override suspend fun execute(uri: Uri, value: Points, context: Context) = withContext(Dispatchers.IO) {
        context.writeToContentProvider(uri) {
            write(value, this)
        }
            .toActionResult()
    }
}

sealed interface SharePointUriOutput : PointOutput.WithoutLocation {
    fun getUriString(value: Point): String? = null

    override suspend fun execute(value: Point, context: Context) =
        getUriString(value)
            ?.let { uriString -> context.openUriWithChooser(uriString) }
            .toActionResult(openedApp = true)
}

sealed interface SharePointsFileOutput : PointsOutput.WithoutLocation {
    fun write(value: Points, writer: Appendable)

    override suspend fun execute(value: Points, context: Context) =
        File(context.filesDir, "points")
            .deleteAllAndWriteFile("${System.currentTimeMillis()}.gpx") {
                write(value, this)
            }
            ?.let { file -> context.openFileWithChooser(file) }
            .toActionResult(openedApp = true)
}
