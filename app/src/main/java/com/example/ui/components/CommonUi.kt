package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.HeadsetOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.parseHexColor
import com.example.ui.theme.statusColor
import com.google.firebase.Timestamp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

private val avatarPalette = listOf(
    Color(0xFF5865F2),
    Color(0xFF23A55A),
    Color(0xFFEB459E),
    Color(0xFFF0B232),
    Color(0xFF00A8FC),
    Color(0xFF9B59B6),
    Color(0xFFE67E22),
    Color(0xFF3BA55C),
)

fun avatarFallbackColor(seed: String): Color {
    val idx = abs(seed.hashCode()) % avatarPalette.size
    return avatarPalette[idx]
}

/**
 * Authentic Discord presence indicator badge:
 * - online: solid green circle
 * - idle: amber crescent moon
 * - dnd: red circle with horizontal minus cutout
 * - offline/invisible: hollow gray ring
 */
@Composable
fun PresenceBadge(
    status: String,
    cutoutColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
) {
    val badgeColor = statusColor(status)
    Canvas(modifier = modifier.size(size)) {
        val outerR = this.size.minDimension / 2f
        val innerR = outerR * 0.68f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Outer cutout ring
        drawCircle(color = cutoutColor, radius = outerR, center = center)

        when (status.lowercase()) {
            "online" -> {
                drawCircle(color = badgeColor, radius = innerR, center = center)
            }
            "idle" -> {
                drawCircle(color = badgeColor, radius = innerR, center = center)
                drawCircle(
                    color = cutoutColor,
                    radius = innerR * 0.56f,
                    center = Offset(center.x - innerR * 0.34f, center.y - innerR * 0.34f),
                )
            }
            "dnd" -> {
                drawCircle(color = badgeColor, radius = innerR, center = center)
                val barW = innerR * 1.18f
                val barH = innerR * 0.36f
                drawRoundRect(
                    color = cutoutColor,
                    topLeft = Offset(center.x - barW / 2f, center.y - barH / 2f),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barH / 2f, barH / 2f),
                )
            }
            else -> {
                // Hollow gray ring (invisible / offline)
                drawCircle(color = badgeColor, radius = innerR, center = center)
                drawCircle(color = cutoutColor, radius = innerR * 0.48f, center = center)
            }
        }
    }
}

@Composable
fun UserAvatar(
    name: String,
    avatarUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    status: String? = null,
    cutoutColor: Color = LocalConcordColors.current.chatBackground,
    speaking: Boolean = false,
) {
    val colors = LocalConcordColors.current
    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }
    val ringColor by animateColorAsState(
        targetValue = if (speaking) colors.online else Color.Transparent,
        label = "speaking_ring",
    )

    val imageModel: Any? = remember(avatarUrl) {
        when {
            avatarUrl.startsWith("http://") || avatarUrl.startsWith("https://") -> avatarUrl
            avatarUrl.startsWith("/") -> File(avatarUrl).takeIf { it.exists() }
            avatarUrl.startsWith("file://") -> File(avatarUrl.removePrefix("file://")).takeIf { it.exists() }
            else -> null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .border(width = if (speaking) 2.5.dp else 0.dp, color = ringColor, shape = CircleShape)
            .padding(if (speaking) 2.5.dp else 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = "$name avatar",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(avatarFallbackColor(name)),
                contentScale = ContentScale.Crop,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(avatarFallbackColor(name)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.36f).sp,
                )
            }
        }

        if (status != null) {
            val dotSize = (size * 0.38f).coerceIn(11.dp, 24.dp)
            PresenceBadge(
                status = status,
                cutoutColor = cutoutColor,
                size = dotSize,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
        }
    }
}

@Composable
fun ProfileBannerBackdrop(
    bannerPath: String,
    bannerColor: Color,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.0f,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {},
) {
    val model = remember(bannerPath) {
        when {
            bannerPath.startsWith("/") -> File(bannerPath).takeIf { it.exists() }
            bannerPath.startsWith("file://") -> File(bannerPath.removePrefix("file://")).takeIf { it.exists() }
            bannerPath.startsWith("http://") || bannerPath.startsWith("https://") -> bannerPath
            else -> null
        }
    }
    Box(
        modifier = modifier.background(
            androidx.compose.ui.graphics.Brush.verticalGradient(
                listOf(bannerColor, bannerColor.copy(alpha = 0.78f))
            )
        ),
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "Profile banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            if (scrimAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = scrimAlpha)),
                )
            }
        }
        content()
    }
}

@Composable
fun ServerIcon(
    name: String,
    iconPreset: String,
    bannerColor: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    hasActiveVoice: Boolean = false,
    iconUrl: String = "",
) {
    val colors = LocalConcordColors.current
    val corner by animateDpAsState(
        targetValue = if (selected) 16.dp else size / 2,
        animationSpec = spring(stiffness = 500f),
        label = "server_squircle",
    )
    val drawableRes = when (iconPreset) {
        "gaming" -> R.drawable.img_server_gaming
        "dev" -> R.drawable.img_server_dev
        "music" -> R.drawable.img_server_music
        else -> null
    }
    val hasRemoteIcon = iconUrl.isNotBlank() && (iconUrl.startsWith("https://") || iconUrl.startsWith("http://"))
    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(3)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "S" }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(corner))
                .background(if (selected) colors.brand else parseHexColor(bannerColor, colors.inputBackground))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (hasRemoteIcon) {
                AsyncImage(
                    model = iconUrl,
                    contentDescription = "$name server icon",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else if (drawableRes != null) {
                val preview = if (LocalInspectionMode.current) painterResource(drawableRes) else null
                AsyncImage(
                    model = drawableRes,
                    contentDescription = "$name server icon",
                    placeholder = preview,
                    error = preview,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (initials.length > 2) 13.sp else 16.sp,
                    maxLines = 1,
                )
            }
        }
        if (hasActiveVoice) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(colors.railBackground)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(colors.inputBackground),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.online),
                )
            }
        }
    }
}

fun formatMessageTimestamp(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Just now"
    val cal = Calendar.getInstance()
    val todayYear = cal.get(Calendar.YEAR)
    val todayDay = cal.get(Calendar.DAY_OF_YEAR)
    cal.time = date
    val msgYear = cal.get(Calendar.YEAR)
    val msgDay = cal.get(Calendar.DAY_OF_YEAR)
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
    return when {
        todayYear == msgYear && todayDay == msgDay -> timeFmt
        todayYear == msgYear && todayDay - msgDay == 1 -> "Yesterday at $timeFmt"
        else -> SimpleDateFormat("MM/dd/yy h:mm a", Locale.getDefault()).format(date)
    }
}

fun formatDateDivider(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Today"
    return SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(date)
}

fun formatDayKey(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "today"
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)
}

fun formatShortAge(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return ""
    val diffMs = (System.currentTimeMillis() - date.time).coerceAtLeast(0L)
    val mins = diffMs / 60000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1L -> "now"
        mins < 60L -> "${mins}m"
        hours < 24L -> "${hours}h"
        days < 7L -> "${days}d"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
    }
}

fun formatCompactTime(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return ""
    return SimpleDateFormat("h:mm", Locale.getDefault()).format(date)
}

@Composable
fun RichMarkdownText(
    text: String,
    fontScale: Float = 1.0f,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    var revealSpoilers by remember(text) { mutableStateOf(false) }

    if (text.contains("```")) {
        val segments = remember(text) { text.split("```") }
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            segments.forEachIndexed { idx, seg ->
                val clean = seg.trim('\n')
                if (clean.isNotEmpty()) {
                    if (idx % 2 == 1) {
                        val firstLine = clean.substringBefore('\n', "")
                        val hasLang = firstLine.isNotBlank() && firstLine.length <= 16 && !firstLine.contains(" ") && clean.contains('\n')
                        val codeBody = if (hasLang) clean.substringAfter('\n') else clean
                        Surface(
                            color = colors.sidebarBackground,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, colors.divider, RoundedCornerShape(8.dp)),
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                if (hasLang) {
                                    Text(
                                        text = firstLine.uppercase(Locale.US),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = colors.textMuted,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }
                                Text(
                                    text = codeBody,
                                    fontFamily = MonoFontFamily,
                                    fontSize = (12.5f * fontScale).sp,
                                    lineHeight = (18f * fontScale).sp,
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    } else {
                        InlineMarkdownBlock(clean, fontScale, revealSpoilers) { revealSpoilers = !revealSpoilers }
                    }
                }
            }
        }
    } else if (text.startsWith("> ")) {
        Row(modifier = modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.elevatedSurface),
            )
            Spacer(Modifier.width(10.dp))
            InlineMarkdownBlock(text.removePrefix("> "), fontScale, revealSpoilers) { revealSpoilers = !revealSpoilers }
        }
    } else {
        InlineMarkdownBlock(text, fontScale, revealSpoilers, modifier) { revealSpoilers = !revealSpoilers }
    }
}

@Composable
private fun InlineMarkdownBlock(
    text: String,
    fontScale: Float,
    revealSpoilers: Boolean,
    modifier: Modifier = Modifier,
    onToggleSpoiler: () -> Unit,
) {
    val colors = LocalConcordColors.current
    val hasSpoiler = remember(text) { text.contains("||") }
    val annotated = remember(text, revealSpoilers, colors) {
        parseInlineMarkdown(
            input = text,
            codeBg = colors.sidebarBackground,
            mentionBg = colors.mentionBackground,
            mentionText = colors.mentionChipText,
            spoilerHiddenBg = colors.spoilerHiddenBg,
            revealSpoilers = revealSpoilers,
            linkColor = colors.link,
        )
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = (15f * fontScale).sp,
            lineHeight = (21f * fontScale).sp,
        ),
        color = colors.textPrimary,
        modifier = if (hasSpoiler) modifier.clickable { onToggleSpoiler() } else modifier,
    )
}

private fun parseInlineMarkdown(
    input: String,
    codeBg: Color,
    mentionBg: Color,
    mentionText: Color,
    spoilerHiddenBg: Color,
    revealSpoilers: Boolean,
    linkColor: Color,
): AnnotatedString = buildAnnotatedString {
    val tokenRegex = Regex(
        """(\*\*[^*]+\*\*|\*[^*]+\*|~~[^~]+~~|`[^`]+`|\|\|[^|]+\|\||@[a-zA-Z0-9_.\-]+|#[a-zA-Z0-9_\-]+|https?://\S+)"""
    )
    var lastIndex = 0
    for (match in tokenRegex.findAll(input)) {
        if (match.range.first > lastIndex) {
            append(input.substring(lastIndex, match.range.first))
        }
        val token = match.value
        when {
            token.startsWith("**") && token.endsWith("**") -> {
                pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                append(token.removeSurrounding("**"))
                pop()
            }
            token.startsWith("*") && token.endsWith("*") -> {
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                append(token.removeSurrounding("*"))
                pop()
            }
            token.startsWith("~~") && token.endsWith("~~") -> {
                pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                append(token.removeSurrounding("~~"))
                pop()
            }
            token.startsWith("`") && token.endsWith("`") -> {
                pushStyle(
                    SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = codeBg,
                        fontSize = 13.5.sp,
                    )
                )
                append(" ${token.removeSurrounding("`")} ")
                pop()
            }
            token.startsWith("||") && token.endsWith("||") -> {
                if (revealSpoilers) {
                    pushStyle(SpanStyle(background = codeBg))
                    append(" ${token.removeSurrounding("||")} ")
                    pop()
                } else {
                    pushStyle(SpanStyle(background = spoilerHiddenBg, color = spoilerHiddenBg))
                    append(" ${token.removeSurrounding("||")} ")
                    pop()
                }
            }
            token.startsWith("@") || token.startsWith("#") -> {
                pushStyle(
                    SpanStyle(
                        color = mentionText,
                        background = mentionBg,
                        fontWeight = FontWeight.SemiBold,
                    )
                )
                append(token)
                pop()
            }
            token.startsWith("http://") || token.startsWith("https://") -> {
                pushStyle(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline))
                append(token)
                pop()
            }
            else -> append(token)
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < input.length) {
        append(input.substring(lastIndex))
    }
}

@Composable
fun VoiceMiniBar(
    channelName: String,
    serverName: String,
    muted: Boolean,
    deafened: Boolean,
    participantCount: Int,
    onOpenFullScreen: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    Surface(
        color = colors.navBarBackground,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = colors.divider)
            .clickable(onClick = onOpenFullScreen)
            .testTag("voice_mini_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.SignalCellularAlt,
                contentDescription = "Voice connected",
                tint = colors.online,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Voice Connected",
                    color = colors.online,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "$channelName / $serverName • $participantCount",
                    color = colors.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mini_voice_mute")) {
                Icon(
                    imageVector = if (muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = if (muted) "Unmute" else "Mute",
                    tint = if (muted) colors.dnd else colors.textPrimary,
                )
            }
            IconButton(onClick = onToggleDeafen, modifier = Modifier.testTag("mini_voice_deafen")) {
                Icon(
                    imageVector = if (deafened) Icons.Rounded.HeadsetOff else Icons.Rounded.Headset,
                    contentDescription = if (deafened) "Undeafen" else "Deafen",
                    tint = if (deafened) colors.dnd else colors.textPrimary,
                )
            }
            IconButton(onClick = onDisconnect, modifier = Modifier.testTag("mini_voice_leave")) {
                Icon(
                    imageVector = Icons.Rounded.CallEnd,
                    contentDescription = "Disconnect voice",
                    tint = colors.dnd,
                )
            }
        }
    }
}

val concordEmojiCategories = mapOf(
    "Popular" to listOf("👍", "❤️", "😂", "🔥", "🎉", "👋", "😍", "🙏", "💯", "🚀", "👀", "😎", "🥳", "🤔", "😢", "💀"),
    "Smileys" to listOf("😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😊", "😇", "🙂", "😉", "😌", "🥰", "😘", "😋", "😜", "🤪", "🤨", "🧐", "🤓", "🤩", "🤯", "😴", "🥶"),
    "Gestures" to listOf("👏", "🙌", "🤝", "✌️", "🤞", "🤟", "🤘", "👌", "🤏", "👈", "👉", "👆", "👇", "☝️", "💪", "🫡"),
    "Gaming" to listOf("🎮", "🕹️", "🏆", "🥇", "⚔️", "🛡️", "🎯", "🎲", "🧩", "💻", "🎧", "🎤", "🎵", "⚡", "✨", "🌟"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmojiPickerSheet(
    onDismiss: () -> Unit,
    onEmojiSelected: (String) -> Unit,
) {
    val colors = LocalConcordColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeCategory by remember { mutableStateOf("Popular") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sheetBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "Reactions",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                concordEmojiCategories.keys.forEach { cat ->
                    val selected = cat == activeCategory
                    Surface(
                        color = if (selected) colors.brand else colors.inputBackground,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { activeCategory = cat },
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(concordEmojiCategories[activeCategory].orEmpty()) { emoji ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onEmojiSelected(emoji)
                                onDismiss()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = emoji, fontSize = 26.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReactionBar(
    reactions: Map<String, List<String>>,
    currentUserId: String,
    onToggle: (String) -> Unit,
    onAddClick: () -> Unit,
) {
    val colors = LocalConcordColors.current
    if (reactions.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(top = 6.dp),
    ) {
        reactions.forEach { (emoji, uids) ->
            if (uids.isNotEmpty()) {
                val reacted = currentUserId in uids
                Surface(
                    color = if (reacted) colors.reactionActiveBg else colors.cardBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (reacted) colors.brand else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .minimumInteractiveComponentSize()
                        .clickable { onToggle(emoji) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = emoji, fontSize = 15.sp)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = uids.size.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (reacted) colors.mentionChipText else colors.textSecondary,
                        )
                    }
                }
            }
        }
        Surface(
            color = colors.cardBackground,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onAddClick),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddReaction,
                    contentDescription = "Add reaction",
                    tint = colors.textMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
