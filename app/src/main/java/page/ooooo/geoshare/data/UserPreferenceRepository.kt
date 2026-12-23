package page.ooooo.geoshare.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import page.ooooo.geoshare.data.preferences.AutomationDelayPreference
import page.ooooo.geoshare.data.preferences.AutomationPreference
import page.ooooo.geoshare.data.preferences.CacheExpirationPreference
import page.ooooo.geoshare.data.preferences.CachedPurchasePreference
import page.ooooo.geoshare.data.preferences.CachedServerTokenPreference
import page.ooooo.geoshare.data.preferences.ChangelogShownForVersionCodePreference
import page.ooooo.geoshare.data.preferences.ConnectionPermissionPreference
import page.ooooo.geoshare.data.preferences.CoordinateFormatPreference
import page.ooooo.geoshare.data.preferences.DismissedHelpMessagesPreference
import page.ooooo.geoshare.data.preferences.DynamicColorPreference
import page.ooooo.geoshare.data.preferences.FinishPreference
import page.ooooo.geoshare.data.preferences.HiddenAppsPreference
import page.ooooo.geoshare.data.preferences.UserPreference
import page.ooooo.geoshare.data.preferences.UserPreferenceValues
import java.io.IOException
import javax.inject.Inject

interface UserPreferenceRepository {
    val values: Flow<UserPreferenceValues>

    suspend fun <T> getValue(userPreference: UserPreference<T>): T

    suspend fun <T> setValue(userPreference: UserPreference<T>, value: T)

    suspend fun edit(transform: (preferences: MutablePreferences) -> Unit)
}

class DefaultUserPreferenceRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : UserPreferenceRepository {
    override val values =
        dataStore.data.catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map {
            UserPreferenceValues(
                automation = AutomationPreference.getValue(it),
                automationDelay = AutomationDelayPreference.getValue(it),
                cacheExpiration = CacheExpirationPreference.getValue(it),
                cachedPurchase = CachedPurchasePreference.getValue(it),
                cachedServerToken = CachedServerTokenPreference.getValue(it),
                changelogShownForVersionCode = ChangelogShownForVersionCodePreference.getValue(it),
                connectionPermission = ConnectionPermissionPreference.getValue(it),
                coordinateFormat = CoordinateFormatPreference.getValue(it),
                dismissedHelpMessages = DismissedHelpMessagesPreference.getValue(it),
                dynamicColor = DynamicColorPreference.getValue(it),
                finish = FinishPreference.getValue(it),
                hiddenApps = HiddenAppsPreference.getValue(it),
            )
        }

    override suspend fun <T> getValue(userPreference: UserPreference<T>): T =
        userPreference.getValue(dataStore.data.first())

    override suspend fun <T> setValue(userPreference: UserPreference<T>, value: T) {
        dataStore.edit { userPreference.setValue(it, value) }
    }

    override suspend fun edit(transform: (preferences: MutablePreferences) -> Unit) {
        dataStore.edit(transform)
    }
}
