package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class DiscordInvitePreview(
    val code: String,
    val guildId: String,
    val name: String,
    val description: String,
    val iconUrl: String,
    val memberCount: Int,
    val onlineCount: Int,
    val channelName: String,
    val channelType: Int,
)

object DiscordInviteImporter {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val inviteRegex = Regex(
        """(?:https?://)?(?:www\.)?(?:discord\.gg|discord(?:app)?\.com/invite)/([a-zA-Z0-9\-]+)"""
    )

    fun extractInviteCode(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return null
        val match = inviteRegex.find(trimmed)
        val candidate = match?.groupValues?.getOrNull(1)
            ?: trimmed.substringBefore("?").substringBefore("#").substringBefore("/")
        return candidate.takeIf { it.matches(Regex("^[a-zA-Z0-9\\-]{2,32}$")) }
    }

    suspend fun fetchInvite(rawInput: String): Result<DiscordInvitePreview> = withContext(Dispatchers.IO) {
        val code = extractInviteCode(rawInput)
            ?: return@withContext Result.failure(IllegalArgumentException("Enter a valid discord.gg link or invite code."))

        val request = Request.Builder()
            .url("https://discord.com/api/v10/invites/$code?with_counts=true")
            .header("Accept", "application/json")
            .header("User-Agent", "ConcordApp/1.0")
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> {
                        val body = response.body?.string().orEmpty()
                        val root = JSONObject(body)
                        val guild = root.optJSONObject("guild")
                            ?: throw IllegalArgumentException("This invite does not point to a Discord server.")
                        val guildId = guild.optString("id")
                        val iconHash = guild.optString("icon")
                        val iconUrl = if (guildId.isNotBlank() && iconHash.isNotBlank() && iconHash != "null") {
                            "https://cdn.discordapp.com/icons/$guildId/$iconHash.png?size=256"
                        } else ""
                        val channel = root.optJSONObject("channel")
                        DiscordInvitePreview(
                            code = root.optString("code", code),
                            guildId = guildId,
                            name = guild.optString("name").ifBlank { "Imported Discord Server" }.take(64),
                            description = guild.optString("description").let {
                                if (it == "null") "" else it
                            }.take(300),
                            iconUrl = iconUrl,
                            memberCount = root.optInt("approximate_member_count", 0),
                            onlineCount = root.optInt("approximate_presence_count", 0),
                            channelName = channel?.optString("name")?.takeIf { it.isNotBlank() && it != "null" } ?: "",
                            channelType = channel?.optInt("type", 0) ?: 0,
                        )
                    }
                    404 -> throw IllegalArgumentException("Discord invite not found or expired.")
                    429 -> throw IllegalArgumentException("Discord rate limit hit. Try again in a moment.")
                    else -> throw IllegalArgumentException("Could not load invite (HTTP ${response.code}).")
                }
            }
        }
    }
}
