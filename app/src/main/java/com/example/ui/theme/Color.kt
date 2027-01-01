package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Iconic Discord Brand Colors
val Blurple = Color(0xFF5865F2)
val BlurpleDark = Color(0xFF4752C4)
val BlurpleSoft = Color(0xFF949CF7)
val DiscordIndigoTop = Color(0xFF131852)
val DiscordIndigoMid = Color(0xFF2834B8)
val DiscordIndigoDeep = Color(0xFF0E123B)
val StatusOnline = Color(0xFF23A55A)
val StatusIdle = Color(0xFFF0B232)
val StatusDnd = Color(0xFFF23F43)
val StatusOffline = Color(0xFF80848E)
val NitroPink = Color(0xFFFF73FA)
val BoostPurple = Color(0xFF9B59B6)
val LinkBlue = Color(0xFF00A8FC)
val MentionBgDark = Color(0x335865F2)
val MentionBgLight = Color(0x1F5865F2)
val MentionChipTextDark = Color(0xFFC9CDFB)
val MentionChipTextLight = Color(0xFF4752C4)
val MentionAccent = Color(0xFF5865F2)
val SpoilerDark = Color(0xFF1E1F22)
val SpoilerLight = Color(0xFFD1D3D7)

// Dark (Ash) - Authentic Discord Mobile Palette
val AshRail = Color(0xFF141517)
val AshNavBar = Color(0xFF1C1D22)
val AshSidebar = Color(0xFF202227)
val AshSurface = Color(0xFF2B2D31)
val AshChatSurface = Color(0xFF1C1D22)
val AshSheetSurface = Color(0xFF232428)
val AshCard = Color(0xFF2A2B30)
val AshElevated = Color(0xFF32343A)
val AshHover = Color(0xFF3B3D44)
val AshDivider = Color(0xFF33353C)
val AshTextPrimary = Color(0xFFF2F3F5)
val AshTextSecondary = Color(0xFFB5BAC1)
val AshTextMuted = Color(0xFF8E929B)

// Midnight (AMOLED)
val MidnightRail = Color(0xFF000000)
val MidnightNavBar = Color(0xFF060607)
val MidnightSidebar = Color(0xFF0E0F12)
val MidnightSurface = Color(0xFF141519)
val MidnightChatSurface = Color(0xFF050506)
val MidnightSheetSurface = Color(0xFF111215)
val MidnightCard = Color(0xFF191A1F)
val MidnightElevated = Color(0xFF202227)
val MidnightHover = Color(0xFF292B32)
val MidnightDivider = Color(0xFF22242A)
val MidnightTextPrimary = Color(0xFFF2F3F5)
val MidnightTextSecondary = Color(0xFFB5BAC1)
val MidnightTextMuted = Color(0xFF80848E)

// Light
val LightRail = Color(0xFFE3E5E8)
val LightNavBar = Color(0xFFF2F3F5)
val LightSidebar = Color(0xFFF2F3F5)
val LightSurface = Color(0xFFFFFFFF)
val LightChatSurface = Color(0xFFFFFFFF)
val LightSheetSurface = Color(0xFFFAFAFC)
val LightCard = Color(0xFFEBEDEF)
val LightElevated = Color(0xFFE3E5E8)
val LightHover = Color(0xFFD9DCE0)
val LightDivider = Color(0xFFDDE0E4)
val LightTextPrimary = Color(0xFF060607)
val LightTextSecondary = Color(0xFF4E5058)
val LightTextMuted = Color(0xFF6D6F78)

@Immutable
data class ConcordColors(
    val railBackground: Color,
    val navBarBackground: Color,
    val sidebarBackground: Color,
    val chatBackground: Color,
    val headerBackground: Color,
    val sheetBackground: Color,
    val cardBackground: Color,
    val inputBackground: Color,
    val elevatedSurface: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val brand: Color,
    val brandPressed: Color,
    val mentionBackground: Color,
    val mentionChipText: Color,
    val mentionBorder: Color,
    val reactionActiveBg: Color,
    val spoilerHiddenBg: Color,
    val online: Color,
    val idle: Color,
    val dnd: Color,
    val offline: Color,
    val link: Color,
    val isDark: Boolean,
)

val AshConcordColors = ConcordColors(
    railBackground = AshRail,
    navBarBackground = AshNavBar,
    sidebarBackground = AshSidebar,
    chatBackground = AshChatSurface,
    headerBackground = AshNavBar,
    sheetBackground = AshSheetSurface,
    cardBackground = AshCard,
    inputBackground = AshElevated,
    elevatedSurface = AshHover,
    divider = AshDivider,
    textPrimary = AshTextPrimary,
    textSecondary = AshTextSecondary,
    textMuted = AshTextMuted,
    brand = Blurple,
    brandPressed = BlurpleDark,
    mentionBackground = MentionBgDark,
    mentionChipText = MentionChipTextDark,
    mentionBorder = MentionAccent,
    reactionActiveBg = Color(0xFF313561),
    spoilerHiddenBg = SpoilerDark,
    online = StatusOnline,
    idle = StatusIdle,
    dnd = StatusDnd,
    offline = StatusOffline,
    link = LinkBlue,
    isDark = true,
)

val MidnightConcordColors = ConcordColors(
    railBackground = MidnightRail,
    navBarBackground = MidnightNavBar,
    sidebarBackground = MidnightSidebar,
    chatBackground = MidnightChatSurface,
    headerBackground = MidnightNavBar,
    sheetBackground = MidnightSheetSurface,
    cardBackground = MidnightCard,
    inputBackground = MidnightElevated,
    elevatedSurface = MidnightHover,
    divider = MidnightDivider,
    textPrimary = MidnightTextPrimary,
    textSecondary = MidnightTextSecondary,
    textMuted = MidnightTextMuted,
    brand = Blurple,
    brandPressed = BlurpleDark,
    mentionBackground = MentionBgDark,
    mentionChipText = MentionChipTextDark,
    mentionBorder = MentionAccent,
    reactionActiveBg = Color(0xFF282B52),
    spoilerHiddenBg = Color(0xFF1A1B1E),
    online = StatusOnline,
    idle = StatusIdle,
    dnd = StatusDnd,
    offline = StatusOffline,
    link = LinkBlue,
    isDark = true,
)

val LightConcordColors = ConcordColors(
    railBackground = LightRail,
    navBarBackground = LightNavBar,
    sidebarBackground = LightSidebar,
    chatBackground = LightChatSurface,
    headerBackground = LightSurface,
    sheetBackground = LightSheetSurface,
    cardBackground = LightCard,
    inputBackground = LightElevated,
    elevatedSurface = LightHover,
    divider = LightDivider,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    brand = Blurple,
    brandPressed = BlurpleDark,
    mentionBackground = MentionBgLight,
    mentionChipText = MentionChipTextLight,
    mentionBorder = MentionAccent,
    reactionActiveBg = Color(0xFFE0E3FF),
    spoilerHiddenBg = SpoilerLight,
    online = StatusOnline,
    idle = StatusIdle,
    dnd = StatusDnd,
    offline = StatusOffline,
    link = Color(0xFF006CE7),
    isDark = false,
)

fun statusColor(status: String): Color = when (status.lowercase()) {
    "online" -> StatusOnline
    "idle" -> StatusIdle
    "dnd" -> StatusDnd
    else -> StatusOffline
}

fun parseHexColor(hex: String, fallback: Color = Blurple): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val colorLong = when (cleaned.length) {
            6 -> "FF$cleaned".toLong(16)
            8 -> cleaned.toLong(16)
            else -> return fallback
        }
        Color(colorLong)
    } catch (_: Exception) {
        fallback
    }
}
