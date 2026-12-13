package de.gebetszeiten.hamburg.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import de.gebetszeiten.hamburg.calculation.HamburgSettings
import de.gebetszeiten.hamburg.calculation.HighLatitudeRule
import de.gebetszeiten.hamburg.calculation.Prayer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "gebetszeiten_settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    GERMAN("de"),
    ENGLISH("en"),
    ARABIC("ar")
}

data class AppSettings(
    val calculation: HamburgSettings = HamburgSettings(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val use24HourFormat: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM
)

interface SettingsStore {
    val settingsFlow: Flow<AppSettings>
    suspend fun updateHighLatitudeRule(rule: HighLatitudeRule)
    suspend fun updateAsrFactor(factor: Double)
    suspend fun updateImsakMinutes(minutes: Int)
    suspend fun updatePrayerOffset(prayer: Prayer, minutes: Int)
    suspend fun resetAllOffsets()
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun updateDynamicColor(enabled: Boolean)
    suspend fun updateUse24HourFormat(use24Hour: Boolean)
    suspend fun updateLanguage(language: AppLanguage)
}

class SettingsRepository(private val context: Context) : SettingsStore {

    private object Keys {
        val HIGH_LATITUDE_RULE = stringPreferencesKey("high_latitude_rule")
        val ASR_FACTOR = doublePreferencesKey("asr_factor")
        val IMSAK_MINUTES = intPreferencesKey("imsak_minutes")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val LANGUAGE = stringPreferencesKey("language")

        fun offsetKey(prayer: Prayer) = intPreferencesKey("offset_${prayer.name.lowercase()}")
    }

    override val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val rule = prefs[Keys.HIGH_LATITUDE_RULE]
            ?.let { runCatching { HighLatitudeRule.valueOf(it) }.getOrNull() }
            ?: HighLatitudeRule.NIGHT_MIDDLE
        val asrFactor = prefs[Keys.ASR_FACTOR]?.takeIf { it == 1.0 || it == 2.0 } ?: 1.0
        val imsakMinutes = (prefs[Keys.IMSAK_MINUTES] ?: 5).coerceIn(0, 60)
        val offsets = buildMap {
            for (prayer in Prayer.entries) {
                val value = (prefs[Keys.offsetKey(prayer)] ?: 0).coerceIn(-60, 60)
                if (value != 0) put(prayer, value)
            }
        }
        val themeMode = prefs[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false
        val use24Hour = prefs[Keys.USE_24_HOUR] ?: true
        val language = prefs[Keys.LANGUAGE]
            ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.SYSTEM

        AppSettings(
            calculation = HamburgSettings(
                highLatitudeRule = rule,
                asrFactor = asrFactor,
                imsakMinutes = imsakMinutes,
                offsets = offsets
            ),
            themeMode = themeMode,
            dynamicColor = dynamicColor,
            use24HourFormat = use24Hour,
            language = language
        )
    }

    override suspend fun updateHighLatitudeRule(rule: HighLatitudeRule) {
        context.settingsDataStore.edit { it[Keys.HIGH_LATITUDE_RULE] = rule.name }
    }

    override suspend fun updateAsrFactor(factor: Double) {
        require(factor == 1.0 || factor == 2.0)
        context.settingsDataStore.edit { it[Keys.ASR_FACTOR] = factor }
    }

    override suspend fun updateImsakMinutes(minutes: Int) {
        context.settingsDataStore.edit { it[Keys.IMSAK_MINUTES] = minutes.coerceIn(0, 60) }
    }

    override suspend fun updatePrayerOffset(prayer: Prayer, minutes: Int) {
        context.settingsDataStore.edit { it[Keys.offsetKey(prayer)] = minutes.coerceIn(-60, 60) }
    }

    override suspend fun resetAllOffsets() {
        context.settingsDataStore.edit { prefs ->
            for (prayer in Prayer.entries) {
                prefs.remove(Keys.offsetKey(prayer))
            }
        }
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun updateDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    override suspend fun updateUse24HourFormat(use24Hour: Boolean) {
        context.settingsDataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    override suspend fun updateLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }
}
