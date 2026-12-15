package com.shihab.arabicclock.ui

import com.shihab.arabicclock.data.AppLanguage

data class Strings(
    val appTitle: String,
    val appSubtitle: String,
    val previewLabel: String,
    val timeSection: String,
    val twelveHour: String,
    val twelveHourHint: String,
    val arabicDigits: String,
    val arabicDigitsHint: String,
    val meridiem: String,
    val meridiemHint: String,
    val dateSection: String,
    val dateOff: String,
    val dateHijri: String,
    val dateGregorian: String,
    val dateBoth: String,
    val appearanceSection: String,
    val backgroundDynamic: String,
    val backgroundDark: String,
    val backgroundTransparent: String,
    val languageSection: String,
    val addWidget: String,
    val pinFailed: String,
    val exactTitle: String,
    val exactBody: String,
    val exactButton: String,
    val footer: String,
) {
    companion object {

        val Bengali = Strings(
            appTitle = "আরবি ঘড়ি",
            appSubtitle = "হোম স্ক্রিনে আরবি সংখ্যার ঘড়ি",
            previewLabel = "লাইভ প্রিভিউ",
            timeSection = "সময় ও সংখ্যা",
            twelveHour = "১২ ঘণ্টার ফরম্যাট",
            twelveHourHint = "বন্ধ রাখলে ২৪ ঘণ্টা দেখাবে",
            arabicDigits = "আরবি সংখ্যা (٠١٢٣)",
            arabicDigitsHint = "বন্ধ রাখলে 0123 দেখাবে",
            meridiem = "ص / م দেখান",
            meridiemHint = "শুধু ১২ ঘণ্টার ফরম্যাটে কাজ করে",
            dateSection = "তারিখ",
            dateOff = "বন্ধ",
            dateHijri = "হিজরি",
            dateGregorian = "ইংলিশ",
            dateBoth = "দুটোই",
            appearanceSection = "চেহারা",
            backgroundDynamic = "ওয়ালপেপার রং",
            backgroundDark = "ডার্ক",
            backgroundTransparent = "স্বচ্ছ",
            languageSection = "ভাষা",
            addWidget = "উইজেট যোগ করুন",
            pinFailed = "সরাসরি যোগ করা গেল না — হোম স্ক্রিনে চেপে ধরে উইজেট তালিকা থেকে যোগ করুন।",
            exactTitle = "মিনিটে-মিনিটে আপডেটের জন্য অনুমতি দরকার",
            exactBody = "Android-এর সেটিংসে গিয়ে এই অ্যাপের জন্য অ্যালার্ম ও রিমাইন্ডার চালু করুন। নাহলে ঘড়ি কয়েক মিনিট দেরিতে বদলাতে পারে।",
            exactButton = "সেটিংস খুলুন",
            footer = "উইজেট প্রতি মিনিটে নিজে থেকেই আপডেট হয়।",
        )

        val English = Strings(
            appTitle = "Arabic Clock",
            appSubtitle = "Arabic numerals on your home screen",
            previewLabel = "LIVE PREVIEW",
            timeSection = "Time & numerals",
            twelveHour = "12-hour format",
            twelveHourHint = "Turn off to show 24-hour time",
            arabicDigits = "Arabic numerals (٠١٢٣)",
            arabicDigitsHint = "Turn off to show 0123",
            meridiem = "Show ص / م",
            meridiemHint = "Only applies to 12-hour format",
            dateSection = "Date",
            dateOff = "Off",
            dateHijri = "Hijri",
            dateGregorian = "English",
            dateBoth = "Both",
            appearanceSection = "Appearance",
            backgroundDynamic = "Wallpaper colour",
            backgroundDark = "Dark",
            backgroundTransparent = "Transparent",
            languageSection = "Language",
            addWidget = "Add widget",
            pinFailed = "Could not add it directly — long-press your home screen and pick the widget from the list.",
            exactTitle = "Permission needed for minute-accurate updates",
            exactBody = "Allow alarms & reminders for this app in Android settings. Otherwise the clock may update a few minutes late.",
            exactButton = "Open settings",
            footer = "The widget refreshes itself every minute.",
        )

        fun of(language: AppLanguage): Strings = when (language) {
            AppLanguage.BENGALI -> Bengali
            AppLanguage.ENGLISH -> English
        }
    }
}
