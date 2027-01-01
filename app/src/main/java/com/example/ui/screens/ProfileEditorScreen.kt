package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NameStyleConfig
import com.example.data.ProfileMediaManager
import com.example.data.Server
import com.example.data.UserProfile
import com.example.ui.components.ConcordBadgeTray
import com.example.ui.components.ProfileBannerBackdrop
import com.example.ui.components.StyledDisplayName
import com.example.ui.components.ThoughtBubbleStatus
import com.example.ui.components.UnreadClosePill
import com.example.ui.components.UserAvatar
import com.example.ui.components.concordNameFonts
import com.example.ui.components.concordNamePalettes
import com.example.ui.components.concordNamePresets
import com.example.ui.components.findNameFont
import com.example.ui.components.findNamePalette
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.launch

private val bannerSwatches = listOf(
    "#6B0F1A",
    "#5865F2",
    "#23A55A",
    "#EB459E",
    "#F0B232",
    "#9B59B6",
    "#1F2937",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditorScreen(
    profile: UserProfile,
    currentStyleId: String,
    servers: List<Server>,
    friendCount: Int,
    unreadCount: Int,
    localAvatarPath: String = "",
    localBannerPath: String = "",
    onSetLocalAvatarPath: (String) -> Unit = {},
    onSetLocalBannerPath: (String) -> Unit = {},
    onMediaFeedback: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onSave: (
        displayName: String,
        handle: String,
        bio: String,
        pronouns: String,
        customStatus: String,
        customStatusEmoji: String,
        status: String,
        bannerColor: String,
        nameStyle: String,
    ) -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val colors = LocalConcordColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var displayName by remember(profile.userId) { mutableStateOf(profile.displayName) }
    var handle by remember(profile.userId) { mutableStateOf(profile.handle) }
    var pronouns by remember(profile.userId) { mutableStateOf(profile.pronouns) }
    var bio by remember(profile.userId) { mutableStateOf(profile.bio) }
    var customStatus by remember(profile.userId) { mutableStateOf(profile.customStatus) }
    var customEmoji by remember(profile.userId) { mutableStateOf(profile.customStatusEmoji) }
    var bannerHex by remember(profile.userId) { mutableStateOf(profile.bannerColor.ifBlank { "#6B0F1A" }) }
    var currentAvatarPath by remember(localAvatarPath) { mutableStateOf(localAvatarPath) }
    var currentBannerPath by remember(localBannerPath) { mutableStateOf(localBannerPath) }
    var nameStyle by remember(currentStyleId) { mutableStateOf(currentStyleId) }
    val activeConfig = remember(nameStyle) { NameStyleConfig.decode(nameStyle) }

    var showStylePicker by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showAvatarOptions by remember { mutableStateOf(false) }
    var showPreviewCard by remember { mutableStateOf(false) }
    var selectedServerId by remember(servers) { mutableStateOf(servers.firstOrNull()?.id) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                ProfileMediaManager.saveProfileImage(
                    context = context,
                    sourceUri = uri,
                    prefix = "avatar_${profile.userId.take(12)}",
                    targetWidth = 512,
                    targetHeight = 512,
                    jpegQuality = 88,
                    previousPath = currentAvatarPath,
                ).onSuccess { saved ->
                    currentAvatarPath = saved
                    onSetLocalAvatarPath(saved)
                    onMediaFeedback("Profile picture updated")
                }.onFailure { err ->
                    onMediaFeedback(err.localizedMessage ?: "Couldn't save profile picture")
                }
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                ProfileMediaManager.saveProfileImage(
                    context = context,
                    sourceUri = uri,
                    prefix = "banner_${profile.userId.take(12)}",
                    targetWidth = 1200,
                    targetHeight = 480,
                    jpegQuality = 86,
                    previousPath = currentBannerPath,
                ).onSuccess { saved ->
                    currentBannerPath = saved
                    onSetLocalBannerPath(saved)
                    onMediaFeedback("Profile banner updated")
                }.onFailure { err ->
                    onMediaFeedback(err.localizedMessage ?: "Couldn't save profile banner")
                }
            }
        }
    }

    val effectiveAvatarUrl = currentAvatarPath.ifBlank { profile.avatarUrl }
    val bannerColor = parseHexColor(bannerHex, Color(0xFF6B0F1A))
    val activeFontLabel = findNameFont(activeConfig.fontId).label
    val activePaletteLabel = findNamePalette(activeConfig.paletteId).label
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.railBackground)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar matching Screenshot 3: X + unread pill | Profile | Save
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UnreadClosePill(
                    unreadCount = unreadCount,
                    onClick = onDismiss,
                    modifier = Modifier.testTag("profile_editor_close"),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = {
                        onSave(
                            displayName.ifBlank { profile.displayName },
                            handle.ifBlank { profile.handle },
                            bio,
                            pronouns,
                            customStatus,
                            customEmoji,
                            profile.status,
                            bannerHex,
                            nameStyle,
                        )
                        onDismiss()
                    },
                    modifier = Modifier.testTag("profile_editor_save"),
                ) {
                    Text(
                        text = "Save",
                        color = colors.brand,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                }
            }

            // Two-tab bar: Main Profile | Per-server Profiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            ) {
                listOf("Main Profile", "Per-server Profiles").forEachIndexed { idx, label ->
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
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 14.5.sp,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(if (active) colors.brand else Color.Transparent),
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.divider, thickness = 0.5.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = if (imeVisible) 24.dp else 124.dp),
            ) {
                if (selectedTab == 0) {
                    // Banner Preview (tap to upload custom banner!)
                    ProfileBannerBackdrop(
                        bannerPath = currentBannerPath,
                        bannerColor = bannerColor,
                        scrimAlpha = if (currentBannerPath.isNotBlank()) 0.14f else 0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(124.dp)
                            .clickable {
                                bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                            .testTag("upload_banner_area"),
                    ) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (currentBannerPath.isNotBlank()) {
                                Surface(
                                    color = Color.Black.copy(alpha = 0.52f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            ProfileMediaManager.deleteIfOwned(context, currentBannerPath)
                                            currentBannerPath = ""
                                            onSetLocalBannerPath("")
                                            onMediaFeedback("Banner photo removed")
                                        }
                                        .testTag("remove_banner_button"),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove banner photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = Color.Black.copy(alpha = 0.52f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("upload_banner_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = if (currentBannerPath.isNotBlank()) "Change Banner" else "Upload Banner",
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        // Overlapping Avatar w/ camera upload badge + Thought Bubble Status
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = (-42).dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clickable { showAvatarOptions = true }
                                    .testTag("upload_avatar_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clip(CircleShape)
                                        .background(colors.railBackground)
                                        .padding(5.dp),
                                ) {
                                    UserAvatar(
                                        name = displayName.ifBlank { profile.displayName },
                                        avatarUrl = effectiveAvatarUrl,
                                        size = 80.dp,
                                    )
                                }
                                // Top-right camera/edit badge
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-2).dp, y = 4.dp)
                                        .minimumInteractiveComponentSize()
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(colors.railBackground)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(colors.brand)
                                        .clickable { showAvatarOptions = true },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = "Change profile picture",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            ThoughtBubbleStatus(
                                text = if (customStatus.isNotBlank()) {
                                    "$customEmoji $customStatus".trim()
                                } else "+ Add Status",
                                isPlaceholder = customStatus.isBlank(),
                                onClick = { showStatusDialog = true },
                                modifier = Modifier.padding(bottom = 18.dp),
                            )
                        }

                        // Name + @handle + Badge Tray
                        Column(modifier = Modifier.offset(y = (-30).dp)) {
                            StyledDisplayName(
                                name = displayName.ifBlank { profile.displayName },
                                styleId = nameStyle,
                                fontSize = 24.sp,
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = handle.ifBlank { profile.handle },
                                    color = colors.textSecondary,
                                    fontSize = 14.5.sp,
                                )
                                ConcordBadgeTray(serverCount = servers.size, friendCount = friendCount)
                            }

                            Spacer(Modifier.height(16.dp))

                            // Main Rounded Dark Form Card matching Screenshot 3
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, colors.divider, RoundedCornerShape(18.dp)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    // Display Name with trailing clear 'x' button
                                    LabeledEditorField(
                                        label = "Display Name",
                                        value = displayName,
                                        onValueChange = { displayName = it },
                                        placeholder = "How others see you",
                                        showClearButton = displayName.isNotEmpty(),
                                        onClear = { displayName = "" },
                                    )

                                    // Display Name Styles Card w/ gradient teaser bar
                                    Column {
                                        Text(
                                            text = "Display Name Styles",
                                            color = colors.textSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp),
                                        )
                                        Surface(
                                            color = colors.railBackground,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(0.5.dp, colors.divider, RoundedCornerShape(14.dp))
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { showStylePicker = true },
                                        ) {
                                            Column {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 18.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    StyledDisplayName(
                                                        name = displayName.ifBlank { profile.displayName },
                                                        styleId = nameStyle,
                                                        fontSize = 22.sp,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ChevronRight,
                                                        contentDescription = "Choose style",
                                                        tint = colors.textMuted,
                                                    )
                                                }
                                                // Subtle gradient teaser bar matching Screenshot 3
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(
                                                            Brush.horizontalGradient(
                                                                listOf(
                                                                    Color(0xFF3E334D),
                                                                    Color(0xFF563A59),
                                                                    Color(0xFF6B533F),
                                                                )
                                                            )
                                                        )
                                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                                ) {
                                                    Text(
                                                        text = "$activeFontLabel • $activePaletteLabel — Tap to customize fonts, colors & glow",
                                                        color = Color.White.copy(alpha = 0.90f),
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium,
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Pronouns
                                    LabeledEditorField(
                                        label = "Pronouns",
                                        value = pronouns,
                                        onValueChange = { pronouns = it },
                                        placeholder = "Add your pronouns",
                                    )

                                    // About Me / Bio
                                    LabeledEditorField(
                                        label = "About Me",
                                        value = bio,
                                        onValueChange = { bio = it },
                                        placeholder = "Tell friends a bit about yourself",
                                        singleLine = false,
                                        minHeightDp = 72,
                                    )

                                    // Banner Accent Color Swatches
                                    Column {
                                        Text(
                                            text = "Banner Color",
                                            color = colors.textSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp),
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            bannerSwatches.forEach { hex ->
                                                val selected = bannerHex.equals(hex, ignoreCase = true)
                                                Box(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(parseHexColor(hex))
                                                        .border(
                                                            width = if (selected) 2.5.dp else 1.dp,
                                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
                                                            shape = CircleShape,
                                                        )
                                                        .clickable { bannerHex = hex },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (selected) {
                                                        Icon(
                                                            Icons.Rounded.Check,
                                                            contentDescription = "Selected color",
                                                            tint = Color.White,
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
                    }
                } else {
                    // Per-server Profiles Tab
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (servers.isEmpty()) {
                            Surface(
                                color = colors.sidebarBackground,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = "No servers joined yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "You're not automatically added to any servers. Join or create one from the server rail to customize per-server profiles.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textMuted,
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Select a server to preview how you appear there.",
                                color = colors.textMuted,
                                fontSize = 13.sp,
                            )
                            servers.forEach { srv ->
                                val active = srv.id == selectedServerId
                                Surface(
                                    color = if (active) colors.elevatedSurface else colors.sidebarBackground,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (active) 1.dp else 0.5.dp,
                                            color = if (active) colors.brand else colors.divider,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable { selectedServerId = srv.id },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        UserAvatar(
                                            name = displayName.ifBlank { profile.displayName },
                                            avatarUrl = effectiveAvatarUrl,
                                            size = 40.dp,
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(srv.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                            Text("Appears as ${displayName.ifBlank { profile.displayName }}", color = colors.textMuted, fontSize = 12.sp)
                                        }
                                        if (active) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.brand)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Bottom Gradient CTA Card (hidden while typing so fields stay unobstructed)
        if (!imeVisible) {
        Surface(
            color = colors.sidebarBackground,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .border(1.dp, Color(0x66A855F7), RoundedCornerShape(24.dp)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "See how your profile card looks to your friends!",
                    color = colors.textSecondary,
                    fontSize = 12.5.sp,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .shadow(4.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF7B61FF), Color(0xFFC053C9))
                            )
                        )
                        .clickable { showPreviewCard = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Preview Profile Card",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                    }
                }
            }
        }
        }
    }

    if (showStylePicker) {
        var draft by remember(nameStyle) { mutableStateOf(NameStyleConfig.decode(nameStyle)) }
        ModalBottomSheet(
            onDismissRequest = { showStylePicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.sheetBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Display Name Studio",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )

                // Live Preview Box
                Surface(
                    color = colors.railBackground,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.divider, RoundedCornerShape(16.dp)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 22.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        StyledDisplayName(
                            name = displayName.ifBlank { profile.displayName },
                            config = draft,
                            fontSize = 28.sp,
                        )
                    }
                }

                // Quick 1-Tap Presets
                Text("Quick Presets", color = colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                ) {
                    items(concordNamePresets, key = { it.id }) { preset ->
                        Surface(
                            color = colors.cardBackground,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .border(0.5.dp, colors.divider, RoundedCornerShape(12.dp))
                                .clickable { draft = preset.config },
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                StyledDisplayName(
                                    name = preset.label,
                                    config = preset.config,
                                    fontSize = 13.5.sp,
                                )
                            }
                        }
                    }
                }

                // Font Family Selector (10 real bundled Google Fonts!)
                Text("Font Family", color = colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                ) {
                    items(concordNameFonts, key = { it.id }) { fontOpt ->
                        val selected = draft.fontId == fontOpt.id
                        Surface(
                            color = if (selected) colors.brand.copy(alpha = 0.22f) else colors.cardBackground,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .border(
                                    width = if (selected) 1.5.dp else 0.5.dp,
                                    color = if (selected) colors.brand else colors.divider,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { draft = draft.copy(fontId = fontOpt.id) },
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = fontOpt.label,
                                    fontFamily = fontOpt.fontFamily,
                                    color = if (selected) colors.textPrimary else colors.textSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (14.5f * fontOpt.scaleFactor).sp,
                                )
                            }
                        }
                    }
                }

                // Color & Gradient Palette Selector
                Text("Color & Gradient", color = colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 8.dp),
                ) {
                    items(concordNamePalettes, key = { it.id }) { pal ->
                        val selected = draft.paletteId == pal.id
                        Surface(
                            color = if (selected) colors.elevatedSurface else colors.cardBackground,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .border(
                                    width = if (selected) 1.5.dp else 0.5.dp,
                                    color = if (selected) colors.brand else colors.divider,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { draft = draft.copy(paletteId = pal.id) },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (pal.colors != null) Brush.linearGradient(pal.colors)
                                            else Brush.linearGradient(listOf(colors.textPrimary, colors.textMuted))
                                        )
                                )
                                Text(pal.label, color = colors.textPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                // Formatting & Effect Toggles
                Text("Effects", color = colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StyleToggleChip("Bold", draft.bold, Modifier.weight(1f)) {
                        draft = draft.copy(bold = !draft.bold)
                    }
                    StyleToggleChip("Italic", draft.italic, Modifier.weight(1f)) {
                        draft = draft.copy(italic = !draft.italic)
                    }
                    StyleToggleChip("CAPS", draft.uppercase, Modifier.weight(1f)) {
                        draft = draft.copy(uppercase = !draft.uppercase)
                    }
                    StyleToggleChip("Glow", draft.glow, Modifier.weight(1f)) {
                        draft = draft.copy(glow = !draft.glow)
                    }
                }

                // Letter Spacing Slider
                Column {
                    Text(
                        text = "Letter Spacing (${String.format(java.util.Locale.US, "%.1f", draft.letterSpacing)} sp)",
                        color = colors.textSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                    )
                    Slider(
                        value = draft.letterSpacing,
                        onValueChange = { draft = draft.copy(letterSpacing = it) },
                        valueRange = -0.5f..4.0f,
                    )
                }

                // Apply Button
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = { draft = NameStyleConfig() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Reset", color = colors.textSecondary)
                    }
                    Button(
                        onClick = {
                            nameStyle = draft.encode()
                            showStylePicker = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(2f).height(48.dp),
                    ) {
                        Text("Apply Style", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showStatusDialog) {
        var tempEmoji by remember { mutableStateOf(customEmoji) }
        var tempText by remember { mutableStateOf(customStatus) }
        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("Custom Status", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledEditorField(
                        label = "Emoji (optional)",
                        value = tempEmoji,
                        onValueChange = { tempEmoji = it.take(4) },
                        placeholder = "✨",
                    )
                    LabeledEditorField(
                        label = "Status Thought Bubble",
                        value = tempText,
                        onValueChange = { tempText = it.take(48) },
                        placeholder = "What's on your mind?",
                        showClearButton = tempText.isNotEmpty(),
                        onClear = { tempText = "" },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        customEmoji = tempEmoji.trim()
                        customStatus = tempText.trim()
                        showStatusDialog = false
                    }
                ) { Text("Done", color = colors.brand, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showStatusDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showAvatarOptions) {
        ModalBottomSheet(
            onDismissRequest = { showAvatarOptions = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Profile Media",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
                DiscordSettingsGroup {
                    DiscordSettingsRow(
                        title = "Upload Profile Picture",
                        icon = Icons.Rounded.PhotoCamera,
                        showChevron = false,
                        testTag = "sheet_upload_avatar",
                        onClick = {
                            showAvatarOptions = false
                            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    DiscordSettingsDivider()
                    DiscordSettingsRow(
                        title = "Upload Banner Image",
                        icon = Icons.Rounded.PhotoCamera,
                        showChevron = false,
                        testTag = "sheet_upload_banner",
                        onClick = {
                            showAvatarOptions = false
                            bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    DiscordSettingsDivider()
                    DiscordSettingsRow(
                        title = "Edit Status Thought Bubble",
                        icon = Icons.Rounded.Edit,
                        showChevron = false,
                        onClick = {
                            showAvatarOptions = false
                            showStatusDialog = true
                        },
                    )
                    if (currentAvatarPath.isNotBlank()) {
                        DiscordSettingsDivider()
                        DiscordSettingsRow(
                            title = "Remove Custom Profile Picture",
                            icon = Icons.Rounded.DeleteOutline,
                            iconTint = colors.dnd,
                            titleColor = colors.dnd,
                            showChevron = false,
                            onClick = {
                                ProfileMediaManager.deleteIfOwned(context, currentAvatarPath)
                                currentAvatarPath = ""
                                onSetLocalAvatarPath("")
                                showAvatarOptions = false
                                onMediaFeedback("Custom profile picture removed")
                            },
                        )
                    }
                    if (currentBannerPath.isNotBlank()) {
                        DiscordSettingsDivider()
                        DiscordSettingsRow(
                            title = "Remove Custom Banner",
                            icon = Icons.Rounded.DeleteOutline,
                            iconTint = colors.dnd,
                            titleColor = colors.dnd,
                            showChevron = false,
                            onClick = {
                                ProfileMediaManager.deleteIfOwned(context, currentBannerPath)
                                currentBannerPath = ""
                                onSetLocalBannerPath("")
                                showAvatarOptions = false
                                onMediaFeedback("Custom banner removed")
                            },
                        )
                    }
                }
            }
        }
    }

    if (showPreviewCard) {
        ModalBottomSheet(
            onDismissRequest = { showPreviewCard = false },
            containerColor = colors.railBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
            ) {
                Surface(
                    color = colors.sidebarBackground,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp)),
                ) {
                    Column {
                        ProfileBannerBackdrop(
                            bannerPath = currentBannerPath,
                            bannerColor = bannerColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(102.dp),
                        )
                        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                            Row(
                                modifier = Modifier.offset(y = (-36).dp),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(CircleShape)
                                        .background(colors.sidebarBackground)
                                        .padding(4.dp),
                                ) {
                                    UserAvatar(
                                        name = displayName.ifBlank { profile.displayName },
                                        avatarUrl = effectiveAvatarUrl,
                                        size = 68.dp,
                                        status = profile.status,
                                        cutoutColor = colors.sidebarBackground,
                                    )
                                }
                                if (customStatus.isNotBlank()) {
                                    Spacer(Modifier.width(10.dp))
                                    ThoughtBubbleStatus(
                                        text = "$customEmoji $customStatus".trim(),
                                        isPlaceholder = false,
                                        onClick = {},
                                        modifier = Modifier.padding(bottom = 12.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.offset(y = (-24).dp)) {
                                StyledDisplayName(
                                    name = displayName.ifBlank { profile.displayName },
                                    styleId = nameStyle,
                                    fontSize = 22.sp,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 2.dp),
                                ) {
                                    Text(
                                        text = handle.ifBlank { profile.handle } +
                                            if (pronouns.isNotBlank()) " • $pronouns" else "",
                                        color = colors.textSecondary,
                                        fontSize = 13.sp,
                                    )
                                    ConcordBadgeTray(serverCount = servers.size, friendCount = friendCount)
                                }
                                if (bio.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(bio, color = colors.textPrimary, fontSize = 13.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledEditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minHeightDp: Int = 48,
    showClearButton: Boolean = false,
    onClear: (() -> Unit)? = null,
) {
    val colors = LocalConcordColors.current
    Column {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 7.dp),
        )
        var isFocused by remember { mutableStateOf(false) }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (singleLine) 48.dp else minHeightDp.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.railBackground)
                .border(
                    width = if (isFocused) 1.dp else 0.5.dp,
                    color = if (isFocused) colors.brand.copy(alpha = 0.8f) else colors.divider,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 14.dp, vertical = if (singleLine) 0.dp else 12.dp),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                ),
                cursorBrush = SolidColor(colors.brand),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { isFocused = it.isFocused },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = colors.textMuted,
                                fontSize = 15.sp,
                                maxLines = if (singleLine) 1 else 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            if (showClearButton && onClear != null) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(colors.textMuted.copy(alpha = 0.35f))
                        .clickable(onClick = onClear),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear $label",
                        tint = colors.railBackground,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleToggleChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = LocalConcordColors.current
    Surface(
        color = if (selected) colors.brand.copy(alpha = 0.22f) else colors.cardBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .border(
                width = if (selected) 1.5.dp else 0.5.dp,
                color = if (selected) colors.brand else colors.divider,
                shape = RoundedCornerShape(12.dp),
            )
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("style_toggle_${label.lowercase()}"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (selected) colors.textPrimary else colors.textSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

