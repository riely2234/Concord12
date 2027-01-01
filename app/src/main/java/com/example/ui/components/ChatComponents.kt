package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ChatMessage
import com.example.data.DirectoryEntry
import com.example.data.ServerMember
import com.example.data.ServerRole
import com.example.data.SlashCommandProcessor
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.StatusIdle
import com.example.ui.theme.parseHexColor

@Composable
fun DateDividerRow(label: String) {
    val colors = LocalConcordColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(color = colors.divider, modifier = Modifier.weight(1f))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textMuted,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
        HorizontalDivider(color = colors.divider, modifier = Modifier.weight(1f))
    }
}

@Composable
fun OwnerCrownIcon(modifier: Modifier = Modifier, tint: Color = StatusIdle) {
    Canvas(modifier = modifier.size(13.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.1f, h * 0.8f)
            lineTo(w * 0.1f, h * 0.3f)
            lineTo(w * 0.32f, h * 0.55f)
            lineTo(w * 0.5f, h * 0.2f)
            lineTo(w * 0.68f, h * 0.55f)
            lineTo(w * 0.9f, h * 0.3f)
            lineTo(w * 0.9f, h * 0.8f)
            close()
        }
        drawPath(path = path, color = tint)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageRow(
    message: ChatMessage,
    currentUserId: String,
    grouped: Boolean,
    compactMode: Boolean,
    fontScale: Float,
    onAuthorClick: () -> Unit,
    onLongPress: () -> Unit,
    onToggleReaction: (String) -> Unit,
    onAddReactionClick: () -> Unit,
    onVotePoll: (Int) -> Unit,
    onOpenThread: () -> Unit,
) {
    val colors = LocalConcordColors.current
    val isMention = message.content.contains("@everyone") || message.content.contains("@here")
    val rowBg = if (isMention) colors.mentionBackground else Color.Transparent
    val nameColor = parseHexColor(message.authorRoleColor, colors.textPrimary)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .combinedClickable(
                onClick = { },
                onLongClick = onLongPress,
            )
            .padding(
                top = if (grouped && message.replyToId.isBlank()) 2.dp else if (compactMode) 4.dp else 10.dp,
                bottom = if (compactMode) 2.dp else 3.dp,
            ),
    ) {
        // Authentic Discord curved reply spine
        if (message.replyToId.isNotBlank()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 2.dp),
            ) {
                Canvas(
                    modifier = Modifier
                        .width(34.dp)
                        .height(14.dp),
                ) {
                    val path = Path().apply {
                        moveTo(size.width * 0.56f, size.height + 2f)
                        lineTo(size.width * 0.56f, size.height * 0.55f)
                        quadraticTo(
                            size.width * 0.56f, size.height * 0.35f,
                            size.width * 0.72f, size.height * 0.35f,
                        )
                        lineTo(size.width, size.height * 0.35f)
                    }
                    drawPath(
                        path = path,
                        color = colors.textMuted.copy(alpha = 0.65f),
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round),
                    )
                }
                Spacer(Modifier.width(4.dp))
                UserAvatar(
                    name = message.replyToAuthor,
                    avatarUrl = "",
                    size = 16.dp,
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = message.replyToAuthor,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = message.replyToPreview.ifBlank { "Click to see attachment" },
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp,
                    color = colors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isMention) 0.dp else 16.dp,
                    end = 16.dp,
                ),
        ) {
            if (isMention) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                        .background(colors.mentionBorder),
                )
                Spacer(Modifier.width(13.dp))
            }

            if (!compactMode) {
                if (!grouped || message.replyToId.isNotBlank()) {
                    UserAvatar(
                        name = message.authorName,
                        avatarUrl = message.authorAvatar,
                        size = 40.dp,
                        modifier = Modifier.clickable(onClick = onAuthorClick),
                    )
                } else {
                    Box(
                        modifier = Modifier.width(40.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = formatCompactTime(message.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = colors.textMuted.copy(alpha = 0.0f), // Clean Discord grouped indent
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                if (!grouped || compactMode || message.replyToId.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = message.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = (15.5f * fontScale).sp),
                            color = nameColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable(onClick = onAuthorClick),
                        )
                        if (message.authorRoleName == "Owner") {
                            Spacer(Modifier.width(5.dp))
                            OwnerCrownIcon(tint = StatusIdle)
                        } else if (message.authorRoleName == "Admin" || message.authorRoleName == "Moderator") {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = colors.brand,
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = if (message.authorRoleName == "Admin") "ADMIN" else "MOD",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatMessageTimestamp(message.createdAt),
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.5.sp,
                            color = colors.textMuted,
                        )
                        if (message.pinned) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = colors.idle,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }

                if (message.content.isNotBlank()) {
                    RichMarkdownText(
                        text = if (message.edited) "${message.content} *(edited)*" else message.content,
                        fontScale = fontScale,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                }

                if (message.attachmentName.isNotBlank()) {
                    AttachmentCard(
                        name = message.attachmentName,
                        type = message.attachmentType,
                        size = message.attachmentSize,
                        url = message.attachmentUrl,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                if (message.type == "poll" && message.pollQuestion.isNotBlank()) {
                    PollCard(
                        question = message.pollQuestion,
                        options = message.pollOptions,
                        votes = message.pollVotes,
                        currentUserId = currentUserId,
                        onVote = onVotePoll,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                ReactionBar(
                    reactions = message.reactions,
                    currentUserId = currentUserId,
                    onToggle = onToggleReaction,
                    onAddClick = onAddReactionClick,
                )

                // Authentic Discord curved L-shaped thread connector card
                if (message.threadCount > 0L) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Canvas(
                            modifier = Modifier
                                .width(18.dp)
                                .height(26.dp),
                        ) {
                            val path = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(0f, size.height * 0.45f)
                                quadraticTo(0f, size.height * 0.65f, size.width * 0.35f, size.height * 0.65f)
                                lineTo(size.width, size.height * 0.65f)
                            }
                            drawPath(
                                path = path,
                                color = colors.textMuted.copy(alpha = 0.55f),
                                style = Stroke(width = 3.5f, cap = StrokeCap.Round),
                            )
                        }
                        Surface(
                            color = colors.cardBackground,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenThread),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Forum,
                                    contentDescription = "Open thread",
                                    tint = colors.brand,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${message.threadCount} ${if (message.threadCount == 1L) "Reply" else "Replies"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.mentionChipText,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = colors.textMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentCard(
    name: String,
    type: String,
    size: String,
    url: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    Column(
        modifier = modifier
            .fillMaxWidth(0.92f)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.cardBackground)
            .border(1.dp, colors.divider, RoundedCornerShape(10.dp)),
    ) {
        if (url.startsWith("http://") || url.startsWith("https://")) {
            AsyncImage(
                model = url,
                contentDescription = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = colors.brand.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = null,
                        tint = colors.brand,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.link,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOf(type, size).filter { it.isNotBlank() }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }
        }
    }
}

@Composable
fun PollCard(
    question: String,
    options: List<String>,
    votes: Map<String, List<String>>,
    currentUserId: String,
    onVote: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    val totalVotes = votes.values.sumOf { it.size }
    Surface(
        color = colors.cardBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.divider, RoundedCornerShape(12.dp)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Poll,
                    contentDescription = "Poll",
                    tint = colors.textMuted,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "POLL",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = question,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(10.dp))
            options.forEachIndexed { idx, opt ->
                val voters = votes[idx.toString()].orEmpty()
                val myVote = currentUserId in voters
                val fraction = if (totalVotes == 0) 0f else voters.size.toFloat() / totalVotes.toFloat()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.inputBackground)
                        .border(
                            1.dp,
                            if (myVote) colors.brand else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable { onVote(idx) },
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .matchParentSize()
                                .background(
                                    if (myVote) colors.brand.copy(alpha = 0.35f)
                                    else colors.elevatedSurface
                                ),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                                fontWeight = if (myVote) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            if (myVote) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = colors.brand,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Text(
                            text = "${(fraction * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$totalVotes ${if (totalVotes == 1) "vote" else "votes"} • Select one answer",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
            )
        }
    }
}

@Composable
fun MessageComposer(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onPlusClick: () -> Unit,
    onEmojiClick: () -> Unit,
    replyAuthor: String? = null,
    editingLabel: Boolean = false,
    onCancelContext: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    val slashSuggestions = remember(value) {
        if (value.startsWith("/") && !value.contains(" ")) {
            SlashCommandProcessor.commands.filter {
                it.command.startsWith(value.lowercase())
            }.take(5)
        } else emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.chatBackground),
    ) {
        AnimatedVisibility(visible = slashSuggestions.isNotEmpty()) {
            Surface(
                color = colors.sheetBackground,
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .border(1.dp, colors.divider, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    slashSuggestions.forEach { cmd ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onValueChange("${cmd.command} ") }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = colors.inputBackground,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = cmd.command,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = cmd.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = replyAuthor != null || editingLabel) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.sidebarBackground)
                    .padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editingLabel) "Editing message" else "Replying to @$replyAuthor",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (editingLabel) colors.idle else colors.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onCancelContext) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cancel",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onPlusClick,
                modifier = Modifier.testTag("composer_plus_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.inputBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Attach or create poll",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            var isFocused by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.inputBackground)
                    .border(
                        width = if (isFocused) 1.dp else 0.5.dp,
                        color = if (isFocused) colors.brand.copy(alpha = 0.75f) else colors.divider,
                        shape = RoundedCornerShape(24.dp),
                    )
                    .padding(start = 16.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textPrimary,
                        fontSize = 15.5.sp,
                        lineHeight = 20.sp,
                    ),
                    cursorBrush = SolidColor(colors.brand),
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { isFocused = it.isFocused }
                        .padding(vertical = 10.dp)
                        .testTag("message_input"),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = colors.textMuted,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 15.5.sp,
                                        lineHeight = 20.sp,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                IconButton(
                    onClick = onEmojiClick,
                    modifier = Modifier.testTag("composer_emoji_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mood,
                        contentDescription = "Insert emoji",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            val canSend = value.isNotBlank()
            AnimatedVisibility(
                visible = canSend,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                IconButton(
                    onClick = onSend,
                    modifier = Modifier.testTag("send_message_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.brand),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send message",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileSheet(
    user: DirectoryEntry,
    member: ServerMember?,
    roles: List<ServerRole>,
    isSelf: Boolean,
    isServerOwner: Boolean,
    onDismiss: () -> Unit,
    onMessage: () -> Unit,
    onAddFriend: () -> Unit,
    onAssignRole: (ServerRole) -> Unit,
) {
    val colors = LocalConcordColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bannerColor = parseHexColor(user.bannerColor, colors.brand)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.sidebarBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .background(bannerColor),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-36).dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(colors.sidebarBackground)
                            .padding(5.dp),
                    ) {
                        UserAvatar(
                            name = user.displayName,
                            avatarUrl = user.avatarUrl,
                            size = 74.dp,
                            status = user.status,
                            cutoutColor = colors.sidebarBackground,
                        )
                    }
                    if (user.customStatus.isNotBlank()) {
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            color = colors.cardBackground,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.padding(bottom = 10.dp),
                        ) {
                            Text(
                                text = "${user.customStatusEmoji} ${user.customStatus}".trim(),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }

                Column(modifier = Modifier.offset(y = (-24).dp)) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    )
                    Text(
                        text = "${user.handle}#${user.discriminator}" +
                            if (user.pronouns.isNotBlank()) " • ${user.pronouns}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )

                    if (!isSelf) {
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onMessage()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Message")
                            }
                            Button(
                                onClick = {
                                    onDismiss()
                                    onAddFriend()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.inputBackground,
                                    contentColor = colors.textPrimary,
                                ),
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add Friend")
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = colors.cardBackground,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "ABOUT ME",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textMuted,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = user.bio.ifBlank { "No bio set yet." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary,
                            )
                            if (member != null) {
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = colors.divider)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "ROLE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textMuted,
                                )
                                Spacer(Modifier.height(6.dp))
                                val rColor = parseHexColor(member.roleColor, colors.textSecondary)
                                Surface(
                                    color = colors.inputBackground,
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(rColor),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = member.roleName,
                                            color = colors.textPrimary,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                                if (isServerOwner && roles.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "ASSIGN ROLE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textMuted,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    roles.forEach { role ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    onAssignRole(role)
                                                    onDismiss()
                                                }
                                                .padding(vertical = 10.dp, horizontal = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = parseHexColor(role.colorHex, colors.brand),
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = role.name,
                                                color = colors.textPrimary,
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
