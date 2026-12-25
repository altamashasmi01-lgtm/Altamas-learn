package com.example.data

import android.content.Context
import com.example.ui.theme.AppThemeMode

class PreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("adhyayan_local_store", Context.MODE_PRIVATE)

    fun isHindi(): Boolean = prefs.getBoolean(KEY_IS_HINDI, true)
    fun setHindi(hindi: Boolean) {
        prefs.edit().putBoolean(KEY_IS_HINDI, hindi).apply()
    }

    fun getThemeMode(): AppThemeMode = AppThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, null))
    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
    }

    fun getContinueReading(): ContinueReadingRecord? {
        val cls = prefs.getInt(KEY_LAST_CLASS, -1)
        val subj = prefs.getString(KEY_LAST_SUBJECT, null) ?: return null
        val num = prefs.getInt(KEY_LAST_ADHYAY, -1)
        if (cls !in listOf(11, 12) || num < 1) return null
        return ContinueReadingRecord(
            classNumber = cls,
            subjectKey = subj,
            adhyayNumber = num,
            tabIndex = prefs.getInt(KEY_LAST_TAB, 0),
            timestampMs = prefs.getLong(KEY_LAST_TS, 0L),
        )
    }

    fun saveContinueReading(classNumber: Int, subjectKey: String, adhyayNumber: Int, tabIndex: Int) {
        prefs.edit()
            .putInt(KEY_LAST_CLASS, classNumber)
            .putString(KEY_LAST_SUBJECT, subjectKey)
            .putInt(KEY_LAST_ADHYAY, adhyayNumber)
            .putInt(KEY_LAST_TAB, tabIndex)
            .putLong(KEY_LAST_TS, System.currentTimeMillis())
            .apply()
    }

    fun getBestQuizScore(chapterKey: String): Int =
        prefs.getInt("quiz_best_$chapterKey", -1)

    fun saveQuizScore(chapterKey: String, score: Int) {
        val prev = getBestQuizScore(chapterKey)
        if (score > prev) {
            prefs.edit().putInt("quiz_best_$chapterKey", score).apply()
        }
    }

    fun getUserSession(): UserSession {
        val role = UserRole.fromKey(prefs.getString(KEY_AUTH_ROLE, null))
        if (role == UserRole.GUEST) return UserSession()
        return UserSession(
            role = role,
            name = prefs.getString(KEY_AUTH_NAME, "") ?: "",
            studentClass = prefs.getInt(KEY_AUTH_CLASS, 12).takeIf { it in listOf(11, 12) } ?: 12,
            studentId = prefs.getString(KEY_AUTH_ID, "") ?: "",
        )
    }

    fun saveStudentSession(name: String, studentClass: Int, studentId: String) {
        prefs.edit()
            .putString(KEY_AUTH_ROLE, UserRole.STUDENT.name)
            .putString(KEY_AUTH_NAME, name.trim())
            .putInt(KEY_AUTH_CLASS, if (studentClass == 11) 11 else 12)
            .putString(KEY_AUTH_ID, studentId.trim())
            .apply()
    }

    fun saveAdminSession(name: String = "Admin") {
        prefs.edit()
            .putString(KEY_AUTH_ROLE, UserRole.ADMIN.name)
            .putString(KEY_AUTH_NAME, name.trim().ifEmpty { "Admin" })
            .apply()
    }

    fun logoutSession() {
        prefs.edit()
            .remove(KEY_AUTH_ROLE)
            .remove(KEY_AUTH_NAME)
            .remove(KEY_AUTH_CLASS)
            .remove(KEY_AUTH_ID)
            .apply()
    }

    fun verifyAdminPassword(input: String): Boolean {
        val normalized = input
            .trim()
            .replace('\u2019', '\'')
            .replace('\u2018', '\'')
            .replace('\u02BC', '\'')
        return normalized == ADMIN_PASSCODE
    }

    companion object {
        private const val KEY_IS_HINDI = "is_hindi"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LAST_CLASS = "last_class"
        private const val KEY_LAST_SUBJECT = "last_subject"
        private const val KEY_LAST_ADHYAY = "last_adhyay"
        private const val KEY_LAST_TAB = "last_tab"
        private const val KEY_LAST_TS = "last_ts"
        private const val KEY_AUTH_ROLE = "auth_role"
        private const val KEY_AUTH_NAME = "auth_name"
        private const val KEY_AUTH_CLASS = "auth_class"
        private const val KEY_AUTH_ID = "auth_id"
        private const val ADMIN_PASSCODE = "Allah ta'ala"
    }
}

