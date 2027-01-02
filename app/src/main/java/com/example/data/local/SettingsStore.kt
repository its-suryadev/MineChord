package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.GlassBlurLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sargamDataStore by preferencesDataStore(name = "sargam_settings")

class SettingsStore(private val context: Context) {

    val apiBaseUrl: Flow<String> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_API_BASE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_API_BASE_URL
    }

    // Always download songs in low-MB 48kbps mode
    val downloadQuality: Flow<String> = context.sargamDataStore.data.map {
        DEFAULT_DOWNLOAD_QUALITY
    }

    val glassBlurLevel: Flow<GlassBlurLevel> = context.sargamDataStore.data.map { prefs ->
        GlassBlurLevel.fromName(prefs[KEY_GLASS_BLUR_LEVEL])
    }

    val voiceChangerEnabled: Flow<Boolean> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_VOICE_CHANGER_ENABLED] ?: false
    }

    val dynamicIslandEnabled: Flow<Boolean> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_DYNAMIC_ISLAND_ENABLED] ?: true
    }

    val hasCompletedOnboarding: Flow<Boolean> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_DONE] ?: false
    }

    val preferredLanguages: Flow<Set<String>> = context.sargamDataStore.data.map { prefs ->
        val raw = prefs[KEY_PREFERRED_LANGUAGES].orEmpty()
        raw.split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet()
            .ifEmpty { setOf(DEFAULT_LANGUAGE) }
    }

    val preferredCountry: Flow<String> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_PREFERRED_COUNTRY]?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
            ?: DEFAULT_COUNTRY
    }

    suspend fun setApiBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_API_BASE_URL] = normalized
        }
    }

    suspend fun resetApiBaseUrl() {
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_API_BASE_URL] = DEFAULT_API_BASE_URL
        }
    }

    suspend fun setDownloadQuality(@Suppress("UNUSED_PARAMETER") quality: String) {
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_DOWNLOAD_QUALITY] = DEFAULT_DOWNLOAD_QUALITY
        }
    }

    suspend fun setGlassBlurLevel(level: GlassBlurLevel) {
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_GLASS_BLUR_LEVEL] = level.name
        }
    }

    suspend fun setVoiceChangerEnabled(enabled: Boolean) {
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_VOICE_CHANGER_ENABLED] = enabled
        }
    }

    suspend fun setDynamicIslandEnabled(enabled: Boolean) {
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_DYNAMIC_ISLAND_ENABLED] = enabled
        }
    }

    suspend fun saveMusicPreferences(languages: Set<String>, countryCode: String) {
        val cleanLangs = languages.map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .ifEmpty { listOf(DEFAULT_LANGUAGE) }
            .joinToString(",")
        val cleanCountry = countryCode.trim().lowercase().ifBlank { DEFAULT_COUNTRY }
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_PREFERRED_LANGUAGES] = cleanLangs
            prefs[KEY_PREFERRED_COUNTRY] = cleanCountry
            prefs[KEY_ONBOARDING_DONE] = true
        }
    }

    companion object {
        const val DEFAULT_API_BASE_URL = "https://saavnx.vercel.app"
        const val DEFAULT_DOWNLOAD_QUALITY = "48kbps"
        const val DEFAULT_LANGUAGE = "hindi"
        const val DEFAULT_COUNTRY = "in"
        val SUPPORTED_DOWNLOAD_QUALITIES = listOf("48kbps")
        private val KEY_API_BASE_URL = stringPreferencesKey("api_base_url")
        private val KEY_DOWNLOAD_QUALITY = stringPreferencesKey("download_quality")
        private val KEY_GLASS_BLUR_LEVEL = stringPreferencesKey("glass_blur_level")
        private val KEY_VOICE_CHANGER_ENABLED = booleanPreferencesKey("voice_changer_enabled")
        private val KEY_DYNAMIC_ISLAND_ENABLED = booleanPreferencesKey("dynamic_island_enabled")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_PREFERRED_LANGUAGES = stringPreferencesKey("preferred_languages")
        private val KEY_PREFERRED_COUNTRY = stringPreferencesKey("preferred_country")

        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isBlank()) return DEFAULT_API_BASE_URL
            return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
        }
    }
}
