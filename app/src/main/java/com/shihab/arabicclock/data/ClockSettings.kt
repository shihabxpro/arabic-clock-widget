package com.shihab.arabicclock.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class DateMode { OFF, HIJRI, GREGORIAN, BOTH }

enum class BackgroundStyle { DYNAMIC, DARK, TRANSPARENT }

enum class AppLanguage { BENGALI, ENGLISH }

data class ClockSettings(
    val use12Hour: Boolean = true,
    val arabicDigits: Boolean = true,
    val showMeridiem: Boolean = true,
    val dateMode: DateMode = DateMode.HIJRI,
    val background: BackgroundStyle = BackgroundStyle.DYNAMIC,
    val language: AppLanguage = AppLanguage.BENGALI,
)

private val Context.settingsStore by preferencesDataStore(name = "clock_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val use12Hour = booleanPreferencesKey("use_12_hour")
        val arabicDigits = booleanPreferencesKey("arabic_digits")
        val showMeridiem = booleanPreferencesKey("show_meridiem")
        val dateMode = stringPreferencesKey("date_mode")
        val background = stringPreferencesKey("background")
        val language = stringPreferencesKey("language")
    }

    val settings: Flow<ClockSettings> = context.settingsStore.data.map { prefs ->
        ClockSettings(
            use12Hour = prefs[Keys.use12Hour] ?: true,
            arabicDigits = prefs[Keys.arabicDigits] ?: true,
            showMeridiem = prefs[Keys.showMeridiem] ?: true,
            dateMode = prefs[Keys.dateMode].toEnum(DateMode.HIJRI),
            background = prefs[Keys.background].toEnum(BackgroundStyle.DYNAMIC),
            language = prefs[Keys.language].toEnum(AppLanguage.BENGALI),
        )
    }

    suspend fun update(transform: (ClockSettings) -> ClockSettings) {
        val next = transform(settings.first())
        context.settingsStore.edit { prefs ->
            prefs[Keys.use12Hour] = next.use12Hour
            prefs[Keys.arabicDigits] = next.arabicDigits
            prefs[Keys.showMeridiem] = next.showMeridiem
            prefs[Keys.dateMode] = next.dateMode.name
            prefs[Keys.background] = next.background.name
            prefs[Keys.language] = next.language.name
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnum(fallback: T): T {
        if (this == null) return fallback
        return runCatching { enumValueOf<T>(this) }.getOrDefault(fallback)
    }
}
