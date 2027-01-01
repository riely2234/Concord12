package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NameStyleConfig
import com.example.ui.theme.LocalConcordColors
import java.util.Locale

data class NameFontOption(
    val id: String,
    val label: String,
    val fontFamily: FontFamily,
    val scaleFactor: Float = 1.0f,
)

data class NamePaletteOption(
    val id: String,
    val label: String,
    val colors: List<Color>?, // null = theme default textPrimary
)

data class NameStylePreset(
    val id: String,
    val label: String,
    val config: NameStyleConfig,
)

val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val PlayfairDisplayFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
val PacificoFamily = FontFamily(Font(R.font.pacifico, FontWeight.Normal))
val OrbitronFamily = FontFamily(Font(R.font.orbitron, FontWeight.Normal))
val CinzelFamily = FontFamily(Font(R.font.cinzel, FontWeight.Normal))
val PressStart2PFamily = FontFamily(Font(R.font.press_start_2p, FontWeight.Normal))
val FredokaFamily = FontFamily(Font(R.font.fredoka, FontWeight.Normal))
val UnifrakturFamily = FontFamily(Font(R.font.unifrakturmaguntia, FontWeight.Normal))

val concordNameFonts = listOf(
    NameFontOption("sans", "Classic", FontFamily.Default),
    NameFontOption("space", "Modern", SpaceGroteskFamily),
    NameFontOption("fredoka", "Rounded", FredokaFamily),
    NameFontOption("playfair", "Editorial", PlayfairDisplayFamily),
    NameFontOption("cinzel", "Royal", CinzelFamily),
    NameFontOption("orbitron", "Sci-Fi", OrbitronFamily, scaleFactor = 0.90f),
    NameFontOption("jetbrains", "Mono", JetBrainsMonoFamily, scaleFactor = 0.92f),
    NameFontOption("pacifico", "Script", PacificoFamily),
    NameFontOption("unifraktur", "Gothic", UnifrakturFamily, scaleFactor = 1.08f),
    NameFontOption("pixel", "Arcade", PressStart2PFamily, scaleFactor = 0.68f),
)

val concordNamePalettes = listOf(
    NamePaletteOption("default", "Default", null),
    NamePaletteOption("blurple", "Blurple", listOf(Color(0xFF949CF7), Color(0xFF5865F2), Color(0xFFEB459E))),
    NamePaletteOption("sunset", "Sunset", listOf(Color(0xFFFF6B6B), Color(0xFFFFA94D))),
    NamePaletteOption("aurora", "Aurora", listOf(Color(0xFF23A55A), Color(0xFF00D4FF))),
    NamePaletteOption("crimson", "Crimson", listOf(Color(0xFFFF416C), Color(0xFFFF4B2B))),
    NamePaletteOption("gold", "Gold Foil", listOf(Color(0xFFFFE259), Color(0xFFFFA751))),
    NamePaletteOption("cyber", "Cyber", listOf(Color(0xFF00F5FF), Color(0xFF8A2BE2))),
    NamePaletteOption("lime", "Neon Lime", listOf(Color(0xFF7BFF7B), Color(0xFF00D4A0))),
    NamePaletteOption("silver", "Chrome", listOf(Color(0xFFFFFFFF), Color(0xFF949BA4), Color(0xFFE3E5E8))),
    NamePaletteOption("sakura", "Sakura", listOf(Color(0xFFFF9A9E), Color(0xFFFAD0C4))),
)

val concordNamePresets = listOf(
    NameStylePreset("classic", "Classic", NameStyleConfig(fontId = "sans", paletteId = "default", bold = true)),
    NameStylePreset("blurple", "Blurple Glow", NameStyleConfig(fontId = "space", paletteId = "blurple", bold = true, glow = true)),
    NameStylePreset("royal", "Royal Gold", NameStyleConfig(fontId = "cinzel", paletteId = "gold", bold = true, uppercase = true, letterSpacing = 1.6f)),
    NameStylePreset("arcade", "8-Bit Arcade", NameStyleConfig(fontId = "pixel", paletteId = "cyber", bold = false, uppercase = true, glow = true)),
    NameStylePreset("script", "Sakura Script", NameStyleConfig(fontId = "pacifico", paletteId = "sakura", bold = false)),
    NameStylePreset("gothic", "Crimson Gothic", NameStyleConfig(fontId = "unifraktur", paletteId = "crimson", bold = false, glow = true)),
    NameStylePreset("scifi", "Orbitron", NameStyleConfig(fontId = "orbitron", paletteId = "aurora", bold = true, uppercase = true, letterSpacing = 1.8f, glow = true)),
    NameStylePreset("mono", "Hacker Mono", NameStyleConfig(fontId = "jetbrains", paletteId = "lime", bold = true, letterSpacing = 1.0f)),
)

fun findNameFont(fontId: String): NameFontOption =
    concordNameFonts.firstOrNull { it.id == fontId } ?: concordNameFonts.first()

fun findNamePalette(paletteId: String): NamePaletteOption =
    concordNamePalettes.firstOrNull { it.id == paletteId } ?: concordNamePalettes.first()

@Composable
fun StyledDisplayName(
    name: String,
    styleId: String,
    fontSize: TextUnit = 24.sp,
    modifier: Modifier = Modifier,
) {
    val cfg = NameStyleConfig.decode(styleId)
    StyledDisplayName(name = name, config = cfg, fontSize = fontSize, modifier = modifier)
}

@Composable
fun StyledDisplayName(
    name: String,
    config: NameStyleConfig,
    fontSize: TextUnit = 24.sp,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    val fontOpt = findNameFont(config.fontId)
    val paletteOpt = findNamePalette(config.paletteId)
    val displayText = if (config.uppercase) name.uppercase(Locale.getDefault()) else name
    val adjustedSize = (fontSize.value * fontOpt.scaleFactor).sp
    val shadow = if (config.glow) {
        val glowColor = paletteOpt.colors?.firstOrNull() ?: colors.brand
        Shadow(color = glowColor.copy(alpha = 0.72f), offset = Offset(0f, 0f), blurRadius = 14f)
    } else null

    val baseWeight = if (config.bold) FontWeight.Bold else FontWeight.Normal
    val baseSlant = if (config.italic) FontStyle.Italic else FontStyle.Normal

    val style = if (paletteOpt.colors != null) {
        TextStyle(
            fontSize = adjustedSize,
            fontFamily = fontOpt.fontFamily,
            fontWeight = baseWeight,
            fontStyle = baseSlant,
            letterSpacing = config.letterSpacing.sp,
            shadow = shadow,
            brush = Brush.horizontalGradient(paletteOpt.colors),
        )
    } else {
        TextStyle(
            fontSize = adjustedSize,
            fontFamily = fontOpt.fontFamily,
            fontWeight = baseWeight,
            fontStyle = baseSlant,
            letterSpacing = config.letterSpacing.sp,
            shadow = shadow,
            color = colors.textPrimary,
        )
    }
    Text(
        text = displayText,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun ThoughtBubbleStatus(
    text: String,
    isPlaceholder: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .offset(x = (-10).dp, y = (-5).dp)
                .clip(CircleShape)
                .background(colors.cardBackground)
                .border(0.5.dp, colors.divider, CircleShape),
        )
        Box(
            modifier = Modifier
                .size(14.dp)
                .offset(x = 2.dp, y = (-6).dp)
                .clip(CircleShape)
                .background(colors.cardBackground)
                .border(0.5.dp, colors.divider, CircleShape),
        )
        Surface(
            color = colors.cardBackground,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 4.dp,
            modifier = Modifier
                .border(0.5.dp, colors.divider, RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isPlaceholder) FontWeight.Medium else FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = if (isPlaceholder) colors.textMuted else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
fun ConcordBadgeTray(
    serverCount: Int,
    friendCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    Surface(
        color = colors.cardBackground,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.border(0.5.dp, colors.divider, RoundedCornerShape(8.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = "Concord member badge",
                tint = Color(0xFF3BA55C),
                modifier = Modifier.size(14.dp),
            )
            Icon(
                imageVector = Icons.Rounded.DesktopWindows,
                contentDescription = "Active device badge",
                tint = colors.textSecondary,
                modifier = Modifier.size(14.dp),
            )
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = "Community badge",
                tint = Color(0xFF949CF7),
                modifier = Modifier.size(14.dp),
            )
            if (serverCount > 0 || friendCount >= 1) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Connector badge",
                    tint = Color(0xFFF0B232),
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
fun UnreadClosePill(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    overBanner: Boolean = false,
) {
    val colors = LocalConcordColors.current
    val darkPill = overBanner || colors.isDark
    val pillBg = if (darkPill) Color(0xCC141517) else colors.cardBackground
    val pillBorder = if (darkPill) Color.White.copy(alpha = 0.14f) else colors.divider
    val iconTint = if (darkPill) Color.White else colors.textPrimary
    Surface(
        color = pillBg,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .border(0.5.dp, pillBorder, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            if (unreadCount > 0) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.dnd)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (unreadCount >= 1000) "${unreadCount / 1000}K" else unreadCount.coerceAtMost(99).toString(),
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp,
                    )
                }
            }
        }
    }
}
