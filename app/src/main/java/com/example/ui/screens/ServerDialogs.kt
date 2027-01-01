package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AuditLog
import com.example.data.Channel
import com.example.data.DiscordInviteImporter
import com.example.data.DiscordInvitePreview
import com.example.data.Server
import com.example.data.ServerRole
import com.example.ui.components.ServerIcon
import com.example.ui.components.formatMessageTimestamp
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.launch

@Composable
fun CreateOrJoinServerDialog(
    onDismiss: () -> Unit,
    onCreateServer: (name: String, desc: String, preset: String, color: String, template: String, discoverable: Boolean) -> Unit,
    onImportDiscord: (preview: DiscordInvitePreview, template: String, discoverable: Boolean) -> Unit,
    onJoinByInvite: (code: String) -> Unit,
) {
    val colors = LocalConcordColors.current
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("create") } // "create", "discord", "join"
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var template by remember { mutableStateOf("community") }
    var iconPreset by remember { mutableStateOf("music") }
    var bannerColor by remember { mutableStateOf("#5865F2") }
    var discoverable by remember { mutableStateOf(true) }
    var inviteCode by remember { mutableStateOf("") }

    // Real Discord invite import state
    var discordUrl by remember { mutableStateOf("") }
    var isFetchingDiscord by remember { mutableStateOf(false) }
    var discordError by remember { mutableStateOf<String?>(null) }
    var discordPreview by remember { mutableStateOf<DiscordInvitePreview?>(null) }
    var importTemplate by remember { mutableStateOf("import") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.sheetBackground,
        title = {
            Text(
                when (mode) {
                    "discord" -> "Transfer from Discord"
                    "join" -> "Join Concord Server"
                    else -> "Create a Server"
                },
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.railBackground)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    listOf(
                        "create" to "Create",
                        "discord" to "Discord",
                        "join" to "Join Code",
                    ).forEach { (key, label) ->
                        val active = mode == key
                        Surface(
                            color = if (active) colors.brand else Color.Transparent,
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { mode = key },
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) Color.White else colors.textSecondary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                when (mode) {
                    "create" -> {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Server Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description") },
                            maxLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text("Template", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("community" to "Lounge", "gaming" to "Gaming", "dev" to "Dev").forEach { (key, label) ->
                                val selected = template == key
                                Surface(
                                    color = if (selected) colors.brand else colors.inputBackground,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            template = key
                                            iconPreset = when (key) {
                                                "gaming" -> "gaming"
                                                "dev" -> "dev"
                                                else -> "music"
                                            }
                                        },
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            label,
                                            color = if (selected) Color.White else colors.textSecondary,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Discoverable in Browse", color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = discoverable, onCheckedChange = { discoverable = it })
                        }
                    }

                    "discord" -> {
                        Text(
                            "Paste any Discord invite link (e.g. discord.gg/yourcode) to pull its real name, icon, description, and invite channel into Concord.",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = discordUrl,
                            onValueChange = {
                                discordUrl = it
                                discordError = null
                            },
                            label = { Text("Discord Invite Link or Code") },
                            placeholder = { Text("https://discord.gg/abc123") },
                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                discordError = null
                                discordPreview = null
                                isFetchingDiscord = true
                                scope.launch {
                                    DiscordInviteImporter.fetchInvite(discordUrl)
                                        .onSuccess { preview ->
                                            discordPreview = preview
                                        }
                                        .onFailure { err ->
                                            discordError = err.localizedMessage ?: "Failed to fetch Discord invite."
                                        }
                                    isFetchingDiscord = false
                                }
                            },
                            enabled = discordUrl.isNotBlank() && !isFetchingDiscord,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.elevatedSurface, contentColor = colors.textPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (isFetchingDiscord) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = colors.brand)
                                Spacer(Modifier.width(8.dp))
                                Text("Looking up invite...")
                            } else {
                                Text("Fetch Server Info", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        if (discordError != null) {
                            Surface(
                                color = colors.dnd.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = discordError ?: "",
                                    color = colors.dnd,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        val preview = discordPreview
                        if (preview != null) {
                            Surface(
                                color = colors.cardBackground,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.brand.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (preview.iconUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = preview.iconUrl,
                                                contentDescription = "${preview.name} icon",
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(colors.brand),
                                                contentScale = ContentScale.Crop,
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(colors.brand),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    preview.name.take(2).uppercase(),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                preview.name,
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                            )
                                            val stats = buildList {
                                                if (preview.onlineCount > 0) add("${preview.onlineCount} online")
                                                if (preview.memberCount > 0) add("${preview.memberCount} members")
                                            }.joinToString(" • ")
                                            if (stats.isNotBlank()) {
                                                Text(stats, color = colors.online, fontSize = 11.5.sp)
                                            }
                                        }
                                    }
                                    if (preview.description.isNotBlank()) {
                                        Text(preview.description, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (preview.channelName.isNotBlank()) {
                                        Text(
                                            "Includes invite channel: #${preview.channelName}",
                                            color = colors.mentionChipText,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            }
                            Text(
                                "Starter channel set:",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textSecondary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("import" to "Minimal", "community" to "Lounge", "gaming" to "Gaming").forEach { (key, label) ->
                                    val selected = importTemplate == key
                                    Surface(
                                        color = if (selected) colors.brand else colors.inputBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { importTemplate = key },
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                            Text(label, color = if (selected) Color.White else colors.textSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            Text(
                                "Note: Discord's public invite API only shares server name, icon, description, counts, and the invite channel — private channels and message history aren't exposed.",
                                color = colors.textMuted,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                            )
                        }
                    }

                    else -> {
                        Text(
                            "Enter a 6-character Concord invite code (from a friend's Invite People sheet).",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = inviteCode,
                            onValueChange = { inviteCode = it.uppercase() },
                            label = { Text("Concord Invite Code") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (mode) {
                        "create" -> onCreateServer(name.ifBlank { "New Server" }, description, iconPreset, bannerColor, template, discoverable)
                        "discord" -> discordPreview?.let { onImportDiscord(it, importTemplate, discoverable) }
                        else -> onJoinByInvite(inviteCode)
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                enabled = when (mode) {
                    "create" -> name.isNotBlank()
                    "discord" -> discordPreview != null
                    else -> inviteCode.length >= 4
                },
            ) {
                Text(
                    when (mode) {
                        "create" -> "Create"
                        "discord" -> "Import Server"
                        else -> "Join"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
fun CreateChannelDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, topic: String, category: String, type: String, slowmode: Long, nsfw: Boolean) -> Unit,
) {
    val colors = LocalConcordColors.current
    var name by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("TEXT CHANNELS") }
    var type by remember { mutableStateOf("text") }
    var slowmode by remember { mutableStateOf("0") }
    var nsfw by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.sheetBackground,
        title = { Text("Create Channel", color = colors.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Channel Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "text" to Pair(Icons.Rounded.Tag, "Text"),
                        "voice" to Pair(Icons.Rounded.VolumeUp, "Voice"),
                        "announcement" to Pair(Icons.Rounded.Campaign, "News"),
                        "forum" to Pair(Icons.Rounded.Forum, "Forum"),
                    ).forEach { (key, pair) ->
                        val selected = type == key
                        Surface(
                            color = if (selected) colors.brand else colors.inputBackground,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    type = key
                                    if (key == "voice" && category == "TEXT CHANNELS") category = "VOICE CHANNELS"
                                },
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(pair.first, contentDescription = pair.second, tint = if (selected) Color.White else colors.textSecondary, modifier = Modifier.size(18.dp))
                                Text(pair.second, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else colors.textSecondary)
                            }
                        }
                    }
                }
                if (type != "voice") {
                    OutlinedTextField(
                        value = slowmode,
                        onValueChange = { slowmode = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Slowmode (seconds)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Age-Restricted (NSFW)", color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = nsfw, onCheckedChange = { nsfw = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(name, topic, category, type, slowmode.toLongOrNull() ?: 0L, nsfw)
                    onDismiss()
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InviteSheet(
    server: Server,
    onDismiss: () -> Unit,
    onCopied: (String) -> Unit,
) {
    val colors = LocalConcordColors.current
    val context = LocalContext.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.sheetBackground,
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text("Invite friends to ${server.name}", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text("Share this invite code so anyone on Concord can join.", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
            Spacer(Modifier.height(16.dp))
            Surface(
                color = colors.railBackground,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, colors.divider, RoundedCornerShape(12.dp)),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = server.inviteCode,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.brand,
                        fontWeight = FontWeight.Bold,
                    )
                    Row {
                        IconButton(onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Concord invite", server.inviteCode))
                            onCopied("Invite code copied")
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy invite code", tint = colors.textPrimary)
                        }
                        IconButton(onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, "Join my Concord server '${server.name}' with invite code: ${server.inviteCode}")
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Invite"))
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share invite", tint = colors.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverServersSheet(
    servers: List<Server>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onJoinOrOpen: (Server) -> Unit,
) {
    val colors = LocalConcordColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.sheetBackground,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text("Discover Communities", style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text("Find gaming squads, developer hubs, and chill hangout lounges.", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(servers, key = { it.id }) { srv ->
                    val alreadyMember = currentUserId in srv.memberUids
                    Surface(
                        color = colors.chatBackground,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, colors.divider, RoundedCornerShape(14.dp)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ServerIcon(
                                name = srv.name,
                                iconPreset = srv.iconPreset,
                                iconUrl = srv.iconUrl,
                                bannerColor = srv.bannerColor,
                                selected = false,
                                onClick = {
                                    onJoinOrOpen(srv)
                                    onDismiss()
                                },
                                size = 52.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(srv.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                                Text(
                                    srv.description.ifBlank { "${srv.memberUids.size} members" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textMuted,
                                    maxLines = 2,
                                )
                                Text(
                                    "${srv.memberUids.size} ${if (srv.memberUids.size == 1) "member" else "members"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.online,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onJoinOrOpen(srv)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (alreadyMember) colors.elevatedSurface else colors.brand,
                                ),
                            ) {
                                Text(if (alreadyMember) "Open" else "Join")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSettingsSheet(
    server: Server,
    channels: List<Channel>,
    roles: List<ServerRole>,
    auditLogs: List<AuditLog>,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onSaveOverview: (name: String, desc: String, preset: String, color: String, discoverable: Boolean, region: String, verification: String) -> Unit,
    onDeleteChannel: (Channel) -> Unit,
    onCreateRole: (name: String, color: String, level: Long, manageCh: Boolean, manageMsg: Boolean, kick: Boolean, mentionAll: Boolean) -> Unit,
    onDeleteRole: (ServerRole) -> Unit,
    onLeaveServer: () -> Unit,
    onDeleteServer: () -> Unit,
) {
    val colors = LocalConcordColors.current
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Channels", "Roles", "Audit Log")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.sheetBackground,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Text(
                text = "${server.name} Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(8.dp))
            ScrollableTabRow(
                selectedTabIndex = tabIndex,
                containerColor = colors.sheetBackground,
                contentColor = colors.brand,
                edgePadding = 16.dp,
            ) {
                tabs.forEachIndexed { i, title ->
                    Tab(
                        selected = tabIndex == i,
                        onClick = { tabIndex = i },
                        text = { Text(title, color = if (tabIndex == i) colors.textPrimary else colors.textMuted) },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (tabIndex) {
                    0 -> {
                        var sName by remember(server.id) { mutableStateOf(server.name) }
                        var sDesc by remember(server.id) { mutableStateOf(server.description) }
                        var sPreset by remember(server.id) { mutableStateOf(server.iconPreset) }
                        var sColor by remember(server.id) { mutableStateOf(server.bannerColor) }
                        var sDiscoverable by remember(server.id) { mutableStateOf(server.discoverable) }
                        var sRegion by remember(server.id) { mutableStateOf(server.region) }
                        var sVerify by remember(server.id) { mutableStateOf(server.verificationLevel) }

                        OutlinedTextField(value = sName, onValueChange = { sName = it }, label = { Text("Server Name") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = sDesc, onValueChange = { sDesc = it }, label = { Text("Description") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = sRegion, onValueChange = { sRegion = it }, label = { Text("Voice Region") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = sVerify, onValueChange = { sVerify = it }, label = { Text("Verification Level") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Public Discovery", color = colors.textPrimary)
                            Switch(checked = sDiscoverable, onCheckedChange = { if (isOwner) sDiscoverable = it }, enabled = isOwner)
                        }
                        if (isOwner) {
                            Button(
                                onClick = {
                                    onSaveOverview(sName, sDesc, sPreset, sColor, sDiscoverable, sRegion, sVerify)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Save Changes") }
                        }
                        HorizontalDivider(color = colors.divider)
                        if (isOwner) {
                            Button(
                                onClick = {
                                    onDeleteServer()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.dnd),
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Delete Server") }
                        } else {
                            Button(
                                onClick = {
                                    onLeaveServer()
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.dnd),
                                modifier = Modifier.fillMaxWidth(),
                            ) { Text("Leave Server") }
                        }
                    }
                    1 -> {
                        channels.forEach { ch ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("#${ch.name}", color = colors.textPrimary, modifier = Modifier.weight(1f))
                                Text(ch.category, color = colors.textMuted, style = MaterialTheme.typography.labelSmall)
                                if (isOwner) {
                                    IconButton(onClick = { onDeleteChannel(ch) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete channel", tint = colors.dnd)
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.divider)
                        }
                    }
                    2 -> {
                        var newRoleName by remember { mutableStateOf("") }
                        var newRoleColor by remember { mutableStateOf("#5865F2") }
                        if (isOwner) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newRoleName,
                                    onValueChange = { newRoleName = it },
                                    label = { Text("New Role") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    onClick = {
                                        if (newRoleName.isNotBlank()) {
                                            onCreateRole(newRoleName, newRoleColor, 40L, false, true, false, true)
                                            newRoleName = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                                ) { Icon(Icons.Rounded.Add, contentDescription = "Add role") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("#5865F2", "#23A55A", "#F0B232", "#F23F43", "#EB459E", "#00A8FC").forEach { hex ->
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(hex))
                                            .border(if (newRoleColor == hex) 2.dp else 0.dp, Color.White, CircleShape)
                                            .clickable { newRoleColor = hex },
                                    )
                                }
                            }
                        }
                        roles.forEach { role ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = parseHexColor(role.colorHex), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(role.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                    Text("Level ${role.level}", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                if (isOwner && role.level < 100L) {
                                    IconButton(onClick = { onDeleteRole(role) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete role", tint = colors.dnd)
                                    }
                                }
                            }
                            HorizontalDivider(color = colors.divider)
                        }
                    }
                    3 -> {
                        if (auditLogs.isEmpty()) {
                            Text("No audit events yet.", color = colors.textMuted)
                        } else {
                            auditLogs.forEach { log ->
                                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                    Text("${log.actorName} • ${log.action}", color = colors.textPrimary, style = MaterialTheme.typography.labelLarge)
                                    Text("${log.target} — ${formatMessageTimestamp(log.createdAt)}", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                HorizontalDivider(color = colors.divider)
                            }
                        }
                    }
                }
            }
        }
    }
}
