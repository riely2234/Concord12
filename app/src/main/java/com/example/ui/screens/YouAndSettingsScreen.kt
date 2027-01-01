package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppPreferences
import com.example.data.FriendRelation
import com.example.data.Server
import com.example.data.SlashCommandProcessor
import com.example.data.UserProfile
import com.example.ui.components.ConcordBadgeTray
import com.example.ui.components.PresenceBadge
import com.example.ui.components.ProfileBannerBackdrop
import com.example.ui.components.StyledDisplayName
import com.example.ui.components.ThoughtBubbleStatus
import com.example.ui.components.UnreadClosePill
import com.example.ui.components.UserAvatar
import com.example.ui.theme.ConcordThemeMode
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.parseHexColor
import com.example.ui.theme.statusColor
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouAndSettingsScreen(
    profile: UserProfile?,
    preferences: AppPreferences,
    servers: List<Server>,
    friends: List<FriendRelation>,
    unreadCount: Int,
    onUpdateProfile: (String, String, String, String, String, String, String, String) -> Unit,
    onUpdatePresence: (String, String?, String?) -> Unit,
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
    onSetTypingIndicator: (Boolean) -> Unit = {},
    onSetLocalAvatarPath: (String) -> Unit = {},
    onSetLocalBannerPath: (String) -> Unit = {},
    onMediaFeedback: (String) -> Unit = {},
    onResetPreferences: () -> Unit = {},
    onSetNameStyle: (String) -> Unit,
    onSetBoardNote: (String) -> Unit,
    onSetWishlistRaw: (String) -> Unit,
    onSetRecapSeen: (Boolean) -> Unit,
    onOpenFriends: () -> Unit,
    onOpenDiscover: () -> Unit,
    onBackHome: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = LocalConcordColors.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showEditProfile by remember { mutableStateOf(false) }
    var showStatusSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showRecapDialog by remember { mutableStateOf(false) }
    var showSlashGuide by remember { mutableStateOf(false) }

    val acceptedFriends = remember(friends) { friends.filter { it.status == "accepted" } }
    val displayName = profile?.displayName ?: "Concord User"
    val handle = profile?.handle ?: "user"
    val status = profile?.status ?: "online"
    val bannerColor = parseHexColor(profile?.bannerColor ?: "#6B0F1A", Color(0xFF6B0F1A))
    val memberSinceText = remember(profile?.createdAt) {
        val date = profile?.createdAt?.toDate()
        if (date != null) SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(date)
        else "Joined recently"
    }
    val activityPoints = remember(servers.size, acceptedFriends.size, profile?.bio) {
        100 + (servers.size * 50) + (acceptedFriends.size * 25) + if (!profile?.bio.isNullOrBlank()) 40 else 0
    }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.railBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .verticalScroll(rememberScrollState())
                .padding(bottom = if (imeVisible) 24.dp else 112.dp),
        ) {
            // Full-bleed Profile Banner w/ top-left floating X + unread pill (Screenshot 1)
            ProfileBannerBackdrop(
                bannerPath = preferences.localBannerPath,
                bannerColor = bannerColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clickable { showEditProfile = true },
            ) {
                UnreadClosePill(
                    unreadCount = unreadCount,
                    onClick = onBackHome,
                    overBanner = true,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 14.dp, top = 12.dp)
                        .testTag("profile_close_button"),
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Overlapping Avatar + Thought Bubble Custom Status (Screenshot 1)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-44).dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(colors.railBackground)
                            .padding(5.dp)
                            .clickable { showEditProfile = true },
                    ) {
                        UserAvatar(
                            name = displayName,
                            avatarUrl = preferences.localAvatarPath.ifBlank { profile?.avatarUrl.orEmpty() },
                            size = 82.dp,
                            status = status,
                            cutoutColor = colors.railBackground,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    ThoughtBubbleStatus(
                        text = if (!profile?.customStatus.isNullOrBlank()) {
                            "${profile?.customStatusEmoji.orEmpty()} ${profile?.customStatus.orEmpty()}".trim()
                        } else "+ Add Status",
                        isPlaceholder = profile?.customStatus.isNullOrBlank(),
                        onClick = { showEditProfile = true },
                        modifier = Modifier.padding(bottom = 18.dp),
                    )
                }

                Column(modifier = Modifier.offset(y = (-30).dp)) {
                    // Display Name (styled!) + Quick Status Dropdown Chevron
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showStatusSheet = true },
                    ) {
                        StyledDisplayName(
                            name = displayName,
                            styleId = preferences.nameStyle,
                            fontSize = 26.sp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change status",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    // @handle + Badge Pill Tray
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = handle + if (!profile?.pronouns.isNullOrBlank()) " • ${profile?.pronouns}" else "",
                            color = colors.textSecondary,
                            fontSize = 14.5.sp,
                        )
                        ConcordBadgeTray(serverCount = servers.size, friendCount = acceptedFriends.size)
                    }

                    Spacer(Modifier.height(16.dp))

                    // Full-width Blurple "Edit Profile" Pill Button
                    Button(
                        onClick = { showEditProfile = true },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("edit_profile_button"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Profile", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }

                    Spacer(Modifier.height(14.dp))

                    // Authentic 4-Tab Bar: Main | Board | Activity | Wishlist
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("Main", "Board", "Activity", "Wishlist").forEachIndexed { idx, label ->
                            val active = selectedTab == idx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedTab = idx },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) colors.textPrimary else colors.textMuted,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(vertical = 11.dp),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        .background(if (active) colors.brand else Color.Transparent),
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                    Spacer(Modifier.height(14.dp))

                    when (selectedTab) {
                        0 -> {
                            // Main Tab (matches Screenshot 1 card hierarchy!)
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        onSetRecapSeen(true)
                                        showRecapDialog = true
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(colors.brand, Color(0xFF8B5CF6))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Checkpoint 2027",
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.5.sp,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Discover your live stats, badges, and activity across Concord.",
                                            color = colors.textSecondary,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textMuted)
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            // Compact Points Row Card
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onSetRecapSeen(true)
                                        showRecapDialog = true
                                    },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Hexagon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(24.dp))
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.railBackground, modifier = Modifier.size(11.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "$activityPoints Points",
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textMuted)
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            // Member Since Section (Screenshot 1)
                            Text(
                                text = "Member Since",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Forum,
                                    contentDescription = null,
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = memberSinceText,
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            // Friends Card w/ Overlapping Circular Avatars (Screenshot 1)
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenFriends),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Friends",
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.5.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (acceptedFriends.isNotEmpty()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            acceptedFriends.take(5).forEachIndexed { idx, f ->
                                                Box(
                                                    modifier = Modifier
                                                        .offset(x = (idx * -8).dp)
                                                        .size(30.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.sidebarBackground)
                                                        .padding(2.dp),
                                                ) {
                                                    UserAvatar(
                                                        name = f.displayName,
                                                        avatarUrl = f.avatarUrl,
                                                        size = 26.dp,
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "Add",
                                            color = colors.textMuted,
                                            fontSize = 13.5.sp,
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textMuted)
                                }
                            }

                            if (!profile?.bio.isNullOrBlank()) {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    color = colors.sidebarBackground,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp)),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("About Me", color = colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                        Spacer(Modifier.height(6.dp))
                                        Text(profile?.bio.orEmpty(), color = colors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp)
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Board Tab: Editable personal note pinned to profile
                            var boardDraft by remember(preferences.boardNote) { mutableStateOf(preferences.boardNote) }
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp)),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Profile Board", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Pin a note, favorite quote, or what you're working on.",
                                        color = colors.textMuted,
                                        fontSize = 12.5.sp,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = boardDraft,
                                        onValueChange = { boardDraft = it.take(280) },
                                        placeholder = { Text("Write a pinned note...") },
                                        minLines = 3,
                                        maxLines = 5,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { onSetBoardNote(boardDraft.trim()) },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier.align(Alignment.End),
                                    ) {
                                        Text("Pin Note")
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Activity Tab: Live stats
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text("Recent Activity", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                    ActivityStatRow("Joined Servers", "${servers.size}")
                                    HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                                    ActivityStatRow("Connected Friends", "${acceptedFriends.size}")
                                    HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                                    ActivityStatRow("Unread Alerts", "$unreadCount")
                                    HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                                    ActivityStatRow("Current Status", status.replaceFirstChar { it.uppercase() })
                                }
                            }
                        }

                        3 -> {
                            // Wishlist Tab: Personal saved items/goals
                            val items = remember(preferences.wishlistRaw) {
                                preferences.wishlistRaw.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                            }
                            var newItem by remember { mutableStateOf("") }
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp)),
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Wishlist", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = newItem,
                                            onValueChange = { newItem = it },
                                            placeholder = { Text("Add a game, server, or goal") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(
                                            onClick = {
                                                if (newItem.isNotBlank()) {
                                                    val updated = (items + newItem.trim()).distinct()
                                                    onSetWishlistRaw(updated.joinToString("\n"))
                                                    newItem = ""
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Add wishlist item", tint = colors.brand)
                                        }
                                    }
                                    if (items.isEmpty()) {
                                        Text("Your wishlist is empty.", color = colors.textMuted, fontSize = 13.sp)
                                    } else {
                                        items.forEachIndexed { idx, entry ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text("• $entry", color = colors.textPrimary, modifier = Modifier.weight(1f))
                                                IconButton(
                                                    onClick = {
                                                        val updated = items.filterIndexed { i, _ -> i != idx }
                                                        onSetWishlistRaw(updated.joinToString("\n"))
                                                    }
                                                ) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove item", tint = colors.textMuted, modifier = Modifier.size(18.dp))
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

        // Floating Rounded Bottom Dock (hidden while typing so Board/Wishlist fields stay visible)
        if (!imeVisible) {
        val dockBg = if (colors.isDark) Color(0xF5232428) else Color(0xFAFFFFFF)
        val dockBorder = if (colors.isDark) Color.White.copy(alpha = 0.08f) else colors.divider
        Surface(
            color = dockBg,
            shape = RoundedCornerShape(30.dp),
            shadowElevation = if (colors.isDark) 14.dp else 10.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .navigationBarsPadding()
                .border(0.8.dp, dockBorder, RoundedCornerShape(30.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProfileDockItem(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Recap",
                    showDot = !preferences.recapSeen,
                    onClick = {
                        onSetRecapSeen(true)
                        showRecapDialog = true
                    },
                )
                ProfileDockItem(
                    icon = Icons.Rounded.Explore,
                    label = "Discover",
                    onClick = onOpenDiscover,
                )
                ProfileDockItem(
                    icon = Icons.Rounded.Palette,
                    label = "Theme",
                    onClick = { showThemeSheet = true },
                )
                ProfileDockItem(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier.testTag("profile_settings_dock"),
                )
            }
        }
        }
    }

    // Full-screen Profile Editor (Screenshot 3!)
    if (showEditProfile && profile != null) {
        ProfileEditorScreen(
            profile = profile,
            currentStyleId = preferences.nameStyle,
            servers = servers,
            friendCount = acceptedFriends.size,
            unreadCount = unreadCount,
            localAvatarPath = preferences.localAvatarPath,
            localBannerPath = preferences.localBannerPath,
            onSetLocalAvatarPath = onSetLocalAvatarPath,
            onSetLocalBannerPath = onSetLocalBannerPath,
            onMediaFeedback = onMediaFeedback,
            onDismiss = { showEditProfile = false },
            onSave = { dn, h, b, p, cs, ce, st, bc, ns ->
                onUpdateProfile(dn, h, b, p, cs, ce, st, bc)
                onSetNameStyle(ns)
            },
        )
    }

    // Quick Presence Status Switcher Sheet
    if (showStatusSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStatusSheet = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Set Status", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                listOf(
                    "online" to "Online",
                    "idle" to "Idle",
                    "dnd" to "Do Not Disturb",
                    "invisible" to "Invisible",
                ).forEach { (key, label) ->
                    val selected = status == key
                    Surface(
                        color = if (selected) statusColor(key).copy(alpha = 0.16f) else colors.cardBackground,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdatePresence(key, null, null)
                                showStatusSheet = false
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PresenceBadge(
                                status = key,
                                cutoutColor = if (selected) colors.sheetBackground else colors.cardBackground,
                                size = 16.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(label, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }

    // Quick Theme Picker Sheet
    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ConcordThemeMode.entries.forEach { mode ->
                        val selected = preferences.themeMode == mode
                        Surface(
                            color = if (selected) colors.brand else colors.cardBackground,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onSetThemeMode(mode)
                                    showThemeSheet = false
                                },
                        ) {
                            Box(modifier = Modifier.padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = when (mode) {
                                        ConcordThemeMode.DARK -> "Ash"
                                        ConcordThemeMode.MIDNIGHT -> "Midnight"
                                        ConcordThemeMode.LIGHT -> "Light"
                                    },
                                    color = if (selected) Color.White else colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-screen Discord Mobile Settings Screen
    if (showSettingsSheet) {
        AppSettingsScreen(
            profile = profile,
            preferences = preferences,
            unreadCount = unreadCount,
            onDismiss = { showSettingsSheet = false },
            onOpenEditProfile = {
                showSettingsSheet = false
                showEditProfile = true
            },
            onOpenDiscover = {
                showSettingsSheet = false
                onOpenDiscover()
            },
            onOpenRecap = {
                showSettingsSheet = false
                onSetRecapSeen(true)
                showRecapDialog = true
            },
            onOpenSlashGuide = {
                showSlashGuide = true
            },
            onSetThemeMode = onSetThemeMode,
            onSetCompactMode = onSetCompactMode,
            onSetFontScale = onSetFontScale,
            onSetNoiseSuppression = onSetNoiseSuppression,
            onSetPushToTalk = onSetPushToTalk,
            onSetInputSensitivity = onSetInputSensitivity,
            onSetMentionAlerts = onSetMentionAlerts,
            onSetDmAlerts = onSetDmAlerts,
            onSetAllowServerDms = onSetAllowServerDms,
            onSetReadReceipts = onSetReadReceipts,
            onSetExplicitFilter = onSetExplicitFilter,
            onSetTypingIndicator = onSetTypingIndicator,
            onResetPreferences = onResetPreferences,
            onSignOut = onSignOut,
        )
    }

    if (showRecapDialog) {
        AlertDialog(
            onDismissRequest = { showRecapDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("Checkpoint 2027", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your live Concord highlights:", color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    ActivityStatRow("Activity Points", "$activityPoints")
                    ActivityStatRow("Servers Joined", "${servers.size}")
                    ActivityStatRow("Friends Connected", "${acceptedFriends.size}")
                    ActivityStatRow("Member Since", memberSinceText)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showRecapDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                ) { Text("Nice!") }
            },
        )
    }

    if (showSlashGuide) {
        AlertDialog(
            onDismissRequest = { showSlashGuide = false },
            containerColor = colors.sheetBackground,
            title = { Text("Slash Commands", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SlashCommandProcessor.commands.forEach { cmd ->
                        Text(cmd.usage, color = colors.mentionChipText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                        Text(cmd.description, color = colors.textSecondary, style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showSlashGuide = false }) { Text("Close") } },
        )
    }
}

@Composable
private fun ProfileDockItem(
    icon: ImageVector,
    label: String,
    showDot: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalConcordColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.textPrimary,
                modifier = Modifier.size(23.dp),
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(colors.dnd)
                        .border(1.5.dp, if (colors.isDark) Color(0xFF232428) else Color.White, CircleShape),
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ActivityStatRow(label: String, value: String) {
    val colors = LocalConcordColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = colors.textSecondary, fontSize = 14.sp)
        Text(value, color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit,
) {
    val colors = LocalConcordColors.current
    Surface(
        color = colors.sidebarBackground,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp, color = colors.textMuted)
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = LocalConcordColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
