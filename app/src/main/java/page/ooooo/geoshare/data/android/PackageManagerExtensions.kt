package page.ooooo.geoshare.data.android

import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import page.ooooo.geoshare.BuildConfig

private const val TAG = "PackageManagerExtensions"

suspend fun PackageManager.queryActivities(
    allowedMessagingApps: Set<String> = setOf(
        PackageNames.CONVERSATIONS,
        PackageNames.SIGNAL,
        PackageNames.TELEGRAM,
        PackageNames.TELEGRAM_FORK,
        PackageNames.WHATSAPP,
    ),
    allowedTextReceiverApps: Set<String> = setOf(
        PackageNames.MINI_NA,
        PackageNames.MINI_ROW,
        PackageNames.MY_BMW_NA,
        PackageNames.MY_BMW_ROW,
    ),
): List<AppActivity> = withContext(Dispatchers.Default) {
    buildList {
        // geo: URI
        for (packageName in queryPackageNames(Intent(Intent.ACTION_VIEW, "geo:".toUri()))) {
            when (packageName) {
                // Replace geo: URIs with HTTPs URLs for Cartes IGN, because it doesn't support geo: URIs well
                PackageNames.CARTES_IGN -> add(UriActivity(packageName, UriScheme.CARTES_IGN))
                // Exclude geo: URIs from Magic Earth, because it doesn't support these URIs well
                PackageNames.MAGIC_EARTH -> {}
                else -> add(UriActivity(packageName, UriScheme.GEO))
            }
        }

        // google.navigation: URI
        for (packageName in queryPackageNames(Intent(Intent.ACTION_VIEW, "google.navigation:".toUri()))) {
            when (packageName) {
                // Exclude google.navigation: URIs from Magic Earth, because it doesn't support these URIs well
                PackageNames.MAGIC_EARTH -> {}
                else -> add(UriActivity(packageName, UriScheme.GOOGLE_NAVIGATION))
            }
        }

        // google.streetview: URI
        for (packageName in queryPackageNames(Intent(Intent.ACTION_VIEW, "google.streetview:".toUri()))) {
            add(UriActivity(packageName, UriScheme.GOOGLE_STREET_VIEW))
        }

        // Igo
        for (packageName in queryPackageNames(
            Intent("com.navngo.igo.javaclient.NAVIGATE_TO").apply {
                type = MimeType.IGO_ADDRESS.value
            },
        )) {
            add(ExplicitIntentActivity(packageName, "com.navngo.igo.javaclient.NAVIGATE_TO", MimeType.IGO_ADDRESS))
        }

        // Magic Earth URI
        for (packageName in queryPackageNames(Intent(Intent.ACTION_VIEW, "magicearth:".toUri()))) {
            add(UriActivity(packageName, UriScheme.MAGIC_EARTH))
        }

        // TomTom
        for (packageName in queryPackageNames(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType("content:".toUri(), "application/gpx+xml")
            },
        )) {
            if (packageName.startsWith(PackageNames.TOMTOM_PREFIX)) {
                add(FileActivity(packageName, FileType.GPX_ONE_POINT))
            } else {
                add(FileActivity(packageName, FileType.GPX))
            }
        }

        // Send plain text (e.g. messaging apps, MyBMW, Mini)
        for (packageName in queryPackageNames(
            Intent(Intent.ACTION_SEND).apply {
                type = MimeType.TEXT_PLAIN.value
            },
        )) {
            // Allow only selected apps, so that the app list is not flooded with apps no one will use
            when (packageName) {
                in allowedMessagingApps -> add(TextActivity(packageName, MimeType.TEXT_PLAIN, isMessagingApp = true))
                in allowedTextReceiverApps -> add(TextActivity(packageName, MimeType.TEXT_PLAIN))
            }
        }
    }
}

/**
 * Query package manager for activities that can open [uriString].
 */
fun PackageManager.queryActivitiesForUri(uriString: String): List<AppActivity> =
    uriString.toUri().let { uri ->
        // Use flag MATCH_ALL, so that all apps are returned, even if GeoShare is set to open the URI by default
        if (uri.scheme != null) {
            queryPackageNames(
                Intent(Intent.ACTION_VIEW, uri),
                flags = PackageManager.MATCH_ALL,
            )
                .map { packageName -> UriActivity(packageName, UriScheme.UNKNOWN) }
        } else {
            queryPackageNames(
                Intent(Intent.ACTION_SEND).apply {
                    type = MimeType.TEXT_PLAIN.value
                },
                flags = PackageManager.MATCH_ALL,
            )
                .map { packageName -> TextActivity(packageName, MimeType.TEXT_PLAIN) }
        }
    }

private fun PackageManager.queryAppDetails(packageName: String): AppDetail? {
    val applicationInfo = try {
        getApplicationInfo(packageName, 0)
    } catch (e: Exception) {
        Log.e(TAG, "Error when querying an app", e)
        return null
    }
    return try {
        AppDetail(
            packageName = packageName,
            label = applicationInfo.loadLabel(this).toString(),
            icon = applicationInfo.loadIcon(this),
        )
    } catch (e: Exception) {
        Log.e(TAG, "Error when loading info about an app", e)
        null
    }
}

/**
 * Query package manager for labels and icons of [packageNames].
 *
 * It is executed on a non-main thread, because it takes about 50ms and maybe that's too much.
 */
suspend fun PackageManager.queryAppDetails(packageNames: Iterable<String>): AppDetails =
    withContext(Dispatchers.Default) {
        packageNames.associateWith { packageName -> queryAppDetails(packageName) }
    }

private fun PackageManager.queryPackageNames(
    intent: Intent,
    flags: Int = PackageManager.MATCH_DEFAULT_ONLY,
): Set<String> {
    val resolveInfos = try {
        queryIntentActivities(intent, flags)
    } catch (e: Exception) {
        Log.e(TAG, "Error when querying installed apps", e)
        return emptySet()
    }
    return resolveInfos
        .mapNotNull { resolveInfo ->
            val packageName = try {
                resolveInfo.activityInfo.packageName
            } catch (e: Exception) {
                Log.e(TAG, "Error when loading info about an installed app", e)
                null
            }
            // Exclude GeoShare itself and all its build flavors
            packageName?.takeUnless { it == PackageNames.GEOSHARE || it.startsWith(PackageNames.GEOSHARE_PREFIX) }
        }
        .toSet()
}

fun PackageManager.isDefaultHandlerEnabled(uriString: String): Boolean {
    val resolveInfo = try {
        resolveActivity(
            Intent(Intent.ACTION_VIEW, uriString.toUri()),
            PackageManager.MATCH_DEFAULT_ONLY,
        )
    } catch (e: Exception) {
        Log.e(TAG, "Error when querying which app is the default handler for a URI", e)
        return false
    }
    val packageName = try {
        resolveInfo?.activityInfo?.packageName
    } catch (e: Exception) {
        Log.e(TAG, "Error when loading info about an app that is the default handler for URI", e)
        null
    }
    return packageName == BuildConfig.APPLICATION_ID
}

fun PackageManager.hasEmailApp(): Boolean =
    "".toEmailIntent().resolveActivity(this) != null
