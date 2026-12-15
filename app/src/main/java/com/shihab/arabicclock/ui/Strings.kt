package com.shihab.arabicclock.ui

import com.shihab.arabicclock.data.AppLanguage
import com.shihab.arabicclock.data.PrayerCity
import com.shihab.arabicclock.util.OccasionKey
import com.shihab.arabicclock.util.PrayerName

/**
 * Tiny in-app localisation table. Keeping the copy in code (instead of resources) lets the
 * language switch take effect instantly, without recreating the activity.
 */
class Strings(val language: AppLanguage) {

    private fun s(english: String, arabic: String, bengali: String): String = when (language) {
        AppLanguage.English -> english
        AppLanguage.Arabic -> arabic
        AppLanguage.Bengali -> bengali
    }

    // Navigation
    val appName = s("Arabic Clock", "الساعة العربية", "আরবি ঘড়ি")
    val tabHome = s("Home", "الرئيسية", "হোম")
    val tabWidgets = s("Widgets", "الودجات", "উইজেট")
    val tabCustomize = s("Customize", "تخصيص", "কাস্টমাইজ")
    val tabCalendar = s("Calendar", "التقويم", "ক্যালেন্ডার")
    val tabSettings = s("Settings", "الإعدادات", "সেটিংস")

    // Home
    val quickCustomize = s("Customize", "تخصيص", "কাস্টমাইজ")
    val quickAddWidget = s("Add widget", "أضف ودجت", "উইজেট যোগ করুন")
    val nextPrayerTitle = s("Next prayer", "الصلاة القادمة", "পরবর্তী নামাজ")
    val prayerTimesTitle = s("Today's prayers", "صلوات اليوم", "আজকের নামাজ")
    val inLabel = s("in", "بعد", "বাকি")
    val nowLabel = s("now", "الآن", "এখন")
    val widgetStyleTitle = s("Widget style", "نمط الودجت", "উইজেট স্টাইল")
    val widgetStyleBody = s("Tap to change the design", "اضغط لتغيير التصميم", "ডিজাইন বদলাতে ট্যাপ করুন")
    val todayTitle = s("Today", "اليوم", "আজ")
    val noOccasion = s("No special occasion today", "لا مناسبة خاصة اليوم", "আজ বিশেষ কোনো দিন নয়")
    val hijriLabel = s("Hijri", "هجري", "হিজরি")
    val gregorianLabel = s("Gregorian", "ميلادي", "গ্রেগরিয়ান")
    val methodNote = s("Muslim World League method", "حسب طريقة رابطة العالم الإسلامي", "মুসলিম ওয়ার্ল্ড লিগ পদ্ধতি")

    // Prayer names
    fun prayerName(name: PrayerName): String = when (name) {
        PrayerName.Fajr -> s("Fajr", "الفجر", "ফজর")
        PrayerName.Sunrise -> s("Sunrise", "الشروق", "সূর্যোদয়")
        PrayerName.Dhuhr -> s("Dhuhr", "الظهر", "যোহর")
        PrayerName.Asr -> s("Asr", "العصر", "আসর")
        PrayerName.Maghrib -> s("Maghrib", "المغرب", "মাগরিব")
        PrayerName.Isha -> s("Isha", "العشاء", "ইশা")
    }

    // Occasions
    fun occasion(key: OccasionKey): String = when (key) {
        OccasionKey.NewYear -> s("Islamic New Year", "رأس السنة الهجرية", "হিজরি নববর্ষ")
        OccasionKey.Ashura -> s("Ashura", "عاشوراء", "আশুরা")
        OccasionKey.Mawlid -> s("Mawlid an-Nabi", "المولد النبوي", "ঈদে মিলাদুন্নবী")
        OccasionKey.Isra -> s("Isra & Mi'raj", "الإسراء والمعراج", "শবে মেরাজ")
        OccasionKey.Baraah -> s("Mid-Sha'ban", "ليلة البراءة", "শবে বরাত")
        OccasionKey.Ramadan -> s("Ramadan begins", "بداية رمضان", "রমজান শুরু")
        OccasionKey.Qadr -> s("Laylat al-Qadr", "ليلة القدر", "শবে কদর")
        OccasionKey.Fitr -> s("Eid al-Fitr", "عيد الفطر", "ঈদুল ফিতর")
        OccasionKey.Arafah -> s("Day of Arafah", "يوم عرفة", "আরাফার দিন")
        OccasionKey.Adha -> s("Eid al-Adha", "عيد الأضحى", "ঈদুল আজহা")
    }

    fun cityName(city: PrayerCity): String = city.name(language)

    // Widgets screen
    val widgetDigitalName = s("Digital", "رقمي", "ডিজিটাল")
    val widgetDigitalBody = s("Large numerals with both dates", "أرقام كبيرة مع التاريخين", "বড় সংখ্যা, সাথে দুই তারিখ")
    val widgetAnalogName = s("Analog", "عقارب", "অ্যানালগ")
    val widgetAnalogBody = s("A classic face with hands", "ميناء كلاسيكي بعقارب", "ক্লাসিক ডায়াল, কাঁটা")
    val widgetDateName = s("Date", "تاريخ", "তারিখ")
    val widgetDateBody = s("Hijri and Gregorian only", "هجري وميلادي فقط", "শুধু হিজরি ও গ্রেগরিয়ান")
    val widgetSizeHint = s("Resizable · fits any cell", "قابل لتغيير الحجم", "যেকোনো সাইজে মানিয়ে নেয়")
    val addToHome = s("Add", "إضافة", "যোগ")
    val widgetPinUnsupported =
        s("This launcher can't add widgets for you. Add it from the home screen.", "هذا المشغّل لا يدعم الإضافة من هنا. أضفه من الشاشة الرئيسية.", "এই লঞ্চার এখান থেকে উইজেট যোগ করতে দেয় না। হোম স্ক্রিন থেকে যোগ করুন।")
    val widgetAdded = s("Widget added", "تمت إضافة الودجت", "উইজেট যোগ হয়েছে")

    // Customize
    val sectionClock = s("Clock", "الساعة", "ঘড়ি")
    val sectionColors = s("Colors", "الألوان", "রঙ")
    val sectionWidget = s("Widget", "الودجت", "উইজেট")
    val clockStyleLabel = s("Style", "النمط", "স্টাইল")
    val styleMinimal = s("Minimal", "بسيط", "মিনিমাল")
    val styleClassic = s("Classic", "كلاسيكي", "ক্লাসিক")
    val styleBold = s("Bold", "عريض", "বোল্ড")
    val styleOutlined = s("Outlined", "محدد", "আউটলাইন")
    val fontLabel = s("Arabic font", "الخط العربي", "আরবি ফন্ট")
    val fontSystem = s("System", "النظام", "সিস্টেম")
    val fontCairo = s("Cairo", "القاهرة", "কায়রো")
    val fontAmiri = s("Amiri", "أميري", "আমিরি")
    val fontReemKufi = s("Reem Kufi", "ريم كوفي", "রিম কুফি")
    val fontIbmPlex = s("IBM Plex", "IBM بلكس", "আইবিএম প্লেক্স")
    val timeFormatLabel = s("Time format", "صيغة الوقت", "সময়ের ফরম্যাট")
    val format12 = s("12-hour", "١٢ ساعة", "১২ ঘণ্টা")
    val format24 = s("24-hour", "٢٤ ساعة", "২৪ ঘণ্টা")
    val numeralsLabel = s("Numerals", "الأرقام", "সংখ্যা")
    val numeralsArabic = s("Arabic", "عربية", "আরবি")
    val numeralsWestern = s("Western", "غربية", "ইংরেজি")
    val showSecondsLabel = s("Show seconds", "إظهار الثواني", "সেকেন্ড দেখান")
    val showSecondsNote = s(
        "Seconds appear in the app. Widgets refresh every minute.",
        "الثواني داخل التطبيق فقط، والودجت يتحدث كل دقيقة.",
        "সেকেন্ড শুধু অ্যাপে দেখা যায়। উইজেট প্রতি মিনিটে আপডেট হয়।",
    )
    val dateLabel = s("Date", "التاريخ", "তারিখ")
    val dateHijri = s("Hijri", "هجري", "হিজরি")
    val dateGregorian = s("Gregorian", "ميلادي", "গ্রেগরিয়ান")
    val dateBoth = s("Both", "الاثنان", "দুটোই")
    val dateNone = s("None", "بدون", "কোনোটা না")
    val accentLabel = s("Accent", "لون التمييز", "অ্যাকসেন্ট")
    val accentGold = s("Gold", "ذهبي", "সোনালি")
    val accentEmerald = s("Emerald", "زمردي", "পান্না")
    val accentRose = s("Rose", "وردي", "গোলাপি")
    val accentSapphire = s("Sapphire", "ياقوتي", "নীল")
    val accentViolet = s("Violet", "بنفسجي", "বেগুনি")
    val accentCoral = s("Coral", "مرجاني", "কোরাল")
    val backgroundLabel = s("Background", "الخلفية", "ব্যাকগ্রাউন্ড")
    val bgWallpaper = s("Wallpaper", "ورق الجدار", "ওয়ালপেপার")
    val bgSolid = s("Dark", "داكن", "ডার্ক")
    val bgTransparent = s("Clear", "شفاف", "ট্রান্সপারেন্ট")
    val bgAccent = s("Accent", "لون التمييز", "অ্যাকসেন্ট")
    val livePreview = s("Live preview", "معاينة مباشرة", "লাইভ প্রিভিউ")

    // Calendar
    val calendarHijri = s("Hijri", "هجري", "হিজরি")
    val calendarGregorian = s("Gregorian", "ميلادي", "গ্রেগরিয়ান")
    val today = s("Today", "اليوم", "আজ")
    val occasionsTitle = s("Occasions", "المناسبات", "উপলক্ষ")
    val noOccasionsThisMonth = s("No occasions this month", "لا مناسبات هذا الشهر", "এই মাসে কোনো উপলক্ষ নেই")
    val prevMonth = s("Previous month", "الشهر السابق", "আগের মাস")
    val nextMonth = s("Next month", "الشهر التالي", "পরের মাস")

    // Settings
    val sectionAppearance = s("Appearance", "المظهر", "চেহারা")
    val themeModeLabel = s("Theme", "السمة", "থিম")
    val themeSystem = s("System", "النظام", "সিস্টেম")
    val themeLight = s("Light", "فاتح", "লাইট")
    val themeDark = s("Dark", "داكن", "ডার্ক")
    val paletteLabel = s("Palette", "لوحة الألوان", "প্যালেট")
    val paletteDynamic = s("Dynamic", "ديناميكي", "ডাইনামিক")
    val paletteIvory = s("Ivory", "عاجي", "আইভরি")
    val paletteCharcoal = s("Charcoal", "فحمي", "চারকোল")
    val paletteGold = s("Muted Gold", "ذهبي هادئ", "মিউটেড গোল্ড")
    val languageLabel = s("Language", "اللغة", "ভাষা")
    val languageEnglish = s("English", "English", "English")
    val languageArabic = s("العربية", "العربية", "العربية")
    val languageBengali = s("বাংলা", "বাংলা", "বাংলা")
    val sectionPrayer = s("Prayer", "الصلاة", "নামাজ")
    val showPrayerLabel = s("Next prayer card", "بطاقة الصلاة القادمة", "পরবর্তী নামাজ কার্ড")
    val cityLabel = s("City", "المدينة", "শহর")
    val hijriOffsetLabel = s("Hijri offset", "تعديل التاريخ الهجري", "হিজরি তারিখ সমন্বয়")
    val hijriOffsetNote = s(
        "Shift the Hijri date by a day or two when local moon sighting differs.",
        "قدّم أو أخّر التاريخ الهجري يومًا أو يومين حسب رؤية الهلال محليًا.",
        "স্থানীয় চাঁদ দেখার সাথে মিলাতে হিজরি তারিখ এক-দুই দিন সরান।",
    )
    val sectionWidgetSettings = s("Widget updates", "تحديث الودجت", "উইজেট আপডেট")
    val widgetRefreshNote = s(
        "Widgets refresh every minute. Allow exact alarms so the clock changes right on the minute.",
        "يتحدث الودجت كل دقيقة. اسمح بالمنبهات الدقيقة ليتغير الوقت مع بداية الدقيقة.",
        "উইজেট প্রতি মিনিটে আপডেট হয়। ঠিক মিনিটে সময় বদলাতে নির্দিষ্ট অ্যালার্ম চালু করুন।",
    )
    val alarmGrant = s("Allow exact alarms", "السماح بالمنبهات الدقيقة", "নির্দিষ্ট অ্যালার্ম চালু করুন")
    val alarmGranted = s("Exact alarms allowed", "المنبهات الدقيقة مسموحة", "নির্দিষ্ট অ্যালার্ম চালু আছে")
    val sectionAbout = s("About", "حول", "অ্যাপ সম্পর্কে")
    val versionLabel = s("Version", "الإصدار", "ভার্সন")
    val privacyLabel = s("Privacy policy", "سياسة الخصوصية", "প্রাইভেসি পলিসি")
    val privacyBody = s(
        "Arabic Clock works entirely offline. Your settings stay on this device, and no data is collected, sent or shared.",
        "يعمل التطبيق دون إنترنت بالكامل. تبقى إعداداتك على جهازك، ولا يتم جمع أو إرسال أو مشاركة أي بيانات.",
        "আরবি ঘড়ি সম্পূর্ণ অফলাইনে চলে। আপনার সেটিংস এই ডিভাইসেই থাকে, কোনো তথ্য সংগ্রহ বা শেয়ার করা হয় না।",
    )
    val closeLabel = s("Close", "إغلاق", "বন্ধ")
    val aboutBody = s(
        "A Material 3 Expressive clock for Arabic numerals, Hijri dates and daily prayer times.",
        "ساعة بتصميم مادة 3 التعبيري للأرقام العربية والتواريخ الهجرية وأوقات الصلاة.",
        "আরবি সংখ্যা, হিজরি তারিখ ও নামাজের সময়ের জন্য মেটেরিয়াল ৩ এক্সপ্রেসিভ ঘড়ি।",
    )
    val madeBy = s("Made with care", "صُنع بعناية", "যত্নে তৈরি")

    // Shared
    val am = s("AM", "ص", "AM")
    val pm = s("PM", "م", "PM")
    val hoursShort = s("h", "س", "ঘ")
    val minutesShort = s("m", "د", "মি")
}
