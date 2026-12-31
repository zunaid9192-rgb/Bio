package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bioPrefsStore: DataStore<Preferences> by preferencesDataStore(name = "biobeans_prefs")

data class BioPrefsState(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val isGuest: Boolean = false,
    val profilePhotoPath: String = "",
    val studentClass: String = "Class 9–10 (SSC)",
    val schoolOrBatch: String = "",
    val bioLine: String = "",
    val language: AppLang = AppLang.BN,
    val darkTheme: Boolean = true,
    val liteMode: Boolean = false,
    val dailyGoalHours: Int = 2,
    val studiedMinutesToday: Int = 45,
    val streakDays: Int = 4,
    val xpPoints: Int = 340,
    val negativeMarking: Boolean = false,
    val bookmarkedChapters: Set<Int> = setOf(2, 4),
    val completedChapters: Set<Int> = emptySet(),
    val completedLabs: Set<String> = emptySet(),
    val activeWeekMask: Int = 0b0101111
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID = stringPreferencesKey("user_id")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val PROFILE_PHOTO = stringPreferencesKey("profile_photo")
        val STUDENT_CLASS = stringPreferencesKey("student_class")
        val SCHOOL_BATCH = stringPreferencesKey("school_batch")
        val BIO_LINE = stringPreferencesKey("bio_line")
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LITE_MODE = booleanPreferencesKey("lite_mode")
        val DAILY_GOAL_HOURS = intPreferencesKey("daily_goal_hours")
        val STUDIED_MINUTES_TODAY = intPreferencesKey("studied_minutes_today")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val XP_POINTS = intPreferencesKey("xp_points")
        val NEGATIVE_MARKING = booleanPreferencesKey("negative_marking")
        val BOOKMARKS = stringSetPreferencesKey("bookmarks")
        val COMPLETED_CHAPTERS = stringSetPreferencesKey("completed_chapters")
        val COMPLETED_LABS = stringSetPreferencesKey("completed_labs")
    }

    val prefsFlow: Flow<BioPrefsState> = context.bioPrefsStore.data.map { p ->
        BioPrefsState(
            isLoggedIn = p[Keys.IS_LOGGED_IN] ?: false,
            userId = p[Keys.USER_ID] ?: "",
            displayName = p[Keys.DISPLAY_NAME] ?: "",
            email = p[Keys.EMAIL] ?: "",
            isGuest = p[Keys.IS_GUEST] ?: false,
            profilePhotoPath = p[Keys.PROFILE_PHOTO] ?: "",
            studentClass = p[Keys.STUDENT_CLASS] ?: "Class 9–10 (SSC)",
            schoolOrBatch = p[Keys.SCHOOL_BATCH] ?: "",
            bioLine = p[Keys.BIO_LINE] ?: "",
            language = AppLang.fromCode(p[Keys.LANGUAGE]),
            darkTheme = p[Keys.DARK_THEME] ?: true,
            liteMode = p[Keys.LITE_MODE] ?: false,
            dailyGoalHours = (p[Keys.DAILY_GOAL_HOURS] ?: 2).coerceIn(1, 6),
            studiedMinutesToday = p[Keys.STUDIED_MINUTES_TODAY] ?: 45,
            streakDays = p[Keys.STREAK_DAYS] ?: 4,
            xpPoints = p[Keys.XP_POINTS] ?: 340,
            negativeMarking = p[Keys.NEGATIVE_MARKING] ?: false,
            bookmarkedChapters = p[Keys.BOOKMARKS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: setOf(2, 4),
            completedChapters = p[Keys.COMPLETED_CHAPTERS]?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet(),
            completedLabs = p[Keys.COMPLETED_LABS] ?: emptySet()
        )
    }

    suspend fun saveSession(userId: String, name: String, email: String, isGuest: Boolean) {
        context.bioPrefsStore.edit { p ->
            p[Keys.IS_LOGGED_IN] = true
            p[Keys.USER_ID] = userId
            p[Keys.DISPLAY_NAME] = name
            p[Keys.EMAIL] = email
            p[Keys.IS_GUEST] = isGuest
        }
    }

    suspend fun updateProfile(name: String, studentClass: String, school: String, bio: String) {
        context.bioPrefsStore.edit { p ->
            if (name.isNotBlank()) p[Keys.DISPLAY_NAME] = name.trim()
            p[Keys.STUDENT_CLASS] = studentClass.trim().ifBlank { "Class 9–10 (SSC)" }
            p[Keys.SCHOOL_BATCH] = school.trim()
            p[Keys.BIO_LINE] = bio.trim()
        }
    }

    suspend fun setProfilePhotoPath(path: String) {
        context.bioPrefsStore.edit { it[Keys.PROFILE_PHOTO] = path }
    }

    suspend fun logout() {
        context.bioPrefsStore.edit { p ->
            p[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun setLanguage(lang: AppLang) {
        context.bioPrefsStore.edit { it[Keys.LANGUAGE] = lang.code }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.bioPrefsStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun setLiteMode(lite: Boolean) {
        context.bioPrefsStore.edit { it[Keys.LITE_MODE] = lite }
    }

    suspend fun setDailyGoalHours(hours: Int) {
        context.bioPrefsStore.edit { it[Keys.DAILY_GOAL_HOURS] = hours.coerceIn(1, 6) }
    }

    suspend fun addStudiedMinutes(minutes: Int) {
        context.bioPrefsStore.edit { p ->
            val current = p[Keys.STUDIED_MINUTES_TODAY] ?: 45
            p[Keys.STUDIED_MINUTES_TODAY] = current + minutes
        }
    }

    suspend fun addXp(delta: Int) {
        context.bioPrefsStore.edit { p ->
            val current = p[Keys.XP_POINTS] ?: 340
            p[Keys.XP_POINTS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun setNegativeMarking(enabled: Boolean) {
        context.bioPrefsStore.edit { it[Keys.NEGATIVE_MARKING] = enabled }
    }

    suspend fun toggleBookmark(chapterId: Int) {
        context.bioPrefsStore.edit { p ->
            val current = p[Keys.BOOKMARKS]?.toMutableSet() ?: mutableSetOf("2", "4")
            val key = chapterId.toString()
            if (!current.add(key)) current.remove(key)
            p[Keys.BOOKMARKS] = current
        }
    }

    suspend fun toggleCompletedChapter(chapterId: Int) {
        context.bioPrefsStore.edit { p ->
            val current = p[Keys.COMPLETED_CHAPTERS]?.toMutableSet() ?: mutableSetOf()
            val key = chapterId.toString()
            if (!current.add(key)) current.remove(key)
            p[Keys.COMPLETED_CHAPTERS] = current
        }
    }

    suspend fun markLabCompleted(labId: String) {
        context.bioPrefsStore.edit { p ->
            val current = p[Keys.COMPLETED_LABS]?.toMutableSet() ?: mutableSetOf()
            current.add(labId)
            p[Keys.COMPLETED_LABS] = current
        }
    }

    suspend fun restoreStats(
        xp: Int,
        streak: Int,
        goalHours: Int,
        studiedMin: Int,
        bookmarks: Set<Int>,
        completedChapters: Set<Int> = emptySet(),
        studentClass: String = "",
        school: String = "",
        bio: String = ""
    ) {
        context.bioPrefsStore.edit { p ->
            p[Keys.XP_POINTS] = xp
            p[Keys.STREAK_DAYS] = streak
            p[Keys.DAILY_GOAL_HOURS] = goalHours.coerceIn(1, 6)
            p[Keys.STUDIED_MINUTES_TODAY] = studiedMin
            p[Keys.BOOKMARKS] = bookmarks.map { it.toString() }.toSet()
            p[Keys.COMPLETED_CHAPTERS] = completedChapters.map { it.toString() }.toSet()
            if (studentClass.isNotBlank()) p[Keys.STUDENT_CLASS] = studentClass
            if (school.isNotBlank()) p[Keys.SCHOOL_BATCH] = school
            if (bio.isNotBlank()) p[Keys.BIO_LINE] = bio
        }
    }
}
