package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.ViewQuilt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditLog
import com.example.data.Channel
import com.example.data.Server
import com.example.data.ServerMember
import com.example.data.ServerRole
import com.example.data.SlashCommandProcessor
import com.example.ui.components.OwnerCrownIcon
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatMessageTimestamp
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.parseHexColor

private enum class ServerSettingsPage(val title: String) {
    ROOT("Server Settings"),
    OVERVIEW("Overview"),
    CHANNELS("Channels"),
    INTEGRATIONS("Integrations"),
    TAG("Server Tag"),
    TEMPLATE("Server Template"),
    EMOJI("Emoji"),
    STICKERS("Stickers"),
    MEMBERS("Members"),
    ROLES("Roles"),
    INVITES("Invites"),
    MODERATION("Moderation"),
    AUTOMOD("AutoMod"),
    AUDIT_LOG("Audit Log"),
    BANS("Bans"),
    SECURITY("Security"),
    COMMUNITY("Community"),
}

@Composable
fun ServerSettingsScreen(
    server: Server,
    channels: List<Channel>,
    members: List<ServerMember>,
    roles: List<ServerRole>,
    auditLogs: List<AuditLog>,
    isOwner: Boolean,
    onDismiss: () -> Unit,
    onSaveOverview: (name: String, desc: String, preset: String, color: String, discoverable: Boolean, region: String, verification: String) -> Unit,
    onCreateChannel: () -> Unit,
    onDeleteChannel: (Channel) -> Unit,
    onCreateRole: (name: String, color: String, level: Long, manageCh: Boolean, manageMsg: Boolean, kick: Boolean, mentionAll: Boolean) -> Unit,
    onDeleteRole: (ServerRole) -> Unit,
    onLeaveServer: () -> Unit,
    onDeleteServer: () -> Unit,
    onCopied: (String) -> Unit,
) {
    val colors = LocalConcordColors.current
    var page by remember { mutableStateOf(ServerSettingsPage.ROOT) }

    BackHandler {
        if (page == ServerSettingsPage.ROOT) onDismiss() else page = ServerSettingsPage.ROOT
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.railBackground)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        // Centered Discord Mobile Top Bar (Screenshot 161553 / 161557 / 161559)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
            IconButton(
                onClick = { if (page == ServerSettingsPage.ROOT) onDismiss() else page = ServerSettingsPage.ROOT },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag("server_settings_close"),
            ) {
                Icon(
                    imageVector = if (page == ServerSettingsPage.ROOT) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (page == ServerSettingsPage.ROOT) "Close server settings" else "Back",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = page.title,
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp),
        ) {
            when (page) {
                ServerSettingsPage.ROOT -> {
                    DiscordSectionHeader("Settings")
                    DiscordSettingsGroup {
                        DiscordSettingsRow("Overview", Icons.Rounded.Info) { page = ServerSettingsPage.OVERVIEW }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Channels", Icons.AutoMirrored.Rounded.FormatListBulleted) { page = ServerSettingsPage.CHANNELS }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Integrations", Icons.Rounded.Extension) { page = ServerSettingsPage.INTEGRATIONS }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Server Tag", Icons.Rounded.Label) { page = ServerSettingsPage.TAG }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Server Template", Icons.Rounded.ViewQuilt) { page = ServerSettingsPage.TEMPLATE }
                    }

                    DiscordSectionHeader("Expression")
                    DiscordSettingsGroup {
                        DiscordSettingsRow("Emoji", Icons.Rounded.EmojiEmotions) { page = ServerSettingsPage.EMOJI }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Stickers", Icons.Rounded.StickyNote2) { page = ServerSettingsPage.STICKERS }
                    }

                    DiscordSectionHeader("People")
                    DiscordSettingsGroup {
                        DiscordSettingsRow("Members", Icons.Rounded.People, valueText = "${members.size}") { page = ServerSettingsPage.MEMBERS }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Roles", Icons.Rounded.AdminPanelSettings, valueText = "${roles.size}") { page = ServerSettingsPage.ROLES }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Invites", Icons.Rounded.Link) { page = ServerSettingsPage.INVITES }
                    }

                    DiscordSectionHeader("Moderation")
                    DiscordSettingsGroup {
                        DiscordSettingsRow("Moderation", Icons.Rounded.Shield) { page = ServerSettingsPage.MODERATION }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("AutoMod", Icons.Rounded.SmartToy) { page = ServerSettingsPage.AUTOMOD }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Audit Log", Icons.AutoMirrored.Rounded.ReceiptLong) { page = ServerSettingsPage.AUDIT_LOG }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Bans", Icons.Rounded.Gavel) { page = ServerSettingsPage.BANS }
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Security", Icons.Rounded.Security) { page = ServerSettingsPage.SECURITY }
                    }

                    DiscordSectionHeader("Community")
                    DiscordSettingsGroup {
                        DiscordSettingsRow(
                            title = if (server.discoverable) "Community Enabled" else "Enable Community",
                            icon = Icons.Rounded.Groups,
                        ) { page = ServerSettingsPage.COMMUNITY }
                    }
                }

                ServerSettingsPage.OVERVIEW -> ServerOverviewSubPage(server, isOwner, onSaveOverview, onLeaveServer, onDeleteServer, onDismiss)
                ServerSettingsPage.CHANNELS -> ServerChannelsSubPage(channels, isOwner, onCreateChannel, onDeleteChannel)
                ServerSettingsPage.INTEGRATIONS -> ServerIntegrationsSubPage()
                ServerSettingsPage.TAG -> ServerTagSubPage(server, onCopied)
                ServerSettingsPage.TEMPLATE -> ServerTemplateSubPage(server, channels, onCopied)
                ServerSettingsPage.EMOJI -> ServerExpressionSubPage(
                    title = "Default Reaction Emoji",
                    items = listOf("👍", "❤️", "😂", "🔥", "🎉", "👀", "💯", "✨", "🙌", "😭", "💀", "🚀"),
                )
                ServerSettingsPage.STICKERS -> ServerExpressionSubPage(
                    title = "Sticker Pack Preview",
                    items = listOf("👋", "🎮", "🎧", "⚡", "🏆", "☕", "🍕", "🌙"),
                )
                ServerSettingsPage.MEMBERS -> ServerMembersSubPage(members)
                ServerSettingsPage.ROLES -> ServerRolesSubPage(roles, isOwner, onCreateRole, onDeleteRole)
                ServerSettingsPage.INVITES -> ServerInvitesSubPage(server, onCopied)
                ServerSettingsPage.MODERATION -> ServerModerationSubPage(server, isOwner, onSaveOverview)
                ServerSettingsPage.AUTOMOD -> ServerInfoCardSubPage(
                    title = "AutoMod Rules",
                    body = "Built-in spam protection and mention-flood limits are active. Verification level is currently set to ${server.verificationLevel}.",
                )
                ServerSettingsPage.AUDIT_LOG -> ServerAuditLogSubPage(auditLogs)
                ServerSettingsPage.BANS -> ServerInfoCardSubPage(
                    title = "No Banned Members",
                    body = "Everyone currently behaves well in ${server.name}. Moderation actions appear in the Audit Log.",
                )
                ServerSettingsPage.SECURITY -> ServerInfoCardSubPage(
                    title = "Server Security",
                    body = "All server messages and membership records are protected by Concord's Google Sign-In identity check and Firestore security rules.",
                )
                ServerSettingsPage.COMMUNITY -> ServerCommunitySubPage(server, isOwner, onSaveOverview)
            }
        }
    }
}

@Composable
private fun ServerOverviewSubPage(
    server: Server,
    isOwner: Boolean,
    onSaveOverview: (String, String, String, String, Boolean, String, String) -> Unit,
    onLeaveServer: () -> Unit,
    onDeleteServer: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = LocalConcordColors.current
    var sName by remember(server.id) { mutableStateOf(server.name) }
    var sDesc by remember(server.id) { mutableStateOf(server.description) }
    var sRegion by remember(server.id) { mutableStateOf(server.region) }
    var sVerify by remember(server.id) { mutableStateOf(server.verificationLevel) }
    var sDiscoverable by remember(server.id) { mutableStateOf(server.discoverable) }

    Spacer(Modifier.height(8.dp))
    DiscordSettingsGroup {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = sName, onValueChange = { sName = it }, label = { Text("Server Name") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sDesc, onValueChange = { sDesc = it }, label = { Text("Description") }, enabled = isOwner, maxLines = 3, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sRegion, onValueChange = { sRegion = it }, label = { Text("Voice Region") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sVerify, onValueChange = { sVerify = it }, label = { Text("Verification Level") }, enabled = isOwner, modifier = Modifier.fillMaxWidth())
        }
        DiscordSettingsDivider()
        DiscordSettingsSwitchRow(
            title = "Public Discovery",
            subtitle = "Show this server in Discover Communities",
            checked = sDiscoverable,
            onCheckedChange = { if (isOwner) sDiscoverable = it },
        )
    }
    if (isOwner) {
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = { onSaveOverview(sName, sDesc, server.iconPreset, server.bannerColor, sDiscoverable, sRegion, sVerify) },
            colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(48.dp),
        ) { Text("Save Changes", fontWeight = FontWeight.Bold) }
    }
    Spacer(Modifier.height(18.dp))
    DiscordSettingsGroup {
        DiscordSettingsRow(
            title = if (isOwner) "Delete Server" else "Leave Server",
            titleColor = colors.dnd,
            icon = Icons.Rounded.Delete,
            iconTint = colors.dnd,
            showChevron = false,
            onClick = {
                if (isOwner) onDeleteServer() else onLeaveServer()
                onDismiss()
            },
        )
    }
}

@Composable
private fun ServerChannelsSubPage(
    channels: List<Channel>,
    isOwner: Boolean,
    onCreateChannel: () -> Unit,
    onDeleteChannel: (Channel) -> Unit,
) {
    val colors = LocalConcordColors.current
    Spacer(Modifier.height(8.dp))
    if (isOwner) {
        Button(
            onClick = onCreateChannel,
            colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(48.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Create Channel", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(14.dp))
    }
    DiscordSettingsGroup {
        channels.forEachIndexed { idx, ch ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("#${ch.name}", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(ch.category, color = colors.textMuted, fontSize = 12.sp)
                }
                if (isOwner) {
                    IconButton(onClick = { onDeleteChannel(ch) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete channel", tint = colors.dnd)
                    }
                }
            }
            if (idx < channels.lastIndex) DiscordSettingsDivider()
        }
    }
}

@Composable
private fun ServerIntegrationsSubPage() {
    val colors = LocalConcordColors.current
    DiscordSectionHeader("Built-in Slash Commands")
    DiscordSettingsGroup {
        SlashCommandProcessor.commands.forEachIndexed { idx, cmd ->
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(cmd.usage, color = colors.mentionChipText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(cmd.description, color = colors.textMuted, fontSize = 12.5.sp)
            }
            if (idx < SlashCommandProcessor.commands.lastIndex) DiscordSettingsDivider()
        }
    }
}

@Composable
private fun ServerTagSubPage(server: Server, onCopied: (String) -> Unit) {
    val colors = LocalConcordColors.current
    val context = LocalContext.current
    val tag = remember(server.name) {
        server.name.filter { it.isLetterOrDigit() }.take(4).uppercase().ifBlank { "CNCD" }
    }
    Spacer(Modifier.height(12.dp))
    DiscordSettingsGroup {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                color = colors.brand.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.border(1.dp, colors.brand, RoundedCornerShape(10.dp)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.brand, modifier = Modifier.size(16.dp))
                    Text(tag, color = colors.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, letterSpacing = 1.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Members can display this tag beside their username.", color = colors.textMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("Server tag", tag))
                    onCopied("Copied tag $tag")
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.elevatedSurface, contentColor = colors.textPrimary),
                shape = RoundedCornerShape(14.dp),
            ) { Text("Copy Tag") }
        }
    }
}

@Composable
private fun ServerTemplateSubPage(server: Server, channels: List<Channel>, onCopied: (String) -> Unit) {
    val context = LocalContext.current
    val summary = remember(server.name, channels) {
        "${server.name} template:\n" + channels.joinToString("\n") { "${it.category}: #${it.name} (${it.type})" }
    }
    Spacer(Modifier.height(12.dp))
    DiscordSettingsGroup {
        DiscordSettingsRow(
            title = "Copy Template Layout",
            subtitle = "${channels.size} channels included",
            icon = Icons.Rounded.ContentCopy,
            showChevron = false,
            onClick = {
                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cb.setPrimaryClip(ClipData.newPlainText("Server template", summary))
                onCopied("Template copied to clipboard")
            },
        )
    }
}

@Composable
private fun ServerExpressionSubPage(title: String, items: List<String>) {
    val colors = LocalConcordColors.current
    DiscordSectionHeader(title)
    DiscordSettingsGroup {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.chunked(4).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    rowItems.forEach { emoji ->
                        Surface(
                            color = colors.cardBackground,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.size(56.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 26.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ServerMembersSubPage(members: List<ServerMember>) {
    val colors = LocalConcordColors.current
    DiscordSectionHeader("${members.size} Members")
    DiscordSettingsGroup {
        members.forEachIndexed { idx, m ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(m.displayName, m.avatarUrl, size = 38.dp, status = m.status, cutoutColor = colors.sidebarBackground)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(m.nickname.ifBlank { m.displayName }, color = parseHexColor(m.roleColor, colors.textPrimary), fontWeight = FontWeight.SemiBold)
                        if (m.roleName == "Owner") {
                            Spacer(Modifier.width(4.dp))
                            OwnerCrownIcon()
                        }
                    }
                    Text(m.roleName, color = colors.textMuted, fontSize = 12.sp)
                }
            }
            if (idx < members.lastIndex) DiscordSettingsDivider()
        }
    }
}

@Composable
private fun ServerRolesSubPage(
    roles: List<ServerRole>,
    isOwner: Boolean,
    onCreateRole: (String, String, Long, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onDeleteRole: (ServerRole) -> Unit,
) {
    val colors = LocalConcordColors.current
    var newRoleName by remember { mutableStateOf("") }
    var newRoleColor by remember { mutableStateOf("#5865F2") }
    if (isOwner) {
        Spacer(Modifier.height(8.dp))
        DiscordSettingsGroup {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newRoleName,
                        onValueChange = { newRoleName = it },
                        label = { Text("New Role Name") },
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
                        modifier = Modifier.height(48.dp),
                    ) { Icon(Icons.Rounded.Add, contentDescription = "Add role") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#5865F2", "#23A55A", "#F0B232", "#F23F43", "#EB459E", "#00A8FC").forEach { hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(if (newRoleColor == hex) 2.5.dp else 0.dp, colors.textPrimary, CircleShape)
                                .clickable { newRoleColor = hex },
                        )
                    }
                }
            }
        }
    }
    DiscordSectionHeader("Server Roles")
    DiscordSettingsGroup {
        roles.forEachIndexed { idx, role ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = parseHexColor(role.colorHex), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(role.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Level ${role.level}", color = colors.textMuted, fontSize = 12.sp)
                }
                if (isOwner && role.level < 100L) {
                    IconButton(onClick = { onDeleteRole(role) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete role", tint = colors.dnd)
                    }
                }
            }
            if (idx < roles.lastIndex) DiscordSettingsDivider()
        }
    }
}

@Composable
private fun ServerInvitesSubPage(server: Server, onCopied: (String) -> Unit) {
    val colors = LocalConcordColors.current
    val context = LocalContext.current
    Spacer(Modifier.height(12.dp))
    DiscordSettingsGroup {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Permanent Invite Code", color = colors.textMuted, fontSize = 12.sp)
                Text(server.inviteCode, color = colors.brand, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
            }
            Row {
                IconButton(onClick = {
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cb.setPrimaryClip(ClipData.newPlainText("Concord invite", server.inviteCode))
                    onCopied("Invite code copied")
                }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy invite code", tint = colors.textPrimary)
                }
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        putExtra(Intent.EXTRA_TEXT, "Join ${server.name} on Concord: ${server.inviteCode}")
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Invite"))
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share invite", tint = colors.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun ServerModerationSubPage(
    server: Server,
    isOwner: Boolean,
    onSaveOverview: (String, String, String, String, Boolean, String, String) -> Unit,
) {
    val colors = LocalConcordColors.current
    DiscordSectionHeader("Verification Level")
    DiscordSettingsGroup {
        listOf("Low", "Medium", "High").forEachIndexed { idx, level ->
            val selected = server.verificationLevel.equals(level, ignoreCase = true)
            DiscordSettingsRow(
                title = level,
                subtitle = when (level) {
                    "Low" -> "Verified account required"
                    "Medium" -> "Account age safety check"
                    else -> "Strict server safety check"
                },
                valueText = if (selected) "Active" else null,
                showChevron = false,
                onClick = {
                    if (isOwner) {
                        onSaveOverview(server.name, server.description, server.iconPreset, server.bannerColor, server.discoverable, server.region, level)
                    }
                },
            )
            if (idx < 2) DiscordSettingsDivider()
        }
    }
    if (!isOwner) {
        Text(
            "Only the server owner can change verification settings.",
            color = colors.textMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun ServerAuditLogSubPage(auditLogs: List<AuditLog>) {
    val colors = LocalConcordColors.current
    Spacer(Modifier.height(10.dp))
    if (auditLogs.isEmpty()) {
        ServerInfoCardSubPage("No Audit Events", "Channel, role, and settings changes will show up here.")
    } else {
        DiscordSettingsGroup {
            auditLogs.forEachIndexed { idx, log ->
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("${log.actorName} • ${log.action}", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp)
                    Text("${log.target} — ${formatMessageTimestamp(log.createdAt)}", color = colors.textMuted, fontSize = 12.sp)
                }
                if (idx < auditLogs.lastIndex) DiscordSettingsDivider()
            }
        }
    }
}

@Composable
private fun ServerCommunitySubPage(
    server: Server,
    isOwner: Boolean,
    onSaveOverview: (String, String, String, String, Boolean, String, String) -> Unit,
) {
    Spacer(Modifier.height(12.dp))
    DiscordSettingsGroup {
        DiscordSettingsSwitchRow(
            title = "Public Community Discovery",
            subtitle = "Allow anyone on Concord to browse and join ${server.name}",
            checked = server.discoverable,
            onCheckedChange = { enabled ->
                if (isOwner) {
                    onSaveOverview(server.name, server.description, server.iconPreset, server.bannerColor, enabled, server.region, server.verificationLevel)
                }
            },
        )
    }
}

@Composable
private fun ServerInfoCardSubPage(title: String, body: String) {
    val colors = LocalConcordColors.current
    Spacer(Modifier.height(12.dp))
    DiscordSettingsGroup {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(body, color = colors.textSecondary, fontSize = 13.5.sp, lineHeight = 19.sp)
        }
    }
}
