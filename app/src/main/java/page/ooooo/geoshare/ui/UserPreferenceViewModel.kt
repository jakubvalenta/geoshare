package page.ooooo.geoshare.ui

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import page.ooooo.geoshare.R
import page.ooooo.geoshare.data.AppRepository
import page.ooooo.geoshare.data.LinkRepository
import page.ooooo.geoshare.data.UserPreferenceRepository
import page.ooooo.geoshare.data.android.AppDetails
import page.ooooo.geoshare.data.message.Message
import page.ooooo.geoshare.data.preferences.AutomationOption
import page.ooooo.geoshare.data.preferences.AutomationPreference
import page.ooooo.geoshare.data.preferences.CoordinateFormat
import page.ooooo.geoshare.data.preferences.CoordinateFormatPreference
import page.ooooo.geoshare.data.preferences.DynamicColorPreference
import page.ooooo.geoshare.data.preferences.HiddenAppsPreference
import page.ooooo.geoshare.data.preferences.NoopAutomation
import page.ooooo.geoshare.data.preferences.UserPreferenceValues
import javax.inject.Inject

data class SelectedHiddenAppsState(
    val totalCount: Int = 0,
    val visibleCount: Int = 0,
)

data class HiddenAppsOptionsState(
    val hiddenApps: Set<String> = emptySet(),
)

@HiltViewModel
class UserPreferenceViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    appRepository: AppRepository,
    linkRepository: LinkRepository,
    private val userPreferenceRepository: UserPreferenceRepository,
) : ViewModel() {

    private val _message = MutableStateFlow<Message?>(null)
    val message: StateFlow<Message?> = _message.asStateFlow()

    val values: StateFlow<UserPreferenceValues> =
        userPreferenceRepository.values
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                UserPreferenceValues(),
            )

    val appDetails: StateFlow<AppDetails> =
        appRepository.appDetails
            .filterNotNull()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyMap(),
            )

    // Automation

    val selectedAutomationOption: StateFlow<AutomationOption> =
        userPreferenceRepository.values
            .map { values ->
                AutomationPreference.getSelectedOption(values)
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                AutomationOption(NoopAutomation),
            )
    val automationOptionGroups: StateFlow<List<List<AutomationOption>>> =
        combine(
            appRepository.activities.filterNotNull(),
            userPreferenceRepository.values
                .map { it.hiddenApps }
                .distinctUntilChanged(),
            linkRepository.all,
            appDetails,
        ) { activities, hiddenApps, links, appDetails ->
            AutomationPreference.getOptionGroups(activities, hiddenApps, links, appDetails)
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList(),
            )

    // Coordinate format

    val coordinateFormat: StateFlow<CoordinateFormat> =
        userPreferenceRepository.values
            .map { it.coordinateFormat }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                CoordinateFormatPreference.loading,
            )

    // Dynamic color

    val dynamicColor: StateFlow<Boolean> =
        userPreferenceRepository.values
            .map { it.dynamicColor }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                DynamicColorPreference.loading,
            )

    // Hidden apps

    val selectedHiddenApps: StateFlow<SelectedHiddenAppsState> =
        appRepository.activities
            .filterNotNull()
            .combine(
                userPreferenceRepository.values
                    .map { it.hiddenApps }
                    .distinctUntilChanged()
            ) { activities, hiddenApps ->
                SelectedHiddenAppsState(
                    totalCount = activities.size,
                    visibleCount = (activities.map { it.packageName }.toSet() - (hiddenApps ?: emptySet())).size,
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                SelectedHiddenAppsState(),
            )
    val hiddenAppsOptions: StateFlow<HiddenAppsOptionsState> =
        appRepository.activities
            .filterNotNull()
            .map { activities ->
                HiddenAppsOptionsState(hiddenApps = HiddenAppsPreference.getOptions(activities))
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                HiddenAppsOptionsState(),
            )

    // Methods

    fun editUserPreferences(transform: (preferences: MutablePreferences) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            userPreferenceRepository.edit(transform)
        }
    }

    fun hideApp(packageName: String) {
        editUserPreferences { preferences ->
            HiddenAppsPreference.setValue(
                preferences,
                HiddenAppsPreference.getValue(preferences).orEmpty() + packageName,
            )
        }
        _message.value = Message(context.resources.getString(R.string.user_preferences_apps_message_hidden))
    }

    fun dismissMessage() {
        _message.value = null
    }
}
