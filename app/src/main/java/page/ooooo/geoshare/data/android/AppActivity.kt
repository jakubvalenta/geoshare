package page.ooooo.geoshare.data.android

enum class AppCategory {
    MAP,
    MESSAGING,
}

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
    TEXT_PLAIN("text/plain"),
}

sealed interface AppActivity {
    val packageName: String
    val appCategory: AppCategory
}

data class FileActivity(
    override val packageName: String,
    val fileType: FileType,
    override val appCategory: AppCategory = AppCategory.MAP,
) : AppActivity

data class IgoActivity(
    override val packageName: String,
    override val appCategory: AppCategory = AppCategory.MAP,
) : AppActivity

data class TextActivity(
    override val packageName: String,
    val mimeType: MimeType,
    override val appCategory: AppCategory = AppCategory.MAP,
) : AppActivity

data class UriActivity(
    override val packageName: String,
    val uriScheme: UriScheme,
    override val appCategory: AppCategory = AppCategory.MAP,
) : AppActivity

fun Iterable<AppActivity>.getPackageNames(): Set<String> =
    map { it.packageName }.toSet()

fun Iterable<AppActivity>.sorted(): List<AppActivity> =
    sortedWith(
        compareBy<AppActivity> { activity ->
            when (activity) {
                is FileActivity -> 3
                is IgoActivity -> 0
                is TextActivity -> 2
                is UriActivity -> 1
            }
        }
            .thenBy { activity ->
                when (activity) {
                    is FileActivity -> when (activity.fileType) {
                        FileType.GPX -> 0
                        FileType.GPX_ONE_POINT -> 1
                    }

                    is IgoActivity -> null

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
