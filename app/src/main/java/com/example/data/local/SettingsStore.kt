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

    val downloadQuality: Flow<String> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_DOWNLOAD_QUALITY]?.takeIf { it in SUPPORTED_DOWNLOAD_QUALITIES }
            ?: DEFAULT_DOWNLOAD_QUALITY
    }

    val glassBlurLevel: Flow<GlassBlurLevel> = context.sargamDataStore.data.map { prefs ->
        GlassBlurLevel.fromName(prefs[KEY_GLASS_BLUR_LEVEL])
    }

    val voiceChangerEnabled: Flow<Boolean> = context.sargamDataStore.data.map { prefs ->
        prefs[KEY_VOICE_CHANGER_ENABLED] ?: false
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

    suspend fun setDownloadQuality(quality: String) {
        val valid = quality.takeIf { it in SUPPORTED_DOWNLOAD_QUALITIES } ?: DEFAULT_DOWNLOAD_QUALITY
        context.sargamDataStore.edit { prefs ->
            prefs[KEY_DOWNLOAD_QUALITY] = valid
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

    companion object {
        const val DEFAULT_API_BASE_URL = "https://saavnx.vercel.app"
        const val DEFAULT_DOWNLOAD_QUALITY = "96kbps"
        val SUPPORTED_DOWNLOAD_QUALITIES = listOf("48kbps", "96kbps", "160kbps", "320kbps")
        private val KEY_API_BASE_URL = stringPreferencesKey("api_base_url")
        private val KEY_DOWNLOAD_QUALITY = stringPreferencesKey("download_quality")
        private val KEY_GLASS_BLUR_LEVEL = stringPreferencesKey("glass_blur_level")
        private val KEY_VOICE_CHANGER_ENABLED = booleanPreferencesKey("voice_changer_enabled")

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
