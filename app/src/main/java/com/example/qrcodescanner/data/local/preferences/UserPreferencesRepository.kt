package com.example.qrcodescanner.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "aperture_user_prefs")

class UserPreferencesRepository(private val context: Context) {

    companion object {
        private const val SYNC_PREFS = "aperture_sync_prefs"
        private const val KEY_LANG = "sync_language"
        private const val KEY_ONBOARDING = "sync_onboarding_completed"

        fun getSavedLanguage(context: Context): String {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            return prefs.getString(KEY_LANG, "en") ?: "en"
        }

        fun saveLanguageSync(context: Context, lang: String) {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            prefs.edit().putString(KEY_LANG, lang).commit()
        }

        fun isOnboardingCompleted(context: Context): Boolean {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            return prefs.getBoolean(KEY_ONBOARDING, false)
        }

        fun setOnboardingCompletedSync(context: Context, completed: Boolean) {
            val prefs = context.getSharedPreferences(SYNC_PREFS, Context.MODE_PRIVATE)
            prefs.edit().putBoolean(KEY_ONBOARDING, completed).commit()
        }
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val ACCENT = stringPreferencesKey("accent")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val AUTO_COPY = booleanPreferencesKey("auto_copy")
        val AUTO_OPEN = booleanPreferencesKey("auto_open")
        val APP_LOCK = booleanPreferencesKey("app_lock")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val IS_PRO_ENTITLED = booleanPreferencesKey("is_pro_entitled")
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { it[Keys.LANGUAGE] ?: "en" }
    val themeFlow: Flow<String> = context.dataStore.data.map { it[Keys.THEME] ?: "DARK" }
    val accentFlow: Flow<String> = context.dataStore.data.map { it[Keys.ACCENT] ?: "#F2BD4A" }
    val hapticsFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.HAPTICS] ?: true }
    val autoCopyFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.AUTO_COPY] ?: true }
    val autoOpenFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.AUTO_OPEN] ?: false }
    val appLockFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.APP_LOCK] ?: false }
    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDING_COMPLETED] ?: false }
    val isProEntitledFlow: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_PRO_ENTITLED] ?: false }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { it[Keys.THEME] = theme }
    }

    suspend fun setAccent(accent: String) {
        context.dataStore.edit { it[Keys.ACCENT] = accent }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setAutoCopy(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_COPY] = enabled }
    }

    suspend fun setAutoOpen(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_OPEN] = enabled }
    }

    suspend fun setAppLock(enabled: Boolean) {
        context.dataStore.edit { it[Keys.APP_LOCK] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setProEntitled(entitled: Boolean) {
        context.dataStore.edit { it[Keys.IS_PRO_ENTITLED] = entitled }
    }
}
