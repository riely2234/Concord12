package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Server
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.NitroPink
import com.example.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerActionSheet(
    server: Server,
    onlineCount: Int,
    hideMutedChannels: Boolean,
    allowServerDms: Boolean,
    notificationsMuted: Boolean,
    onDismiss: () -> Unit,
    onBoost: () -> Unit,
    onInvite: () -> Unit,
    onToggleNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onMarkAsRead: () -> Unit,
    onCreateChannel: () -> Unit,
    onCreateCategory: (String) -> Unit,
    onCreateEvent: (title: String, details: String) -> Unit,
    onEditPerServerProfile: () -> Unit,
    onToggleHideMuted: (Boolean) -> Unit,
    onToggleAllowDms: (Boolean) -> Unit,
) {
    val colors = LocalConcordColors.current
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.railBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.textMuted.copy(alpha = 0.45f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            // Top Server Identity Header matching Screenshot 161547
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                if (server.iconUrl.isNotBlank()) {
                    AsyncImage(
                        model = server.iconUrl,
                        contentDescription = "${server.name} icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(parseHexColor(server.bannerColor, colors.brand)),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(parseHexColor(server.bannerColor, colors.brand)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = server.name.trim().split(" ").filter { it.isNotBlank() }
                                .take(2).joinToString("") { it.first().uppercase() }.ifBlank { "S" },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = server.name,
                    color = colors.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(colors.online),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${onlineCount.coerceAtLeast(1)} Online",
                            color = colors.textSecondary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(colors.textMuted),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${server.memberUids.size} ${if (server.memberUids.size == 1) "Member" else "Members"}",
                            color = colors.textSecondary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 4 Quick Action Squircles: Boost | Invite | Notifications | Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ServerQuickAction(
                    icon = Icons.Rounded.Diamond,
                    label = "Boost",
                    iconTint = NitroPink,
                    onClick = {
                        onBoost()
                        onDismiss()
                    },
                )
                ServerQuickAction(
                    icon = Icons.Rounded.PersonAdd,
                    label = "Invite",
                    onClick = {
                        onDismiss()
                        onInvite()
                    },
                )
                ServerQuickAction(
                    icon = if (notificationsMuted) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                    label = if (notificationsMuted) "Muted" else "Notifications",
                    onClick = onToggleNotifications,
                )
                ServerQuickAction(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    testTag = "server_action_settings",
                    onClick = {
                        onDismiss()
                        onOpenSettings()
                    },
                )
            }

            Spacer(Modifier.height(14.dp))

            // Mark As Read
            DiscordSettingsGroup {
                DiscordSettingsRow(
                    title = "Mark As Read",
                    showChevron = false,
                    onClick = {
                        onMarkAsRead()
                        onDismiss()
                    },
                )
            }

            Spacer(Modifier.height(14.dp))

            // Creation Group
            DiscordSettingsGroup {
                DiscordSettingsRow(
                    title = "Create Channel",
                    showChevron = false,
                    onClick = {
                        onDismiss()
                        onCreateChannel()
                    },
                )
                DiscordSettingsDivider()
                DiscordSettingsRow(
                    title = "Create Category",
                    showChevron = false,
                    onClick = { showCategoryDialog = true },
                )
                DiscordSettingsDivider()
                DiscordSettingsRow(
                    title = "Create Event",
                    showChevron = false,
                    onClick = { showEventDialog = true },
                )
            }

            Spacer(Modifier.height(14.dp))

            // Profile & Privacy Group
            DiscordSettingsGroup {
                DiscordSettingsRow(
                    title = "Edit Per-server Profile",
                    showChevron = false,
                    onClick = {
                        onDismiss()
                        onEditPerServerProfile()
                    },
                )
                DiscordSettingsDivider()
                DiscordSettingsSwitchRow(
                    title = "Hide Muted Channels",
                    checked = hideMutedChannels,
                    onCheckedChange = onToggleHideMuted,
                )
                DiscordSettingsDivider()
                DiscordSettingsSwitchRow(
                    title = "Allow Direct Messages",
                    subtitle = "Anyone in the server can message you",
                    checked = allowServerDms,
                    onCheckedChange = onToggleAllowDms,
                )
            }
        }
    }

    if (showCategoryDialog) {
        var catName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("Create Category", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = catName,
                    onValueChange = { catName = it },
                    label = { Text("Category Name") },
                    placeholder = { Text("e.g. PROJECTS") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (catName.isNotBlank()) {
                            onCreateCategory(catName.trim().uppercase())
                            showCategoryDialog = false
                            onDismiss()
                        }
                    },
                    enabled = catName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showEventDialog) {
        var title by remember { mutableStateOf("") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showEventDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("Create Server Event", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Event Topic") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Time & Details") },
                        placeholder = { Text("Tonight at 8 PM") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onCreateEvent(title.trim(), details.trim())
                            showEventDialog = false
                            onDismiss()
                        }
                    },
                    enabled = title.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                ) { Text("Post Event") }
            },
            dismissButton = {
                TextButton(onClick = { showEventDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ServerQuickAction(
    icon: ImageVector,
    label: String,
    iconTint: Color? = null,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    val colors = LocalConcordColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        Surface(
            color = colors.sidebarBackground,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.size(54.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint ?: colors.textPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}
