package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ConcordThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.concordPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "concord_prefs")

data class NameStyleConfig(
    val fontId: String = "sans",
    val paletteId: String = "default",
    val bold: Boolean = true,
    val italic: Boolean = false,
    val uppercase: Boolean = false,
    val glow: Boolean = false,
    val letterSpacing: Float = 0f,
) {
    fun encode(): String = listOf(
        fontId,
        paletteId,
        if (bold) "1" else "0",
        if (italic) "1" else "0",
        if (uppercase) "1" else "0",
        if (glow) "1" else "0",
        String.format(java.util.Locale.US, "%.2f", letterSpacing),
    ).joinToString("|")

    companion object {
        fun decode(raw: String): NameStyleConfig {
            if (!raw.contains("|")) {
                return when (raw) {
                    "serif" -> NameStyleConfig(fontId = "playfair", bold = true)
                    "mono" -> NameStyleConfig(fontId = "jetbrains", bold = true, letterSpacing = 0.8f)
                    "italic" -> NameStyleConfig(fontId = "playfair", bold = true, italic = true)
                    "blurple" -> NameStyleConfig(fontId = "space", paletteId = "blurple", bold = true, glow = true)
                    "sunset" -> NameStyleConfig(fontId = "fredoka", paletteId = "sunset", bold = true)
                    "mint" -> NameStyleConfig(fontId = "orbitron", paletteId = "aurora", bold = true, letterSpacing = 1f)
                    else -> NameStyleConfig()
                }
            }
            val p = raw.split("|")
            return NameStyleConfig(
                fontId = p.getOrNull(0).orEmpty().ifBlank { "sans" },
                paletteId = p.getOrNull(1).orEmpty().ifBlank { "default" },
                bold = p.getOrNull(2) != "0",
                italic = p.getOrNull(3) == "1",
                uppercase = p.getOrNull(4) == "1",
                glow = p.getOrNull(5) == "1",
                letterSpacing = p.getOrNull(6)?.toFloatOrNull()?.coerceIn(-1f, 5f) ?: 0f,
            )
        }
    }
}

data class AppPreferences(
    val themeMode: ConcordThemeMode = ConcordThemeMode.DARK,
    val compactMode: Boolean = false,
    val messageFontScale: Float = 1.0f,
    val noiseSuppression: Boolean = true,
    val pushToTalk: Boolean = false,
    val inputSensitivity: Float = 0.25f,
    val mentionAlerts: Boolean = true,
    val dmAlerts: Boolean = true,
    val allowServerDms: Boolean = true,
    val readReceipts: Boolean = true,
    val explicitFilter: Boolean = true,
    val nameStyle: String = NameStyleConfig().encode(),
    val boardNote: String = "",
    val wishlistRaw: String = "",
    val recapSeen: Boolean = false,
    val cleanedStarterServers: Boolean = false,
    val typingIndicator: Boolean = true,
    val hideMutedChannels: Boolean = false,
    val localAvatarPath: String = "",
    val localBannerPath: String = "",
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COMPACT_MODE = booleanPreferencesKey("compact_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val NOISE_SUPPRESSION = booleanPreferencesKey("noise_suppression")
        val PUSH_TO_TALK = booleanPreferencesKey("push_to_talk")
        val INPUT_SENSITIVITY = floatPreferencesKey("input_sensitivity")
        val MENTION_ALERTS = booleanPreferencesKey("mention_alerts")
        val DM_ALERTS = booleanPreferencesKey("dm_alerts")
        val ALLOW_SERVER_DMS = booleanPreferencesKey("allow_server_dms")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
        val EXPLICIT_FILTER = booleanPreferencesKey("explicit_filter")
        val NAME_STYLE = stringPreferencesKey("name_style")
        val BOARD_NOTE = stringPreferencesKey("board_note")
        val WISHLIST_RAW = stringPreferencesKey("wishlist_raw")
        val RECAP_SEEN = booleanPreferencesKey("recap_seen")
        val CLEANED_STARTER_SERVERS = booleanPreferencesKey("cleaned_starter_servers_v1")
        val TYPING_INDICATOR = booleanPreferencesKey("typing_indicator")
        val HIDE_MUTED_CHANNELS = booleanPreferencesKey("hide_muted_channels")
        val LOCAL_AVATAR_PATH = stringPreferencesKey("local_avatar_path")
        val LOCAL_BANNER_PATH = stringPreferencesKey("local_banner_path")
    }

    val preferences: Flow<AppPreferences> = context.applicationContext.concordPrefsDataStore.data.map { prefs ->
        val modeRaw = prefs[Keys.THEME_MODE] ?: ConcordThemeMode.DARK.name
        val mode = enumValues<ConcordThemeMode>().firstOrNull { it.name == modeRaw } ?: ConcordThemeMode.DARK
        AppPreferences(
            themeMode = mode,
            compactMode = prefs[Keys.COMPACT_MODE] ?: false,
            messageFontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            noiseSuppression = prefs[Keys.NOISE_SUPPRESSION] ?: true,
            pushToTalk = prefs[Keys.PUSH_TO_TALK] ?: false,
            inputSensitivity = prefs[Keys.INPUT_SENSITIVITY] ?: 0.25f,
            mentionAlerts = prefs[Keys.MENTION_ALERTS] ?: true,
            dmAlerts = prefs[Keys.DM_ALERTS] ?: true,
            allowServerDms = prefs[Keys.ALLOW_SERVER_DMS] ?: true,
            readReceipts = prefs[Keys.READ_RECEIPTS] ?: true,
            explicitFilter = prefs[Keys.EXPLICIT_FILTER] ?: true,
            nameStyle = prefs[Keys.NAME_STYLE] ?: NameStyleConfig().encode(),
            boardNote = prefs[Keys.BOARD_NOTE] ?: "",
            wishlistRaw = prefs[Keys.WISHLIST_RAW] ?: "",
            recapSeen = prefs[Keys.RECAP_SEEN] ?: false,
            cleanedStarterServers = prefs[Keys.CLEANED_STARTER_SERVERS] ?: false,
            typingIndicator = prefs[Keys.TYPING_INDICATOR] ?: true,
            hideMutedChannels = prefs[Keys.HIDE_MUTED_CHANNELS] ?: false,
            localAvatarPath = prefs[Keys.LOCAL_AVATAR_PATH] ?: "",
            localBannerPath = prefs[Keys.LOCAL_BANNER_PATH] ?: "",
        )
    }

    suspend fun setThemeMode(mode: ConcordThemeMode) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCompactMode(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.COMPACT_MODE] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.3f) }
    }

    suspend fun setNoiseSuppression(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.NOISE_SUPPRESSION] = enabled }
    }

    suspend fun setPushToTalk(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.PUSH_TO_TALK] = enabled }
    }

    suspend fun setInputSensitivity(value: Float) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.INPUT_SENSITIVITY] = value.coerceIn(0.05f, 0.9f) }
    }

    suspend fun setMentionAlerts(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.MENTION_ALERTS] = enabled }
    }

    suspend fun setDmAlerts(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.DM_ALERTS] = enabled }
    }

    suspend fun setAllowServerDms(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.ALLOW_SERVER_DMS] = enabled }
    }

    suspend fun setReadReceipts(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.READ_RECEIPTS] = enabled }
    }

    suspend fun setExplicitFilter(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.EXPLICIT_FILTER] = enabled }
    }

    suspend fun setNameStyle(style: String) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.NAME_STYLE] = style.take(80) }
    }

    suspend fun setBoardNote(note: String) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.BOARD_NOTE] = note.take(280) }
    }

    suspend fun setWishlistRaw(raw: String) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.WISHLIST_RAW] = raw.take(1000) }
    }

    suspend fun setRecapSeen(seen: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.RECAP_SEEN] = seen }
    }

    suspend fun setCleanedStarterServers(cleaned: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.CLEANED_STARTER_SERVERS] = cleaned }
    }

    suspend fun setTypingIndicator(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.TYPING_INDICATOR] = enabled }
    }

    suspend fun setHideMutedChannels(enabled: Boolean) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.HIDE_MUTED_CHANNELS] = enabled }
    }

    suspend fun setLocalAvatarPath(path: String) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.LOCAL_AVATAR_PATH] = path.take(500) }
    }

    suspend fun setLocalBannerPath(path: String) {
        context.applicationContext.concordPrefsDataStore.edit { it[Keys.LOCAL_BANNER_PATH] = path.take(500) }
    }

    suspend fun resetPreferences() {
        context.applicationContext.concordPrefsDataStore.edit { prefs ->
            val cleaned = prefs[Keys.CLEANED_STARTER_SERVERS] ?: true
            val avatar = prefs[Keys.LOCAL_AVATAR_PATH] ?: ""
            val banner = prefs[Keys.LOCAL_BANNER_PATH] ?: ""
            prefs.clear()
            prefs[Keys.CLEANED_STARTER_SERVERS] = cleaned
            prefs[Keys.LOCAL_AVATAR_PATH] = avatar
            prefs[Keys.LOCAL_BANNER_PATH] = banner
        }
    }
}
