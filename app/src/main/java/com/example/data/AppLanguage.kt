package com.example.data

enum class AppLang(val code: String, val label: String) {
    BN("bn", "বাংলা"),
    EN("en", "EN");

    companion object {
        fun fromCode(code: String?): AppLang = if (code == "en") EN else BN
    }
}

data class BiText(val bn: String, val en: String) {
    fun get(lang: AppLang): String = if (lang == AppLang.BN) bn else en
}

fun L(lang: AppLang, bn: String, en: String): String = if (lang == AppLang.BN) bn else en

const val MANDATORY_CREDIT = "This app made by Md Shadman Zunaid Nahin = মোঃ শাদমান জুনাইদ নাহিন"
const val APP_NAME = "BioBeans"
const val APP_SUBTITLE = "Interactive 3D Biology Universe"
