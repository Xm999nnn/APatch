package me.bmax.apatch.ui.page.settings

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.core.app.LocaleManagerCompat
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.bmax.apatch.APApplication
import me.bmax.apatch.Natives
import me.bmax.apatch.R
import me.bmax.apatch.apApp
import me.bmax.apatch.data.repository.SettingsRepository
import me.bmax.apatch.data.repository.SettingsRepositoryImpl

class SettingsViewModel(
    private val settingsRepo: SettingsRepository = SettingsRepositoryImpl
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadPersistentSettings()
        observeApatchState()
        refreshCacheSize()
        refreshSuPath()
    }

    private fun loadPersistentSettings() {
        val languagesValues = apApp.resources.getStringArray(R.array.languages_values)
        // Read the persisted override first so the displayed language stays in
        // sync on API < 33, where LocaleManager persistence is unavailable.
        val tag = apApp.getSharedPreferences(APApplication.SP_NAME, Context.MODE_PRIVATE)
            .getString("app_lang", "")
        val currentTag = if (tag.isNullOrEmpty()) {
            val currentLocales = LocaleManagerCompat.getApplicationLocales(apApp)
            if (currentLocales.isEmpty) null else currentLocales.get(0)?.toLanguageTag()
        } else {
            tag
        }

        _uiState.update {
            it.copy(
                enableWebDebugging = settingsRepo.getBoolean("enable_web_debugging", false),
                disableScreenshot = settingsRepo.getBoolean(
                    APApplication.PREF_DISABLE_SCREENSHOT, false
                ),
                currentLanguageIndex = languagesValues.indexOf(tag).coerceAtLeast(0)
            )
        }
    }

    private fun observeApatchState() {
        viewModelScope.launch {
            APApplication.apStateLiveData.asFlow().collectLatest { state ->
                val kReady = state != APApplication.State.UNKNOWN_STATE
                val aReady = state in listOf(
                    APApplication.State.ANDROIDPATCH_INSTALLING,
                    APApplication.State.ANDROIDPATCH_INSTALLED,
                    APApplication.State.ANDROIDPATCH_NEED_UPDATE
                )

                // Publish ready flags immediately so a slow or wedged root shell never hides Settings options.
                _uiState.update {
                    it.copy(
                        isKpatchReady = kReady,
                        isApatchReady = aReady,
                        isApatchInstalled = state == APApplication.State.ANDROIDPATCH_INSTALLED ||
                                state == APApplication.State.ANDROIDPATCH_NEED_UPDATE,
                    )
                }

                val globalMount = if (kReady && aReady) {
                    withContext(Dispatchers.IO) {
                        settingsRepo.isGlobalNamespaceEnabled()
                    }
                } else {
                    false
                }
                _uiState.update { it.copy(isGlobalNamespaceEnabled = globalMount) }
            }
        }
    }

    fun refreshCacheSize() {
        viewModelScope.launch(Dispatchers.IO) {
            val size = settingsRepo.calculateCacheSize()
            _uiState.update { it.copy(cacheSize = size) }
        }
    }

    fun refreshSuPath() {
        viewModelScope.launch(Dispatchers.IO) {
            val suPath = Natives.suPath()
            _uiState.update { it.copy(suPath = suPath) }
        }
    }

    fun toggleGlobalNamespace(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = settingsRepo.setGlobalNamespaceEnabled(enabled)
            if (success) {
                _uiState.update { it.copy(isGlobalNamespaceEnabled = enabled) }
            }
        }
    }

    fun setWebDebugging(enabled: Boolean) {
        settingsRepo.setBoolean("enable_web_debugging", enabled)
        _uiState.update { it.copy(enableWebDebugging = enabled) }
    }

    fun setDisableScreenshot(enabled: Boolean) {
        settingsRepo.setBoolean(APApplication.PREF_DISABLE_SCREENSHOT, enabled)
        _uiState.update { it.copy(disableScreenshot = enabled) }
    }

    fun showDialog(dialogType: SettingDialogType) {
        if (dialogType == SettingDialogType.RESET_SU_PATH) {
            refreshSuPath()
        }
        _uiState.update { it.copy(currentDialog = dialogType) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(currentDialog = SettingDialogType.NONE) }
    }

    fun resetSuPath(newPath: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = settingsRepo.resetSuPath(newPath)
            withContext(Dispatchers.Main) {
                onResult(success)
            }
        }
    }

    fun updateLanguage(context: Context, localeTag: String, index: Int) {
        _uiState.update { it.copy(currentLanguageIndex = index) }

        // Persist the override so attachBaseContext() on MainActivity can apply
        // it on API < 33 (LocaleManager handles persistence natively on 33+).
        APApplication.sharedPreferences.edit {
            putString("app_lang", localeTag)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = context.getSystemService(LocaleManager::class.java)
            val locales = if (localeTag.isEmpty()) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(localeTag)
            }
            // Native API 33+ handles persistence and lifecycle automatically.
            localeManager.applicationLocales = locales
        } else {
            // Recreate the activity so attachBaseContext() re-applies the locale.
            (context as? Activity)?.recreate()
        }
    }

    companion object {
    }
}
