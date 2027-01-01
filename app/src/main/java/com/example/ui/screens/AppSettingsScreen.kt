package com.example.ui.screens

import android.os.Build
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AppPreferences
import com.example.data.UserProfile
import com.example.ui.components.UnreadClosePill
import com.example.ui.theme.ConcordThemeMode
import com.example.ui.theme.LocalConcordColors

private enum class AppSettingsPage(val title: String) {
    ROOT("Settings"),
    ACCOUNT("Account"),
    CONTENT_SOCIAL("Content & Social"),
    PRIVACY("Data & Privacy"),
    DEVICES("Devices"),
    VOICE("Voice & Video"),
    APPEARANCE("Appearance"),
    ACCESSIBILITY("Accessibility"),
    CHAT("Chat"),
    NOTIFICATIONS("Notifications"),
    CLIENT_INFO("Client Info"),
}

@Composable
fun AppSettingsScreen(
    profile: UserProfile?,
    preferences: AppPreferences,
    unreadCount: Int,
    onDismiss: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenRecap: () -> Unit,
    onOpenSlashGuide: () -> Unit,
    onSetThemeMode: (ConcordThemeMode) -> Unit,
    onSetCompactMode: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetNoiseSuppression: (Boolean) -> Unit,
    onSetPushToTalk: (Boolean) -> Unit,
    onSetInputSensitivity: (Float) -> Unit,
    onSetMentionAlerts: (Boolean) -> Unit,
    onSetDmAlerts: (Boolean) -> Unit,
    onSetAllowServerDms: (Boolean) -> Unit,
    onSetReadReceipts: (Boolean) -> Unit,
    onSetExplicitFilter: (Boolean) -> Unit,
    onSetTypingIndicator: (Boolean) -> Unit,
    onResetPreferences: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = LocalConcordColors.current
    var page by remember { mutableStateOf(AppSettingsPage.ROOT) }
    var search by remember { mutableStateOf("") }
    var showWhatsNew by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val themeLabel = when (preferences.themeMode) {
        ConcordThemeMode.DARK -> "Ash"
        ConcordThemeMode.MIDNIGHT -> "Midnight"
        ConcordThemeMode.LIGHT -> "Light"
    }
    val matches: (String) -> Boolean = { label ->
        search.isBlank() || label.contains(search.trim(), ignoreCase = true)
    }

    BackHandler {
        if (page == AppSettingsPage.ROOT) onDismiss() else page = AppSettingsPage.ROOT
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.railBackground)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        // Top Header (Screenshot 161744 / 161747 / 161751)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (page == AppSettingsPage.ROOT) {
                UnreadClosePill(
                    unreadCount = unreadCount,
                    onClick = onDismiss,
                    modifier = Modifier.testTag("app_settings_close"),
                )
            } else {
                IconButton(onClick = { page = AppSettingsPage.ROOT }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = page.title,
                color = colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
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
                AppSettingsPage.ROOT -> {
                    // Outlined Search Box matching Screenshot 161744
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .height(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.sidebarBackground.copy(alpha = 0.65f))
                            .border(1.dp, colors.divider, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (search.isEmpty()) {
                                Text("Search", color = colors.textMuted, fontSize = 15.5.sp)
                            }
                            BasicTextField(
                                value = search,
                                onValueChange = { search = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary, fontSize = 15.5.sp),
                                cursorBrush = SolidColor(colors.brand),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    // Account Settings
                    val accountRows = listOf("Account", "Content & Social", "Data & Privacy", "Devices", "Connected Apps", "Slash Commands")
                    if (accountRows.any(matches)) {
                        DiscordSectionHeader("Account Settings")
                        DiscordSettingsGroup {
                            var added = false
                            if (matches("Account")) {
                                DiscordSettingsRow("Account", Icons.Rounded.AccountCircle) { page = AppSettingsPage.ACCOUNT }
                                added = true
                            }
                            if (matches("Content & Social")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Content & Social", Icons.Rounded.Security) { page = AppSettingsPage.CONTENT_SOCIAL }
                                added = true
                            }
                            if (matches("Data & Privacy")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Data & Privacy", Icons.Rounded.Shield) { page = AppSettingsPage.PRIVACY }
                                added = true
                            }
                            if (matches("Devices")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Devices", Icons.Rounded.Devices) { page = AppSettingsPage.DEVICES }
                                added = true
                            }
                            if (matches("Connected Apps")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Connected Apps", Icons.Rounded.Link, valueText = "Google") { page = AppSettingsPage.ACCOUNT }
                                added = true
                            }
                            if (matches("Slash Commands")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Slash Commands", Icons.Rounded.Terminal, onClick = onOpenSlashGuide)
                            }
                        }
                    }

                    // Community & Highlights
                    if (matches("Checkpoint") || matches("Discover") || matches("Display Name Studio")) {
                        DiscordSectionHeader("Perks & Discovery")
                        DiscordSettingsGroup {
                            var added = false
                            if (matches("Display Name Studio")) {
                                DiscordSettingsRow("Display Name Studio", Icons.Rounded.Diamond, onClick = onOpenEditProfile)
                                added = true
                            }
                            if (matches("Checkpoint")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Checkpoint 2027", Icons.Rounded.EmojiEvents, onClick = onOpenRecap)
                                added = true
                            }
                            if (matches("Discover")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Discover Communities", Icons.Rounded.Explore, onClick = onOpenDiscover)
                            }
                        }
                    }

                    // App Settings
                    val appRows = listOf("Voice & Video", "Appearance", "Accessibility", "Language", "Chat", "Typing Indicator", "Notifications")
                    if (appRows.any(matches)) {
                        DiscordSectionHeader("App Settings")
                        DiscordSettingsGroup {
                            var added = false
                            if (matches("Voice & Video")) {
                                DiscordSettingsRow(
                                    "Voice & Video",
                                    Icons.Rounded.Mic,
                                    valueText = if (preferences.pushToTalk) "Push to Talk" else "Voice Activity",
                                ) { page = AppSettingsPage.VOICE }
                                added = true
                            }
                            if (matches("Appearance")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Appearance", Icons.Rounded.Palette, valueText = themeLabel) { page = AppSettingsPage.APPEARANCE }
                                added = true
                            }
                            if (matches("Accessibility")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Accessibility", Icons.Rounded.AccessibilityNew, valueText = "${(preferences.messageFontScale * 100).toInt()}%") { page = AppSettingsPage.ACCESSIBILITY }
                                added = true
                            }
                            if (matches("Language")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Language", Icons.Rounded.Translate, valueText = "English, US", showChevron = false) {}
                                added = true
                            }
                            if (matches("Chat")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Chat", Icons.Rounded.Forum, valueText = if (preferences.compactMode) "Compact" else "Cozy") { page = AppSettingsPage.CHAT }
                                added = true
                            }
                            if (matches("Typing Indicator")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsSwitchRow(
                                    title = "Typing Indicator",
                                    subtitle = "Show when friends are typing",
                                    icon = Icons.Rounded.MoreHoriz,
                                    badgeText = "NEW",
                                    checked = preferences.typingIndicator,
                                    onCheckedChange = onSetTypingIndicator,
                                )
                                added = true
                            }
                            if (matches("Notifications")) {
                                if (added) DiscordSettingsDivider()
                                DiscordSettingsRow("Notifications", Icons.Rounded.Notifications) { page = AppSettingsPage.NOTIFICATIONS }
                            }
                        }
                    }

                    // What's New
                    if (matches("What's New")) {
                        DiscordSectionHeader("What's New")
                        DiscordSettingsGroup {
                            DiscordSettingsRow("What's New", Icons.Rounded.Info) { showWhatsNew = true }
                        }
                    }

                    // Log Out standalone card (Screenshot 161751!)
                    if (matches("Log Out")) {
                        Spacer(Modifier.height(16.dp))
                        DiscordSettingsGroup {
                            DiscordSettingsRow(
                                title = "Log Out",
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                iconTint = colors.dnd,
                                titleColor = colors.dnd,
                                showChevron = false,
                                testTag = "sign_out_button",
                                onClick = {
                                    onDismiss()
                                    onSignOut()
                                },
                            )
                        }
                    }

                    // Developer Settings (Screenshot 161751!)
                    DiscordSectionHeader("Developer Settings")
                    DiscordSettingsGroup {
                        DiscordSettingsRow(
                            title = "App Version",
                            icon = Icons.Rounded.Info,
                            valueText = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            showChevron = false,
                            onClick = { page = AppSettingsPage.CLIENT_INFO },
                        )
                        DiscordSettingsDivider()
                        DiscordSettingsRow(
                            title = "Device Info",
                            icon = Icons.Rounded.PhoneAndroid,
                            valueText = "${Build.MODEL} (${Build.VERSION.SDK_INT})",
                            showChevron = false,
                            onClick = { page = AppSettingsPage.CLIENT_INFO },
                        )
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Client Info", Icons.Rounded.Assessment) { page = AppSettingsPage.CLIENT_INFO }
                        DiscordSettingsDivider()
                        DiscordSettingsRow(
                            title = "Cache Actions",
                            icon = Icons.Rounded.CleaningServices,
                            onClick = { showResetConfirm = true },
                        )
                    }
                }

                AppSettingsPage.ACCOUNT -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsRow("Display Name", valueText = profile?.displayName ?: "User", onClick = onOpenEditProfile)
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Username", valueText = profile?.handle ?: "user", onClick = onOpenEditProfile)
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Sign-In Provider", valueText = "Google", showChevron = false) {}
                    }
                }

                AppSettingsPage.CONTENT_SOCIAL -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsSwitchRow("Allow DMs from Server Members", preferences.allowServerDms, onSetAllowServerDms)
                        DiscordSettingsDivider()
                        DiscordSettingsSwitchRow("Explicit Media Filter", preferences.explicitFilter, onSetExplicitFilter)
                    }
                }

                AppSettingsPage.PRIVACY -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsSwitchRow("Send Read Receipts", preferences.readReceipts, onSetReadReceipts)
                        DiscordSettingsDivider()
                        DiscordSettingsSwitchRow("Typing Indicator", preferences.typingIndicator, onSetTypingIndicator)
                    }
                }

                AppSettingsPage.DEVICES -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsRow(
                            title = Build.MODEL,
                            subtitle = "Android ${Build.VERSION.RELEASE} • Current session",
                            icon = Icons.Rounded.PhoneAndroid,
                            showChevron = false,
                            onClick = {},
                        )
                    }
                }

                AppSettingsPage.VOICE -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsSwitchRow("Noise Suppression", preferences.noiseSuppression, onSetNoiseSuppression)
                        DiscordSettingsDivider()
                        DiscordSettingsSwitchRow("Push to Talk Mode", preferences.pushToTalk, onSetPushToTalk)
                        DiscordSettingsDivider()
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text("Input Sensitivity (${(preferences.inputSensitivity * 100).toInt()}%)", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Slider(value = preferences.inputSensitivity, onValueChange = onSetInputSensitivity, valueRange = 0.05f..0.85f)
                        }
                    }
                }

                AppSettingsPage.APPEARANCE -> {
                    DiscordSectionHeader("Theme")
                    DiscordSettingsGroup {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ConcordThemeMode.entries.forEach { mode ->
                                    val selected = preferences.themeMode == mode
                                    Surface(
                                        color = if (selected) colors.brand else colors.cardBackground,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onSetThemeMode(mode) },
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = when (mode) {
                                                    ConcordThemeMode.DARK -> "Ash"
                                                    ConcordThemeMode.MIDNIGHT -> "Midnight"
                                                    ConcordThemeMode.LIGHT -> "Light"
                                                },
                                                color = if (selected) Color.White else colors.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    DiscordSectionHeader("Message Display")
                    DiscordSettingsGroup {
                        DiscordSettingsSwitchRow("Compact Message Display", preferences.compactMode, onSetCompactMode)
                        DiscordSettingsDivider()
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text("Chat Font Scale (${(preferences.messageFontScale * 100).toInt()}%)", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Slider(value = preferences.messageFontScale, onValueChange = onSetFontScale, valueRange = 0.85f..1.3f)
                        }
                    }
                }

                AppSettingsPage.ACCESSIBILITY -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                            Text("Chat Font Scale (${(preferences.messageFontScale * 100).toInt()}%)", color = colors.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
                            Slider(value = preferences.messageFontScale, onValueChange = onSetFontScale, valueRange = 0.85f..1.3f)
                        }
                    }
                }

                AppSettingsPage.CHAT -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsSwitchRow("Compact Message Display", preferences.compactMode, onSetCompactMode)
                        DiscordSettingsDivider()
                        DiscordSettingsSwitchRow("Typing Indicator", preferences.typingIndicator, onSetTypingIndicator)
                    }
                }

                AppSettingsPage.NOTIFICATIONS -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsSwitchRow("Mention & Reply Alerts", preferences.mentionAlerts, onSetMentionAlerts)
                        DiscordSettingsDivider()
                        DiscordSettingsSwitchRow("Direct Message Alerts", preferences.dmAlerts, onSetDmAlerts)
                    }
                }

                AppSettingsPage.CLIENT_INFO -> {
                    Spacer(Modifier.height(10.dp))
                    DiscordSettingsGroup {
                        DiscordSettingsRow("App", valueText = "Concord", showChevron = false) {}
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Version", valueText = BuildConfig.VERSION_NAME, showChevron = false) {}
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Device", valueText = "${Build.MANUFACTURER} ${Build.MODEL}", showChevron = false) {}
                        DiscordSettingsDivider()
                        DiscordSettingsRow("Android SDK", valueText = "${Build.VERSION.SDK_INT}", showChevron = false) {}
                    }
                }
            }
        }
    }

    if (showWhatsNew) {
        AlertDialog(
            onDismissRequest = { showWhatsNew = false },
            containerColor = colors.sheetBackground,
            title = { Text("What's New in Concord", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "• Import any Discord server via invite link in the Create Server dialog.\n• Display Name Studio with 10 bundled fonts, 10 gradients, Bold/Italic/CAPS/Glow & letter spacing.\n• Redesigned Server Action Sheet, Server Settings, Voice Call UI, and full-screen Settings.",
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = { TextButton(onClick = { showWhatsNew = false }) { Text("Got it", color = colors.brand) } },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.sheetBackground,
            title = { Text("Reset Local Preferences?", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("This resets display, voice, and notification preferences to defaults without deleting your servers or messages.", color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onResetPreferences()
                    showResetConfirm = false
                }) { Text("Reset", color = colors.dnd, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } },
        )
    }
}
