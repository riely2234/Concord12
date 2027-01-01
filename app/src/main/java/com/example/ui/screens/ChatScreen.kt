package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Channel
import com.example.data.ChatMessage
import com.example.data.Server
import com.example.ui.components.DateDividerRow
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.MessageComposer
import com.example.ui.components.MessageRow
import com.example.ui.components.formatDateDivider
import com.example.ui.components.formatDayKey
import com.example.ui.theme.LocalConcordColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelChatPane(
    server: Server,
    channel: Channel,
    messages: List<ChatMessage>,
    currentUserId: String,
    compactMode: Boolean,
    fontScale: Float,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onOpenMembers: () -> Unit,
    onOpenInvite: () -> Unit = {},
    onOpenThread: (ChatMessage) -> Unit,
    onAuthorClick: (ChatMessage) -> Unit,
    onSendMessage: (
        text: String,
        replyTo: ChatMessage?,
        attachmentName: String,
        attachmentType: String,
        attachmentSize: String,
        attachmentUrl: String,
    ) -> Unit,
    onCreatePoll: (question: String, options: List<String>) -> Unit,
    onEditMessage: (messageId: String, newContent: String) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit,
    onTogglePin: (ChatMessage) -> Unit,
    onToggleReaction: (ChatMessage, String) -> Unit,
    onVotePoll: (ChatMessage, Int) -> Unit,
    onCopyFeedback: (String) -> Unit,
    threadParent: ChatMessage? = null,
    onCloseThread: () -> Unit = {},
) {
    val colors = LocalConcordColors.current
    val context = LocalContext.current
    var composerText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var editTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var actionTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var reactionTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var showComposerEmoji by remember { mutableStateOf(false) }
    var showPlusSheet by remember { mutableStateOf(false) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showPinsSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showImageUrlDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val activeThreadId = threadParent?.id ?: ""
    val displayedMessages = remember(messages, activeThreadId) {
        if (activeThreadId.isNotBlank()) {
            messages.filter { it.threadId == activeThreadId }
        } else {
            messages.filter { it.threadId.isBlank() }
        }
    }
    val pinnedMessages = remember(messages) { messages.filter { it.pinned } }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    LaunchedEffect(displayedMessages.size, channel.id, activeThreadId, imeVisible) {
        if (displayedMessages.isNotEmpty()) {
            listState.animateScrollToItem(displayedMessages.lastIndex)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            var displayName = "image_attachment.jpg"
            var sizeLabel = "Media"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                    if (sizeIdx >= 0) {
                        val bytes = cursor.getLong(sizeIdx)
                        sizeLabel = if (bytes > 1024 * 1024) "${bytes / (1024 * 1024)} MB" else "${bytes / 1024} KB"
                    }
                }
            }
            onSendMessage(
                composerText.ifBlank { "Shared an image attachment" },
                replyTarget,
                displayName,
                "Image",
                sizeLabel,
                "",
            )
            composerText = ""
            replyTarget = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.chatBackground)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        // Authentic Discord Mobile Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.headerBackground)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBackButton || threadParent != null) {
                IconButton(
                    onClick = { if (threadParent != null) onCloseThread() else onBackClick() },
                    modifier = Modifier.testTag("chat_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to channels",
                        tint = colors.textPrimary,
                    )
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Icon(
                imageVector = when {
                    threadParent != null -> Icons.Rounded.Forum
                    channel.type == "announcement" -> Icons.Rounded.Campaign
                    channel.type == "forum" -> Icons.Rounded.Forum
                    else -> Icons.Rounded.Tag
                },
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(5.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (threadParent != null) "Thread" else channel.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
                val subtitle = if (threadParent != null) {
                    "Replying to ${threadParent.authorName}"
                } else channel.topic
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = { showSearchSheet = true }, modifier = Modifier.testTag("chat_search_button")) {
                Icon(Icons.Rounded.Search, contentDescription = "Search messages", tint = colors.textSecondary, modifier = Modifier.size(22.dp))
            }
            IconButton(onClick = { showPinsSheet = true }, modifier = Modifier.testTag("chat_pins_button")) {
                Icon(
                    Icons.Rounded.PushPin,
                    contentDescription = "Pinned messages",
                    tint = if (pinnedMessages.isNotEmpty()) colors.idle else colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onOpenMembers, modifier = Modifier.testTag("chat_members_button")) {
                Icon(Icons.Rounded.Group, contentDescription = "Member list", tint = colors.textSecondary, modifier = Modifier.size(22.dp))
            }
        }
        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)

        if (threadParent != null) {
            Surface(color = colors.sidebarBackground, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Thread started by ${threadParent.authorName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mentionChipText,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = threadParent.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
        }

        // Messages List with Date Dividers & Channel Welcome
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 22.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(colors.elevatedSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = when {
                                threadParent != null -> Icons.Rounded.Forum
                                channel.type == "announcement" -> Icons.Rounded.Campaign
                                channel.type == "forum" -> Icons.Rounded.Forum
                                else -> Icons.Rounded.Tag
                            },
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (threadParent != null) "Start of thread" else "Welcome to #${channel.name}!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (threadParent != null) "Replies here stay neatly organized off the main channel."
                        else channel.topic.ifBlank { "This is the start of the #${channel.name} channel in ${server.name}." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                    )
                    if (threadParent == null) {
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = colors.inputBackground,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.clickable(onClick = onOpenInvite),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Invite", color = colors.textPrimary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Surface(
                                color = colors.inputBackground,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.clickable { showPollDialog = true },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Poll, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("New Poll", color = colors.textPrimary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(displayedMessages, key = { _, m -> m.id }) { index, msg ->
                val prev = displayedMessages.getOrNull(index - 1)
                val showDateDivider = prev == null || formatDayKey(prev.createdAt) != formatDayKey(msg.createdAt)
                if (showDateDivider) {
                    DateDividerRow(formatDateDivider(msg.createdAt))
                }
                val grouped = !showDateDivider &&
                    prev != null &&
                    prev.authorId == msg.authorId &&
                    msg.replyToId.isBlank() &&
                    prev.type != "poll" &&
                    msg.type != "poll" &&
                    ((msg.createdAt?.toDate()?.time ?: 0L) - (prev.createdAt?.toDate()?.time ?: 0L)) < 5 * 60 * 1000L
                MessageRow(
                    message = msg,
                    currentUserId = currentUserId,
                    grouped = grouped,
                    compactMode = compactMode,
                    fontScale = fontScale,
                    onAuthorClick = { onAuthorClick(msg) },
                    onLongPress = { actionTarget = msg },
                    onToggleReaction = { emoji -> onToggleReaction(msg, emoji) },
                    onAddReactionClick = { reactionTarget = msg },
                    onVotePoll = { idx -> onVotePoll(msg, idx) },
                    onOpenThread = { onOpenThread(msg) },
                )
            }
            item { Spacer(Modifier.height(10.dp)) }
        }

        MessageComposer(
            placeholder = if (threadParent != null) "Reply in thread..." else "Message #${channel.name}",
            value = composerText,
            onValueChange = { composerText = it },
            onSend = {
                val editing = editTarget
                if (editing != null) {
                    onEditMessage(editing.id, composerText)
                    editTarget = null
                    composerText = ""
                } else if (composerText.isNotBlank()) {
                    onSendMessage(composerText, replyTarget, "", "", "", "")
                    composerText = ""
                    replyTarget = null
                }
            },
            onPlusClick = { showPlusSheet = true },
            onEmojiClick = { showComposerEmoji = true },
            replyAuthor = replyTarget?.authorName,
            editingLabel = editTarget != null,
            onCancelContext = {
                replyTarget = null
                editTarget = null
            },
        )
    }

    // Authentic Discord Message Long-Press Bottom Sheet
    val currentAction = actionTarget
    if (currentAction != null) {
        val isMine = currentAction.authorId == currentUserId
        val isOwner = server.ownerId == currentUserId
        ModalBottomSheet(
            onDismissRequest = { actionTarget = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.sheetBackground,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("👍", "❤️", "😂", "🔥", "🎉").forEach { emoji ->
                        Surface(
                            color = colors.cardBackground,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp).clickable {
                                onToggleReaction(currentAction, emoji)
                                actionTarget = null
                            },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 22.sp)
                            }
                        }
                    }
                    Surface(
                        color = colors.cardBackground,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp).clickable {
                            reactionTarget = currentAction
                            actionTarget = null
                        },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.AddReaction, contentDescription = "More reactions", tint = colors.textSecondary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Surface(
                    color = colors.cardBackground,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        ActionSheetItem(Icons.Rounded.Reply, "Reply") {
                            replyTarget = currentAction
                            editTarget = null
                            actionTarget = null
                        }
                        if (threadParent == null) {
                            HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                            ActionSheetItem(Icons.Rounded.Forum, "Create Thread") {
                                onOpenThread(currentAction)
                                actionTarget = null
                            }
                        }
                        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                        ActionSheetItem(Icons.Rounded.PushPin, if (currentAction.pinned) "Unpin Message" else "Pin Message") {
                            onTogglePin(currentAction)
                            actionTarget = null
                        }
                        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                        ActionSheetItem(Icons.Rounded.ContentCopy, "Copy Text") {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Concord message", currentAction.content))
                            onCopyFeedback("Message copied")
                            actionTarget = null
                        }
                        if (isMine) {
                            HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                            ActionSheetItem(Icons.Rounded.Edit, "Edit Message") {
                                editTarget = currentAction
                                replyTarget = null
                                composerText = currentAction.content
                                actionTarget = null
                            }
                        }
                    }
                }
                if (isMine || isOwner) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = colors.cardBackground,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ActionSheetItem(Icons.Rounded.Delete, "Delete Message", tint = colors.dnd) {
                            onDeleteMessage(currentAction.id)
                            actionTarget = null
                        }
                    }
                }
            }
        }
    }

    if (showPlusSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlusSheet = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp)) {
                Surface(
                    color = colors.cardBackground,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        ActionSheetItem(Icons.Rounded.Image, "Attach Photo (Photo Picker)") {
                            showPlusSheet = false
                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                        ActionSheetItem(Icons.Rounded.Link, "Embed Image URL") {
                            showPlusSheet = false
                            showImageUrlDialog = true
                        }
                        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                        ActionSheetItem(Icons.Rounded.Poll, "Create Poll") {
                            showPlusSheet = false
                            showPollDialog = true
                        }
                        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                        ActionSheetItem(Icons.Rounded.Tag, "Slash Commands (/help)") {
                            showPlusSheet = false
                            composerText = "/"
                        }
                    }
                }
            }
        }
    }

    if (showPollDialog) {
        PollCreatorDialog(
            onDismiss = { showPollDialog = false },
            onCreate = { q, opts ->
                onCreatePoll(q, opts)
                showPollDialog = false
            },
        )
    }

    if (showImageUrlDialog) {
        var url by remember { mutableStateOf("") }
        var caption by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImageUrlDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("Embed Image URL", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Image HTTPS URL") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Caption (optional)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (url.startsWith("https://")) {
                            onSendMessage(caption, replyTarget, "embedded_image.png", "Image Embed", "HTTPS", url.trim())
                            showImageUrlDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                ) { Text("Send") }
            },
            dismissButton = {
                TextButton(onClick = { showImageUrlDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showPinsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPinsSheet = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp)) {
                Text("Pinned Messages (${pinnedMessages.size})", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                Spacer(Modifier.height(10.dp))
                if (pinnedMessages.isEmpty()) {
                    Text("Long-press any message to pin it here.", color = colors.textMuted, style = MaterialTheme.typography.bodyMedium)
                } else {
                    pinnedMessages.forEach { pm ->
                        Surface(
                            color = colors.cardBackground,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(pm.authorName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(2.dp))
                                Text(pm.content, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSearchSheet) {
        val matches = remember(messages, searchQuery) {
            if (searchQuery.isBlank()) messages.takeLast(15).reversed()
            else messages.filter {
                it.content.contains(searchQuery, ignoreCase = true) ||
                    it.authorName.contains(searchQuery, ignoreCase = true)
            }.reversed()
        }
        ModalBottomSheet(
            onDismissRequest = { showSearchSheet = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 26.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search in #${channel.name}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(10.dp))
                matches.take(15).forEach { m ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(m.authorName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                        Text(m.content, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                }
            }
        }
    }

    if (reactionTarget != null) {
        val msg = reactionTarget!!
        EmojiPickerSheet(
            onDismiss = { reactionTarget = null },
            onEmojiSelected = { emoji -> onToggleReaction(msg, emoji) },
        )
    }

    if (showComposerEmoji) {
        EmojiPickerSheet(
            onDismiss = { showComposerEmoji = false },
            onEmojiSelected = { emoji -> composerText += emoji },
        )
    }
}

@Composable
private fun ActionSheetItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = LocalConcordColors.current.textPrimary,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, color = tint, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PollCreatorDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>) -> Unit,
) {
    val colors = LocalConcordColors.current
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var opt4 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.sheetBackground,
        title = { Text("Create a Poll", color = colors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") }, singleLine = true)
                OutlinedTextField(value = opt1, onValueChange = { opt1 = it }, label = { Text("Option 1") }, singleLine = true)
                OutlinedTextField(value = opt2, onValueChange = { opt2 = it }, label = { Text("Option 2") }, singleLine = true)
                OutlinedTextField(value = opt3, onValueChange = { opt3 = it }, label = { Text("Option 3 (optional)") }, singleLine = true)
                OutlinedTextField(value = opt4, onValueChange = { opt4 = it }, label = { Text("Option 4 (optional)") }, singleLine = true)
            }
        },
        confirmButton = {
            val opts = listOf(opt1, opt2, opt3, opt4).map { it.trim() }.filter { it.isNotBlank() }
            Button(
                onClick = { if (question.isNotBlank() && opts.size >= 2) onCreate(question, opts) },
                enabled = question.isNotBlank() && opts.size >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
            ) { Text("Post Poll") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
