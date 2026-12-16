package page.ooooo.geoshare.data.android

import android.content.Context
import android.content.Intent
import page.ooooo.geoshare.data.log.Log
import java.io.File

enum class FileType {
    GPX,
    GPX_ONE_POINT,
}

enum class UriScheme {
    CARTES_IGN,
    GEO,
    GOOGLE_NAVIGATION,
    GOOGLE_STREET_VIEW,
    MAGIC_EARTH,
    UNKNOWN,
}

enum class MimeType(val value: String) {
    IGO_ADDRESS("vnd.navngo.igo.item/address"),
    TEXT_PLAIN("text/plain"),
}

sealed interface AppActivity {
    val packageName: String
}

data class ExplicitIntentActivity(override val packageName: String, val action: String, val mimeType: MimeType) : AppActivity {
    fun launch(context: Context, intent: Intent): Boolean =
        context.startActivityOrFalse(intent)
}

data class FileActivity(override val packageName: String, val fileType: FileType) : AppActivity {
    fun launch(context: Context, file: File, log: Log): Boolean =
        context.openFileInApp(file, packageName, log)
}

data class TextActivity(
    override val packageName: String,
    val mimeType: MimeType,
    val isMessagingApp: Boolean = false,
) : AppActivity {
    fun launch(context: Context, text: String): Boolean =
        context.sendTextViaApp(text, packageName, mimeType)
}

data class UriActivity(override val packageName: String, val uriScheme: UriScheme) : AppActivity {
    fun launch(context: Context, uriString: String): Boolean =
        context.openUriInApp(uriString, packageName)
}

fun AppActivity.isMessagingApp(): Boolean =
    (this as? TextActivity)?.isMessagingApp == true

fun Iterable<AppActivity>.getPackageNames(): Set<String> =
    map { it.packageName }.toSet()

fun Iterable<AppActivity>.sorted(): List<AppActivity> =
    sortedWith(
        compareBy<AppActivity> { activity ->
            when (activity) {
                is ExplicitIntentActivity -> 0
                is FileActivity -> 3
                is TextActivity -> 2
                is UriActivity -> 1
            }
        }
            .thenBy { activity ->
                when (activity) {
                    is ExplicitIntentActivity -> null

                    is FileActivity -> when (activity.fileType) {
                        FileType.GPX -> 0
                        FileType.GPX_ONE_POINT -> 1
                    }

                    is TextActivity -> null

                    is UriActivity -> when (activity.uriScheme) {
                        UriScheme.CARTES_IGN -> 1
                        UriScheme.GEO -> 0
                        UriScheme.GOOGLE_NAVIGATION -> 3
                        UriScheme.GOOGLE_STREET_VIEW -> 4
                        UriScheme.MAGIC_EARTH -> 2
                        UriScheme.UNKNOWN -> null
                    }
                }
            }
    )
