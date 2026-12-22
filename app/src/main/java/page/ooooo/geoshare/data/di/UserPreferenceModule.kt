package page.ooooo.geoshare.data.di

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import page.ooooo.geoshare.data.DefaultUserPreferenceRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.log.FakeLog
import page.ooooo.geoshare.data.log.Log
import page.ooooo.geoshare.data.preferences.AutomationDelayPreference
import page.ooooo.geoshare.data.preferences.AutomationPreference
import page.ooooo.geoshare.data.preferences.CacheExpirationPreference
import page.ooooo.geoshare.data.preferences.CachedPurchasePreference
import page.ooooo.geoshare.data.preferences.CachedServerTokenPreference
import page.ooooo.geoshare.data.preferences.ChangelogShownForVersionCodePreference
import page.ooooo.geoshare.data.preferences.ConnectionPermissionPreference
import page.ooooo.geoshare.data.preferences.CoordinateFormat
import page.ooooo.geoshare.data.preferences.CoordinateFormatPreference
import page.ooooo.geoshare.data.preferences.DismissedHelpMessagesPreference
import page.ooooo.geoshare.data.preferences.DynamicColorPreference
import page.ooooo.geoshare.data.preferences.Finish
import page.ooooo.geoshare.data.preferences.FinishPreference
import page.ooooo.geoshare.data.preferences.HiddenAppsPreference
import page.ooooo.geoshare.data.preferences.NoopAutomation
import page.ooooo.geoshare.data.preferences.Permission
import page.ooooo.geoshare.data.preferences.UserPreference
import page.ooooo.geoshare.data.preferences.UserPreferenceValues
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
interface UserPreferencesModule {

    @Singleton
    @Binds
    fun bindUserPreferencesRepository(
        userPreferenceRepository: DefaultUserPreferenceRepository,
    ): UserPreferenceRepository
}

class FakeUserPreferenceRepository(
    initialValues: UserPreferenceValues = defaultFakeUserPreferences,
    val log: Log = FakeLog,
) : UserPreferenceRepository {
    private val _preferences: MutableStateFlow<Preferences> = MutableStateFlow(preferencesOf())

    override val values = _preferences.map {
        UserPreferenceValues(
            automation = AutomationPreference.getValue(it),
            automationDelay = AutomationDelayPreference.getValue(it),
            cacheExpiration = CacheExpirationPreference.getValue(it),
            cachedServerToken = CachedServerTokenPreference.getValue(it),
            cachedPurchase = CachedPurchasePreference.getValue(it),
            changelogShownForVersionCode = ChangelogShownForVersionCodePreference.getValue(it),
            connectionPermission = ConnectionPermissionPreference.getValue(it),
            coordinateFormat = CoordinateFormatPreference.getValue(it),
            dismissedHelpMessages = DismissedHelpMessagesPreference.getValue(it),
            dynamicColor = DynamicColorPreference.getValue(it),
            finish = FinishPreference.getValue(it),
            hiddenApps = HiddenAppsPreference.getValue(it),
        )
    }

    init {
        _preferences.value = _preferences.value.toMutablePreferences().apply {
            AutomationPreference.setValue(this, initialValues.automation, log)
            AutomationDelayPreference.setValue(this, initialValues.automationDelay, log)
            CacheExpirationPreference.setValue(this, initialValues.cacheExpiration, log)
            CachedServerTokenPreference.setValue(this, initialValues.cachedServerToken, log)
            CachedPurchasePreference.setValue(this, initialValues.cachedPurchase, log)
            ChangelogShownForVersionCodePreference.setValue(this, initialValues.changelogShownForVersionCode, log)
            ConnectionPermissionPreference.setValue(this, initialValues.connectionPermission, log)
            CoordinateFormatPreference.setValue(this, initialValues.coordinateFormat, log)
            DismissedHelpMessagesPreference.setValue(this, initialValues.dismissedHelpMessages, log)
            DynamicColorPreference.setValue(this, initialValues.dynamicColor, log)
            FinishPreference.setValue(this, initialValues.finish, log)
            HiddenAppsPreference.setValue(this, initialValues.hiddenApps, log)
        }
    }

    override suspend fun <T> getValue(userPreference: UserPreference<T>) =
        userPreference.getValue(values.first())

    override suspend fun <T> setValue(userPreference: UserPreference<T>, value: T) {
        edit { userPreference.setValue(it, value, log) }
    }

    override suspend fun edit(transform: (preferences: MutablePreferences) -> Unit) {
        _preferences.value = _preferences.value.toMutablePreferences().apply {
            transform(this)
        }
    }
}

val defaultFakeUserPreferences = UserPreferenceValues(
    automation = NoopAutomation,
    automationDelay = 5.seconds,
    cachedServerToken = null,
    cachedPurchase = null,
    cacheExpiration = CacheExpirationPreference.default,
    changelogShownForVersionCode = 22,
    connectionPermission = Permission.ALWAYS,
    coordinateFormat = CoordinateFormat.DEC,
    dismissedHelpMessages = emptySet(),
    dynamicColor = false,
    finish = Finish.AFTER_ACTION_SUCCEEDED_AND_OPENED_APP,
    hiddenApps = emptySet(),
)
