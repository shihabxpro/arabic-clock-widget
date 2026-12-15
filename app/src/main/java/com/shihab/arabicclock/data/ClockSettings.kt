package com.shihab.arabicclock.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.Locale
import java.util.TimeZone

private val Context.settingsDataStore by preferencesDataStore(name = "clock_settings")

enum class AppLanguage {
    English, Arabic, Bengali;

    companion object {
        fun defaultForDevice(): AppLanguage = when (Locale.getDefault().language) {
            "ar" -> Arabic
            "bn" -> Bengali
            else -> English
        }
    }
}

enum class ThemeMode { System, Light, Dark }

enum class PaletteMode { Dynamic, Ivory, Charcoal, MutedGold }

enum class Numerals { ArabicIndic, Western }

enum class ClockStyle { Minimal, Classic, Bold, Outlined }

enum class ClockFont { System, Cairo, Amiri, ReemKufi, IbmPlex }

enum class DateMode { Hijri, Gregorian, Both, Hidden }

enum class Accent { Gold, Emerald, Rose, Sapphire, Violet, Coral }

enum class WidgetBackground { Wallpaper, Solid, Transparent, Accent }

enum class WidgetFace { Digital, Analog, Date }

enum class PrayerCity(
    val latitude: Double,
    val longitude: Double,
    val zoneId: String,
    val english: String,
    val arabic: String,
    val bengali: String,
) {
    Makkah(21.4225, 39.8262, "Asia/Riyadh", "Makkah", "مكة المكرمة", "মক্কা"),
    Madinah(24.4672, 39.6111, "Asia/Riyadh", "Madinah", "المدينة المنورة", "মদিনা"),
    Riyadh(24.7136, 46.6753, "Asia/Riyadh", "Riyadh", "الرياض", "রিয়াদ"),
    Dubai(25.2048, 55.2708, "Asia/Dubai", "Dubai", "دبي", "দুবাই"),
    Doha(25.2854, 51.5310, "Asia/Qatar", "Doha", "الدوحة", "দোহা"),
    Kuwait(29.3759, 47.9774, "Asia/Kuwait", "Kuwait City", "مدينة الكويت", "কুয়েত সিটি"),
    Cairo(30.0444, 31.2357, "Africa/Cairo", "Cairo", "القاهرة", "কায়রো"),
    Istanbul(41.0082, 28.9784, "Europe/Istanbul", "Istanbul", "إستنبول", "ইস্তাম্বুল"),
    Karachi(24.8607, 67.0011, "Asia/Karachi", "Karachi", "كراتشي", "করাচি"),
    Delhi(28.6139, 77.2090, "Asia/Kolkata", "Delhi", "دلهي", "দিল্লি"),
    Dhaka(23.8103, 90.4125, "Asia/Dhaka", "Dhaka", "دكا", "ঢাকা"),
    Jakarta(-6.2088, 106.8456, "Asia/Jakarta", "Jakarta", "جاكرتا", "জাকার্তা"),
    KualaLumpur(3.1390, 101.6869, "Asia/Kuala_Lumpur", "Kuala Lumpur", "كوالالمبور", "কুয়ালালামপুর"),
    London(51.5074, -0.1278, "Europe/London", "London", "لندن", "লন্ডন"),
    Paris(48.8566, 2.3522, "Europe/Paris", "Paris", "باريس", "প্যারিস"),
    Berlin(52.5200, 13.4050, "Europe/Berlin", "Berlin", "برلين", "বার্লিন"),
    NewYork(40.7128, -74.0060, "America/New_York", "New York", "نيويورك", "নিউ ইয়র্ক"),
    Toronto(43.6532, -79.3832, "America/Toronto", "Toronto", "تورونتو", "টরন্টো"),
    Sydney(-33.8688, 151.2093, "Australia/Sydney", "Sydney", "سيدني", "সিডনি"),
    Tokyo(35.6762, 139.6503, "Asia/Tokyo", "Tokyo", "طوكيو", "টোকিও"),
    Lagos(6.5244, 3.3792, "Africa/Lagos", "Lagos", "لاغوس", "লাগোস");

    fun name(language: AppLanguage): String = when (language) {
        AppLanguage.English -> english
        AppLanguage.Arabic -> arabic
        AppLanguage.Bengali -> bengali
    }

    companion object {
        private val zoneMatch = mapOf(
            "Asia/Riyadh" to Riyadh,
            "Asia/Dubai" to Dubai,
            "Asia/Qatar" to Doha,
            "Asia/Kuwait" to Kuwait,
            "Asia/Bahrain" to Doha,
            "Africa/Cairo" to Cairo,
            "Europe/Istanbul" to Istanbul,
            "Asia/Karachi" to Karachi,
            "Asia/Kolkata" to Delhi,
            "Asia/Calcutta" to Delhi,
            "Asia/Dhaka" to Dhaka,
            "Asia/Jakarta" to Jakarta,
            "Asia/Kuala_Lumpur" to KualaLumpur,
            "Europe/London" to London,
            "Europe/Paris" to Paris,
            "Europe/Berlin" to Berlin,
            "America/New_York" to NewYork,
            "America/Toronto" to Toronto,
            "Australia/Sydney" to Sydney,
            "Asia/Tokyo" to Tokyo,
            "Africa/Lagos" to Lagos,
            "Asia/Aden" to Makkah,
            "Asia/Amman" to Makkah,
            "Asia/Baghdad" to Riyadh,
            "Asia/Beirut" to Cairo,
            "Asia/Muscat" to Dubai,
        )

        fun defaultForDevice(): PrayerCity {
            val zoneId = TimeZone.getDefault().id
            zoneMatch[zoneId]?.let { return it }
            val offsetMillis = TimeZone.getDefault().rawOffset
            return entries.minByOrNull { city ->
                val zone = TimeZone.getTimeZone(city.zoneId)
                kotlin.math.abs(zone.rawOffset - offsetMillis)
            } ?: Makkah
        }
    }
}

/** Everything the user can change, in one immutable snapshot. */
data class ClockSettings(
    val language: AppLanguage = AppLanguage.defaultForDevice(),
    val themeMode: ThemeMode = ThemeMode.System,
    val palette: PaletteMode = PaletteMode.Dynamic,
    val accent: Accent = Accent.Gold,
    val clockStyle: ClockStyle = ClockStyle.Minimal,
    val clockFont: ClockFont = ClockFont.Cairo,
    val hour24: Boolean = false,
    val numerals: Numerals = Numerals.ArabicIndic,
    val showSeconds: Boolean = false,
    val dateMode: DateMode = DateMode.Both,
    val widgetBackground: WidgetBackground = WidgetBackground.Wallpaper,
    val widgetFace: WidgetFace = WidgetFace.Digital,
    val showPrayer: Boolean = true,
    val prayerCity: PrayerCity = PrayerCity.defaultForDevice(),
    val hijriOffsetDays: Int = 0,
)

private object Keys {
    val language = stringPreferencesKey("language")
    val themeMode = stringPreferencesKey("theme_mode")
    val palette = stringPreferencesKey("palette")
    val accent = stringPreferencesKey("accent")
    val clockStyle = stringPreferencesKey("clock_style")
    val clockFont = stringPreferencesKey("clock_font")
    val hour24 = booleanPreferencesKey("hour24")
    val numerals = stringPreferencesKey("numerals")
    val showSeconds = booleanPreferencesKey("show_seconds")
    val dateMode = stringPreferencesKey("date_mode")
    val widgetBackground = stringPreferencesKey("widget_background")
    val widgetFace = stringPreferencesKey("widget_face")
    val showPrayer = booleanPreferencesKey("show_prayer")
    val prayerCity = stringPreferencesKey("prayer_city")
    val hijriOffset = intPreferencesKey("hijri_offset")
}

class SettingsRepository(private val context: Context) {

    val settings: Flow<ClockSettings> = context.settingsDataStore.data
        .catch { cause -> if (cause is IOException) emit(emptyPreferences()) else throw cause }
        .map { prefs -> read(prefs) }
        .distinctUntilChanged()

    suspend fun save(settings: ClockSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.language] = settings.language.name
            prefs[Keys.themeMode] = settings.themeMode.name
            prefs[Keys.palette] = settings.palette.name
            prefs[Keys.accent] = settings.accent.name
            prefs[Keys.clockStyle] = settings.clockStyle.name
            prefs[Keys.clockFont] = settings.clockFont.name
            prefs[Keys.hour24] = settings.hour24
            prefs[Keys.numerals] = settings.numerals.name
            prefs[Keys.showSeconds] = settings.showSeconds
            prefs[Keys.dateMode] = settings.dateMode.name
            prefs[Keys.widgetBackground] = settings.widgetBackground.name
            prefs[Keys.widgetFace] = settings.widgetFace.name
            prefs[Keys.showPrayer] = settings.showPrayer
            prefs[Keys.prayerCity] = settings.prayerCity.name
            prefs[Keys.hijriOffset] = settings.hijriOffsetDays
        }
    }

    private fun read(prefs: androidx.datastore.preferences.core.Preferences): ClockSettings {
        val defaults = ClockSettings()
        fun <T : Enum<T>> enumOf(key: androidx.datastore.preferences.core.Preferences.Key<String>, values: Array<T>, fallback: T): T {
            val raw = prefs[key] ?: return fallback
            return values.firstOrNull { it.name == raw } ?: fallback
        }
        return ClockSettings(
            language = enumOf(Keys.language, AppLanguage.entries.toTypedArray(), defaults.language),
            themeMode = enumOf(Keys.themeMode, ThemeMode.entries.toTypedArray(), defaults.themeMode),
            palette = enumOf(Keys.palette, PaletteMode.entries.toTypedArray(), defaults.palette),
            accent = enumOf(Keys.accent, Accent.entries.toTypedArray(), defaults.accent),
            clockStyle = enumOf(Keys.clockStyle, ClockStyle.entries.toTypedArray(), defaults.clockStyle),
            clockFont = enumOf(Keys.clockFont, ClockFont.entries.toTypedArray(), defaults.clockFont),
            hour24 = prefs[Keys.hour24] ?: defaults.hour24,
            numerals = enumOf(Keys.numerals, Numerals.entries.toTypedArray(), defaults.numerals),
            showSeconds = prefs[Keys.showSeconds] ?: defaults.showSeconds,
            dateMode = enumOf(Keys.dateMode, DateMode.entries.toTypedArray(), defaults.dateMode),
            widgetBackground = enumOf(
                Keys.widgetBackground,
                WidgetBackground.entries.toTypedArray(),
                defaults.widgetBackground,
            ),
            widgetFace = enumOf(Keys.widgetFace, WidgetFace.entries.toTypedArray(), defaults.widgetFace),
            showPrayer = prefs[Keys.showPrayer] ?: defaults.showPrayer,
            prayerCity = enumOf(Keys.prayerCity, PrayerCity.entries.toTypedArray(), defaults.prayerCity),
            hijriOffsetDays = prefs[Keys.hijriOffset] ?: defaults.hijriOffsetDays,
        )
    }
}
