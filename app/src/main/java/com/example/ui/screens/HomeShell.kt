package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Channel
import com.example.data.DirectoryEntry
import com.example.data.Server
import com.example.data.ServerMember
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VoiceState
import com.example.ui.ConcordViewModel
import com.example.ui.RootTab
import com.example.ui.components.OwnerCrownIcon
import com.example.ui.components.PresenceBadge
import com.example.ui.components.ServerIcon
import com.example.ui.components.UserAvatar
import com.example.ui.components.UserProfileSheet
import com.example.ui.components.VoiceMiniBar
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.parseHexColor
import com.example.ui.theme.statusColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeShell(
    viewModel: ConcordViewModel,
    onSignOut: () -> Unit,
) {
    val colors = LocalConcordColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val isBootstrapping by viewModel.isBootstrapping.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val serversState by viewModel.myServers.collectAsStateWithLifecycle()
    val discoverState by viewModel.discoverServers.collectAsStateWithLifecycle()
    val channelsState by viewModel.channels.collectAsStateWithLifecycle()
    val messagesState by viewModel.messages.collectAsStateWithLifecycle()
    val membersState by viewModel.members.collectAsStateWithLifecycle()
    val rolesState by viewModel.roles.collectAsStateWithLifecycle()
    val voiceStatesUi by viewModel.voiceStates.collectAsStateWithLifecycle()
    val activeVoiceStatesUi by viewModel.activeVoiceStates.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogs.collectAsStateWithLifecycle()
    val dmsState by viewModel.directMessages.collectAsStateWithLifecycle()
    val dmMessagesState by viewModel.dmMessages.collectAsStateWithLifecycle()
    val friendsState by viewModel.friends.collectAsStateWithLifecycle()
    val directoryState by viewModel.directory.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notifications.collectAsStateWithLifecycle()

    val selectedServerId by viewModel.selectedServerId.collectAsStateWithLifecycle()
    val selectedChannelId by viewModel.selectedChannelId.collectAsStateWithLifecycle()
    val selectedDmId by viewModel.selectedDmId.collectAsStateWithLifecycle()
    val activeThreadParentId by viewModel.activeThreadParentId.collectAsStateWithLifecycle()
    val activeVoiceServerId by viewModel.activeVoiceServerId.collectAsStateWithLifecycle()
    val activeVoiceChannelId by viewModel.activeVoiceChannelId.collectAsStateWithLifecycle()
    val showVoiceFullScreen by viewModel.showVoiceFullScreen.collectAsStateWithLifecycle()
    val localMuted by viewModel.localMuted.collectAsStateWithLifecycle()
    val localDeafened by viewModel.localDeafened.collectAsStateWithLifecycle()
    val localVideoOn by viewModel.localVideoOn.collectAsStateWithLifecycle()
    val localScreenSharing by viewModel.localScreenSharing.collectAsStateWithLifecycle()
    val mobileShowingChat by viewModel.mobileShowingChat.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val servers = (serversState as? UiState.Success)?.data.orEmpty()
    val discoverServers = (discoverState as? UiState.Success)?.data.orEmpty()
    val channels = (channelsState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val members = (membersState as? UiState.Success)?.data.orEmpty()
    val roles = (rolesState as? UiState.Success)?.data.orEmpty()
    val voiceStates = (voiceStatesUi as? UiState.Success)?.data.orEmpty()
    val activeVoiceParticipants = (activeVoiceStatesUi as? UiState.Success)?.data
        ?.filter { it.channelId == activeVoiceChannelId }.orEmpty()
    val auditLogs = (auditLogsState as? UiState.Success)?.data.orEmpty()
    val dms = (dmsState as? UiState.Success)?.data.orEmpty()
    val dmMessages = (dmMessagesState as? UiState.Success)?.data.orEmpty()
    val friends = (friendsState as? UiState.Success)?.data.orEmpty()
    val directory = (directoryState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadNotifCount = notifications.count { !it.read }

    val selectedServer = servers.firstOrNull { it.id == selectedServerId }
    val selectedChannel = channels.firstOrNull { it.id == selectedChannelId }
    val selectedDm = dms.firstOrNull { it.id == selectedDmId }
    val threadParent = messages.firstOrNull { it.id == activeThreadParentId }
    val activeVoiceServer = servers.firstOrNull { it.id == activeVoiceServerId }
    val activeVoiceChannel = channels.firstOrNull { it.id == activeVoiceChannelId }

    // Land directly on Messages (DMs) unless user explicitly picks a server.
    LaunchedEffect(channels.size, selectedServerId, selectedChannelId) {
        if (selectedServerId != null && selectedChannelId == null && channels.isNotEmpty()) {
            val firstText = channels.firstOrNull { it.type != "voice" } ?: channels.first()
            if (firstText.type != "voice") {
                viewModel.selectChannel(firstText.id)
                viewModel.setMobileShowingChat(false)
            }
        }
    }

    var showCreateServerDialog by remember { mutableStateOf(false) }
    var showDiscoverSheet by remember { mutableStateOf(false) }
    var showCreateChannelDialog by remember { mutableStateOf(false) }
    var showInviteSheet by remember { mutableStateOf(false) }
    var showServerActionSheet by remember { mutableStateOf(false) }
    var showServerSettingsScreen by remember { mutableStateOf(false) }
    var showMembersDrawer by remember { mutableStateOf(false) }
    var showQuickStatusSheet by remember { mutableStateOf(false) }
    var openFriendsInDms by remember { mutableStateOf(false) }
    var profileSheetEntry by remember { mutableStateOf<Pair<DirectoryEntry, ServerMember?>?>(null) }

    if (showServerSettingsScreen && selectedServer != null) {
        ServerSettingsScreen(
            server = selectedServer,
            channels = channels,
            members = members,
            roles = roles,
            auditLogs = auditLogs,
            isOwner = selectedServer.ownerId == viewModel.currentUserId,
            onDismiss = { showServerSettingsScreen = false },
            onSaveOverview = { n, d, p, c, disc, reg, ver ->
                viewModel.updateServerSettings(n, d, p, c, disc, reg, ver)
            },
            onCreateChannel = { showCreateChannelDialog = true },
            onDeleteChannel = { viewModel.deleteChannel(it) },
            onCreateRole = { n, c, l, mc, mm, k, m -> viewModel.createRole(n, c, l, mc, mm, k, m) },
            onDeleteRole = { viewModel.deleteRole(it) },
            onLeaveServer = { viewModel.leaveCurrentServer() },
            onDeleteServer = { viewModel.deleteCurrentServer() },
            onCopied = { viewModel.emitToast(it) },
        )
        if (showCreateChannelDialog) {
            CreateChannelDialog(
                onDismiss = { showCreateChannelDialog = false },
                onCreate = { name, topic, category, type, slow, nsfw ->
                    viewModel.createChannel(name, topic, category, type, slow, nsfw)
                },
            )
        }
        return
    }

    if (showVoiceFullScreen && activeVoiceServer != null && activeVoiceChannel != null) {
        VoiceChannelScreen(
            serverName = activeVoiceServer.name,
            channelName = activeVoiceChannel.name,
            participants = activeVoiceParticipants,
            currentUserId = viewModel.currentUserId,
            userBannerColor = profile?.bannerColor ?: "#6B0F1A",
            userBannerPath = preferences.localBannerPath,
            localAvatarPath = preferences.localAvatarPath,
            muted = localMuted,
            deafened = localDeafened,
            videoOn = localVideoOn,
            screenSharing = localScreenSharing,
            inputSensitivity = preferences.inputSensitivity,
            onMinimize = { viewModel.setShowVoiceFullScreen(false) },
            onInvitePeople = {
                viewModel.setShowVoiceFullScreen(false)
                showInviteSheet = true
            },
            onToggleMute = { viewModel.toggleMute() },
            onToggleDeafen = { viewModel.toggleDeafen() },
            onToggleVideo = { viewModel.toggleVideo() },
            onToggleScreenShare = { viewModel.toggleScreenShare() },
            onSpeakingChange = { viewModel.setSpeaking(it) },
            onSoundboard = { viewModel.triggerSoundboard(it) },
            onLeave = { viewModel.leaveVoiceChannel() },
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.railBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        val isWide = maxWidth >= 720.dp
        val density = LocalDensity.current
        val imeVisible = WindowInsets.ime.getBottom(density) > 0
        val showFloatingDock = activeTab == RootTab.HOME && !imeVisible && !(mobileShowingChat && !isWide)
        val showVoiceOverlay = activeVoiceServerId != null && activeVoiceChannelId != null && !imeVisible

        Scaffold(
            containerColor = colors.railBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (activeTab) {
                    RootTab.NOTIFICATIONS -> {
                        BackHandler { viewModel.setTab(RootTab.HOME) }
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkRead = { viewModel.markNotificationRead(it) },
                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                            onOpenNotification = { n ->
                                if (n.serverId.isNotBlank()) {
                                    viewModel.selectServer(n.serverId)
                                    if (n.channelId.isNotBlank()) viewModel.selectChannel(n.channelId)
                                    viewModel.setTab(RootTab.HOME)
                                }
                            },
                            onBackClick = { viewModel.setTab(RootTab.HOME) },
                        )
                    }
                    RootTab.YOU -> {
                        BackHandler { viewModel.setTab(RootTab.HOME) }
                        YouAndSettingsScreen(
                            profile = profile,
                            preferences = preferences,
                            servers = servers,
                            friends = friends,
                            unreadCount = unreadNotifCount,
                            onUpdateProfile = { dn, h, b, p, cs, ce, st, bc ->
                                viewModel.updateProfile(dn, h, b, p, cs, ce, st, bc)
                            },
                            onUpdatePresence = { st, cs, ce -> viewModel.updatePresence(st, cs, ce) },
                            onSetThemeMode = { viewModel.setThemeMode(it) },
                            onSetCompactMode = { viewModel.setCompactMode(it) },
                            onSetFontScale = { viewModel.setFontScale(it) },
                            onSetNoiseSuppression = { viewModel.setNoiseSuppression(it) },
                            onSetPushToTalk = { viewModel.setPushToTalk(it) },
                            onSetInputSensitivity = { viewModel.setInputSensitivity(it) },
                            onSetMentionAlerts = { viewModel.setMentionAlerts(it) },
                            onSetDmAlerts = { viewModel.setDmAlerts(it) },
                            onSetAllowServerDms = { viewModel.setAllowServerDms(it) },
                            onSetReadReceipts = { viewModel.setReadReceipts(it) },
                            onSetExplicitFilter = { viewModel.setExplicitFilter(it) },
                            onSetTypingIndicator = { viewModel.setTypingIndicator(it) },
                            onResetPreferences = { viewModel.resetPreferences() },
                            onSetNameStyle = { viewModel.setNameStyle(it) },
                            onSetBoardNote = { viewModel.setBoardNote(it) },
                            onSetWishlistRaw = { viewModel.setWishlistRaw(it) },
                            onSetRecapSeen = { viewModel.setRecapSeen(it) },
                            onSetLocalAvatarPath = { viewModel.setLocalAvatarPath(it) },
                            onSetLocalBannerPath = { viewModel.setLocalBannerPath(it) },
                            onMediaFeedback = { viewModel.emitToast(it) },
                            onOpenFriends = {
                                openFriendsInDms = true
                                viewModel.selectHomeDms()
                                viewModel.setTab(RootTab.HOME)
                            },
                            onOpenDiscover = {
                                viewModel.setTab(RootTab.HOME)
                                showDiscoverSheet = true
                            },
                            onBackHome = { viewModel.setTab(RootTab.HOME) },
                            onSignOut = onSignOut,
                        )
                    }
                    RootTab.HOME -> {
                        if (isBootstrapping && profile == null) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = colors.brand)
                                    Spacer(Modifier.height(12.dp))
                                    Text("Loading Concord...", color = colors.textSecondary)
                                }
                            }
                        } else if (isWide) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                ServerRail(
                                    servers = servers,
                                    selectedServerId = selectedServerId,
                                    activeVoiceServerId = activeVoiceServerId,
                                    dmsSelected = selectedServerId == null && !openFriendsInDms,
                                    favoritesSelected = selectedServerId == null && openFriendsInDms,
                                    onSelectDms = {
                                        openFriendsInDms = false
                                        viewModel.selectHomeDms()
                                    },
                                    onSelectFavorites = {
                                        openFriendsInDms = true
                                        viewModel.selectHomeDms()
                                    },
                                    onSelectServer = {
                                        openFriendsInDms = false
                                        viewModel.selectServer(it)
                                    },
                                    onAddServer = { showCreateServerDialog = true },
                                    onDiscover = { showDiscoverSheet = true },
                                )
                                Box(
                                    modifier = Modifier
                                        .width(284.dp)
                                        .fillMaxHeight()
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(topStart = 22.dp))
                                        .background(colors.sidebarBackground),
                                ) {
                                    if (selectedServer != null) {
                                        ChannelSidebar(
                                            server = selectedServer,
                                            channels = channels,
                                            voiceStates = voiceStates,
                                            selectedChannelId = selectedChannelId,
                                            onSelectChannel = { ch ->
                                                if (ch.type == "voice") viewModel.joinVoiceChannel(selectedServer, ch)
                                                else viewModel.selectChannel(ch.id)
                                            },
                                            onCreateChannel = { showCreateChannelDialog = true },
                                            onInvite = { showInviteSheet = true },
                                            onOpenSettings = { showServerActionSheet = true },
                                        )
                                    } else {
                                        DmAndFriendsSidebar(
                                            currentUserId = viewModel.currentUserId,
                                            dms = dms,
                                            friends = friends,
                                            directory = directory,
                                            selectedDmId = selectedDmId,
                                            initialShowFriends = openFriendsInDms,
                                            onSelectDm = { viewModel.selectDm(it.id) },
                                            onOpenDmWith = { viewModel.openDmWith(it) },
                                            onCreateGroupDm = { list, name -> viewModel.createGroupDm(list, name) },
                                            onSendFriendRequest = { viewModel.sendFriendRequest(it) },
                                            onAcceptFriend = { viewModel.acceptFriend(it) },
                                            onRemoveFriend = { viewModel.removeFriend(it) },
                                            onOpenDiscover = { showDiscoverSheet = true },
                                        )
                                    }
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                    ActiveConversationContent(
                                        selectedServer = selectedServer,
                                        selectedChannel = selectedChannel,
                                        selectedDm = selectedDm,
                                        messages = messages,
                                        dmMessages = dmMessages,
                                        threadParent = threadParent,
                                        directory = directory,
                                        members = members,
                                        currentUserId = viewModel.currentUserId,
                                        compactMode = preferences.compactMode,
                                        fontScale = preferences.messageFontScale,
                                        showBackButton = false,
                                        onBackClick = { },
                                        onOpenMembers = { showMembersDrawer = !showMembersDrawer },
                                        onOpenInvite = { showInviteSheet = true },
                                        onAuthorClick = { entry, member -> profileSheetEntry = entry to member },
                                        viewModel = viewModel,
                                    )
                                }
                                if (showMembersDrawer && selectedServer != null) {
                                    Box(modifier = Modifier.width(236.dp).fillMaxHeight()) {
                                        MembersListPane(
                                            members = members,
                                            onMemberClick = { m ->
                                                val entry = directory.firstOrNull { it.userId == m.userId }
                                                    ?: DirectoryEntry(
                                                        id = m.userId,
                                                        userId = m.userId,
                                                        displayName = m.displayName,
                                                        handle = m.handle,
                                                        avatarUrl = m.avatarUrl,
                                                        status = m.status,
                                                        customStatus = m.customStatus,
                                                    )
                                                profileSheetEntry = entry to m
                                            },
                                        )
                                    }
                                }
                            }
                        } else {
                            if (mobileShowingChat && (selectedChannel != null || selectedDm != null)) {
                                BackHandler { viewModel.setMobileShowingChat(false) }
                                ActiveConversationContent(
                                    selectedServer = selectedServer,
                                    selectedChannel = selectedChannel,
                                    selectedDm = selectedDm,
                                    messages = messages,
                                    dmMessages = dmMessages,
                                    threadParent = threadParent,
                                    directory = directory,
                                    members = members,
                                    currentUserId = viewModel.currentUserId,
                                    compactMode = preferences.compactMode,
                                    fontScale = preferences.messageFontScale,
                                    showBackButton = true,
                                    onBackClick = { viewModel.setMobileShowingChat(false) },
                                    onOpenMembers = { showMembersDrawer = true },
                                    onOpenInvite = { showInviteSheet = true },
                                    onAuthorClick = { entry, member -> profileSheetEntry = entry to member },
                                    viewModel = viewModel,
                                )
                            } else {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    ServerRail(
                                        servers = servers,
                                        selectedServerId = selectedServerId,
                                        activeVoiceServerId = activeVoiceServerId,
                                        dmsSelected = selectedServerId == null && !openFriendsInDms,
                                        favoritesSelected = selectedServerId == null && openFriendsInDms,
                                        onSelectDms = {
                                            openFriendsInDms = false
                                            viewModel.selectHomeDms()
                                        },
                                        onSelectFavorites = {
                                            openFriendsInDms = true
                                            viewModel.selectHomeDms()
                                        },
                                        onSelectServer = {
                                            openFriendsInDms = false
                                            viewModel.selectServer(it)
                                        },
                                        onAddServer = { showCreateServerDialog = true },
                                        onDiscover = { showDiscoverSheet = true },
                                    )
                                    // Authentic Discord Mobile rounded top-left channel/DM sheet
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .padding(top = 6.dp)
                                            .clip(RoundedCornerShape(topStart = 22.dp))
                                            .background(colors.sidebarBackground),
                                    ) {
                                        if (selectedServer != null) {
                                            ChannelSidebar(
                                                server = selectedServer,
                                                channels = channels,
                                                voiceStates = voiceStates,
                                                selectedChannelId = selectedChannelId,
                                                onSelectChannel = { ch ->
                                                    if (ch.type == "voice") viewModel.joinVoiceChannel(selectedServer, ch)
                                                    else viewModel.selectChannel(ch.id)
                                                },
                                                onCreateChannel = { showCreateChannelDialog = true },
                                                onInvite = { showInviteSheet = true },
                                                onOpenSettings = { showServerActionSheet = true },
                                            )
                                        } else {
                                            DmAndFriendsSidebar(
                                                currentUserId = viewModel.currentUserId,
                                                dms = dms,
                                                friends = friends,
                                                directory = directory,
                                                selectedDmId = selectedDmId,
                                                initialShowFriends = openFriendsInDms,
                                                onSelectDm = { viewModel.selectDm(it.id) },
                                                onOpenDmWith = { viewModel.openDmWith(it) },
                                                onCreateGroupDm = { list, name -> viewModel.createGroupDm(list, name) },
                                                onSendFriendRequest = { viewModel.sendFriendRequest(it) },
                                                onAcceptFriend = { viewModel.acceptFriend(it) },
                                                onRemoveFriend = { viewModel.removeFriend(it) },
                                                onOpenDiscover = { showDiscoverSheet = true },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Overlay: Voice Mini Bar + Screenshot 2's Floating User Pill Dock
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
                ) {
                    if (showVoiceOverlay) {
                        VoiceMiniBar(
                            channelName = activeVoiceChannel?.name ?: "Voice Channel",
                            serverName = activeVoiceServer?.name ?: "Server",
                            muted = localMuted,
                            deafened = localDeafened,
                            participantCount = activeVoiceParticipants.size,
                            onOpenFullScreen = { viewModel.setShowVoiceFullScreen(true) },
                            onToggleMute = { viewModel.toggleMute() },
                            onToggleDeafen = { viewModel.toggleDeafen() },
                            onDisconnect = { viewModel.leaveVoiceChannel() },
                        )
                    }
                    if (showFloatingDock) {
                        FloatingUserDock(
                            profile = profile,
                            localAvatarPath = preferences.localAvatarPath,
                            unreadCount = unreadNotifCount,
                            onOpenProfile = { viewModel.setTab(RootTab.YOU) },
                            onOpenQuickStatus = { showQuickStatusSheet = true },
                            onOpenNotifications = { viewModel.setTab(RootTab.NOTIFICATIONS) },
                        )
                    }
                }
            }
        }
    }

    if (showCreateServerDialog) {
        CreateOrJoinServerDialog(
            onDismiss = { showCreateServerDialog = false },
            onCreateServer = { name, desc, preset, color, template, discoverable ->
                viewModel.createServer(name, desc, preset, color, template, discoverable)
            },
            onImportDiscord = { preview, template, discoverable ->
                viewModel.importDiscordServer(preview, template, discoverable)
            },
            onJoinByInvite = { viewModel.joinByInvite(it) },
        )
    }
    if (showDiscoverSheet) {
        DiscoverServersSheet(
            servers = discoverServers,
            currentUserId = viewModel.currentUserId,
            onDismiss = { showDiscoverSheet = false },
            onJoinOrOpen = { srv ->
                if (viewModel.currentUserId in srv.memberUids) viewModel.selectServer(srv.id)
                else viewModel.joinServer(srv.id)
            },
        )
    }
    if (showCreateChannelDialog && selectedServer != null) {
        CreateChannelDialog(
            onDismiss = { showCreateChannelDialog = false },
            onCreate = { name, topic, category, type, slow, nsfw ->
                viewModel.createChannel(name, topic, category, type, slow, nsfw)
            },
        )
    }
    if (showInviteSheet && selectedServer != null) {
        InviteSheet(
            server = selectedServer,
            onDismiss = { showInviteSheet = false },
            onCopied = { viewModel.emitToast(it) },
        )
    }
    if (showServerActionSheet && selectedServer != null) {
        val onlineCount = members.count { it.status == "online" || it.status == "idle" || it.status == "dnd" }.coerceAtLeast(1)
        ServerActionSheet(
            server = selectedServer,
            onlineCount = onlineCount,
            hideMutedChannels = preferences.hideMutedChannels,
            allowServerDms = preferences.allowServerDms,
            notificationsMuted = !preferences.mentionAlerts,
            onDismiss = { showServerActionSheet = false },
            onBoost = { viewModel.emitToast("Server Boosts coming soon for ${selectedServer.name}") },
            onInvite = { showInviteSheet = true },
            onToggleNotifications = {
                val next = !preferences.mentionAlerts
                viewModel.setMentionAlerts(next)
                viewModel.emitToast(if (next) "Server notifications enabled" else "Server notifications muted")
            },
            onOpenSettings = { showServerSettingsScreen = true },
            onMarkAsRead = { viewModel.emitToast("Marked ${selectedServer.name} as read") },
            onCreateChannel = { showCreateChannelDialog = true },
            onCreateCategory = { cat ->
                viewModel.createChannel(name = "general", topic = "", category = cat, type = "text")
            },
            onCreateEvent = { title, details ->
                val text = if (details.isNotBlank()) "📅 **Event: $title** — $details" else "📅 **Event: $title**"
                if (selectedChannel != null) {
                    viewModel.sendChannelMessage(rawText = text)
                    viewModel.emitToast("Posted event to #${selectedChannel.name}")
                } else {
                    viewModel.emitToast("Created event: $title")
                }
            },
            onEditPerServerProfile = { viewModel.setTab(RootTab.YOU) },
            onToggleHideMuted = { viewModel.setHideMutedChannels(it) },
            onToggleAllowDms = { viewModel.setAllowServerDms(it) },
        )
    }
    if (showMembersDrawer && selectedServer != null) {
        ModalBottomSheet(
            onDismissRequest = { showMembersDrawer = false },
            containerColor = colors.sheetBackground,
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                MembersListPane(
                    members = members,
                    onMemberClick = { m ->
                        showMembersDrawer = false
                        val entry = directory.firstOrNull { it.userId == m.userId }
                            ?: DirectoryEntry(
                                id = m.userId,
                                userId = m.userId,
                                displayName = m.displayName,
                                handle = m.handle,
                                avatarUrl = m.avatarUrl,
                                status = m.status,
                                customStatus = m.customStatus,
                            )
                        profileSheetEntry = entry to m
                    },
                )
            }
        }
    }
    val sheetPair = profileSheetEntry
    if (sheetPair != null) {
        UserProfileSheet(
            user = sheetPair.first,
            member = sheetPair.second,
            roles = roles,
            isSelf = sheetPair.first.userId == viewModel.currentUserId,
            isServerOwner = selectedServer?.ownerId == viewModel.currentUserId,
            onDismiss = { profileSheetEntry = null },
            onMessage = { viewModel.openDmWith(sheetPair.first) },
            onAddFriend = { viewModel.sendFriendRequest(sheetPair.first) },
            onAssignRole = { role -> viewModel.assignRole(sheetPair.first.userId, role) },
        )
    }
    if (showQuickStatusSheet) {
        val currentStatus = profile?.status ?: "online"
        ModalBottomSheet(
            onDismissRequest = { showQuickStatusSheet = false },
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
                    val selected = currentStatus == key
                    Surface(
                        color = if (selected) statusColor(key).copy(alpha = 0.16f) else colors.cardBackground,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.updatePresence(key, null, null)
                                showQuickStatusSheet = false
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
}

/**
 * Screenshot 2's iconic Discord Mobile floating bottom user bar:
 * Big overlapping avatar + presence badge | Display name + chevron + custom status | Bell button + unread badge.
 */
@Composable
private fun FloatingUserDock(
    profile: UserProfile?,
    localAvatarPath: String = "",
    unreadCount: Int,
    onOpenProfile: () -> Unit,
    onOpenQuickStatus: () -> Unit,
    onOpenNotifications: () -> Unit,
) {
    val colors = LocalConcordColors.current
    val displayName = profile?.displayName?.ifBlank { "Concord" } ?: "Concord"
    val statusText = when {
        !profile?.customStatus.isNullOrBlank() -> "${profile?.customStatusEmoji.orEmpty()} ${profile?.customStatus.orEmpty()}".trim()
        profile?.status == "dnd" -> "Do Not Disturb"
        profile?.status == "idle" -> "Idle"
        profile?.status == "invisible" -> "Invisible"
        else -> "Online"
    }

    val dockBg = if (colors.isDark) Color(0xF524252A) else Color(0xFAFFFFFF)
    val dockBorder = if (colors.isDark) Color.White.copy(alpha = 0.08f) else colors.divider
    val dockTitle = if (colors.isDark) Color.White else colors.textPrimary
    val dockSub = if (colors.isDark) Color(0xFFB5BAC1) else colors.textSecondary
    val dockIcon = if (colors.isDark) Color(0xFFDBDEE1) else colors.textPrimary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Floating pill background bar
        Surface(
            color = dockBg,
            shape = RoundedCornerShape(32.dp),
            shadowElevation = if (colors.isDark) 14.dp else 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp)
                .height(62.dp)
                .border(0.8.dp, dockBorder, RoundedCornerShape(32.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 58.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenQuickStatus)
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayName,
                            color = dockTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change status",
                            tint = dockSub,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = statusText,
                        color = dockSub,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("nav_notifications"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = dockIcon,
                            modifier = Modifier.size(25.dp),
                        )
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-6).dp, y = 7.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.dnd)
                                .border(1.5.dp, dockBg, RoundedCornerShape(8.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = unreadCount.coerceAtMost(99).toString(),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 10.sp,
                            )
                        }
                    }
                }
            }
        }

        // Large overlapping circular avatar breaking above left side of dock
        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(colors.railBackground)
                .padding(3.dp)
                .clickable(onClick = onOpenProfile)
                .testTag("nav_you"),
            contentAlignment = Alignment.Center,
        ) {
            UserAvatar(
                name = displayName,
                avatarUrl = localAvatarPath.ifBlank { profile?.avatarUrl.orEmpty() },
                size = 56.dp,
                status = profile?.status ?: "online",
                cutoutColor = colors.railBackground,
            )
        }
    }
}

@Composable
private fun ActiveConversationContent(
    selectedServer: Server?,
    selectedChannel: Channel?,
    selectedDm: com.example.data.DirectMessage?,
    messages: List<com.example.data.ChatMessage>,
    dmMessages: List<com.example.data.DmMessage>,
    threadParent: com.example.data.ChatMessage?,
    directory: List<DirectoryEntry>,
    members: List<ServerMember>,
    currentUserId: String,
    compactMode: Boolean,
    fontScale: Float,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onOpenMembers: () -> Unit,
    onOpenInvite: () -> Unit,
    onAuthorClick: (DirectoryEntry, ServerMember?) -> Unit,
    viewModel: ConcordViewModel,
) {
    val colors = LocalConcordColors.current
    when {
        selectedDm != null -> {
            DmChatPane(
                dm = selectedDm,
                messages = dmMessages,
                currentUserId = currentUserId,
                fontScale = fontScale,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                onSendMessage = { text, reply -> viewModel.sendDmMessage(text, reply) },
                onToggleReaction = { msg, emoji -> viewModel.toggleDmReaction(msg, emoji) },
            )
        }
        selectedServer != null && selectedChannel != null -> {
            ChannelChatPane(
                server = selectedServer,
                channel = selectedChannel,
                messages = messages,
                currentUserId = currentUserId,
                compactMode = compactMode,
                fontScale = fontScale,
                showBackButton = showBackButton,
                onBackClick = onBackClick,
                onOpenMembers = onOpenMembers,
                onOpenInvite = onOpenInvite,
                onOpenThread = { viewModel.openThread(it.id) },
                onAuthorClick = { msg ->
                    val member = members.firstOrNull { it.userId == msg.authorId }
                    val entry = directory.firstOrNull { it.userId == msg.authorId }
                        ?: DirectoryEntry(
                            id = msg.authorId,
                            userId = msg.authorId,
                            displayName = msg.authorName,
                            handle = member?.handle ?: "user",
                            avatarUrl = msg.authorAvatar,
                            status = member?.status ?: "online",
                        )
                    onAuthorClick(entry, member)
                },
                onSendMessage = { text, reply, aName, aType, aSize, aUrl ->
                    viewModel.sendChannelMessage(
                        rawText = text,
                        replyTo = reply,
                        threadId = threadParent?.id ?: "",
                        attachmentName = aName,
                        attachmentType = aType,
                        attachmentSize = aSize,
                        attachmentUrl = aUrl,
                    )
                },
                onCreatePoll = { q, opts -> viewModel.createPollInChannel(q, opts, threadParent?.id ?: "") },
                onEditMessage = { id, content -> viewModel.editChannelMessage(id, content) },
                onDeleteMessage = { id -> viewModel.deleteChannelMessage(id) },
                onTogglePin = { viewModel.togglePin(it) },
                onToggleReaction = { msg, emoji -> viewModel.toggleReaction(msg, emoji) },
                onVotePoll = { msg, idx -> viewModel.votePoll(msg, idx) },
                onCopyFeedback = { viewModel.emitToast(it) },
                threadParent = threadParent,
                onCloseThread = { viewModel.openThread(null) },
            )
        }
        else -> {
            Box(
                modifier = Modifier.fillMaxSize().background(colors.chatBackground),
                contentAlignment = Alignment.Center,
            ) {
                Text("Pick a channel or DM to start chatting", color = colors.textMuted)
            }
        }
    }
}

@Composable
private fun ServerRail(
    servers: List<Server>,
    selectedServerId: String?,
    activeVoiceServerId: String?,
    dmsSelected: Boolean,
    favoritesSelected: Boolean,
    onSelectDms: () -> Unit,
    onSelectFavorites: () -> Unit,
    onSelectServer: (String) -> Unit,
    onAddServer: () -> Unit,
    onDiscover: () -> Unit,
) {
    val colors = LocalConcordColors.current
    LazyColumn(
        modifier = Modifier
            .width(72.dp)
            .fillMaxHeight()
            .background(colors.railBackground),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 10.dp, bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            val dmCorner by animateDpAsState(
                targetValue = if (dmsSelected) 16.dp else 24.dp,
                animationSpec = spring(stiffness = 500f),
                label = "dm_corner",
            )
            RailPillRow(selected = dmsSelected) {
                Surface(
                    color = if (dmsSelected) colors.brand else colors.cardBackground,
                    shape = RoundedCornerShape(dmCorner),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onSelectDms)
                        .testTag("rail_dm_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubble,
                            contentDescription = "Direct Messages",
                            tint = if (dmsSelected) Color.White else colors.textSecondary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
            }
        }
        // Authentic Screenshot 2 Favorites / Star Rounded-Square Rail Icon
        item {
            RailPillRow(selected = favoritesSelected) {
                Surface(
                    color = if (favoritesSelected) colors.elevatedSurface else colors.cardBackground,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onSelectFavorites)
                        .testTag("rail_favorites_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Friends and favorites",
                            tint = if (favoritesSelected) Color.White else colors.textSecondary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }
            }
        }
        item {
            HorizontalDivider(
                color = colors.divider,
                thickness = 2.dp,
                modifier = Modifier
                    .width(32.dp)
                    .clip(CircleShape),
            )
        }
        items(servers, key = { it.id }) { srv ->
            val selected = srv.id == selectedServerId
            RailPillRow(selected = selected) {
                ServerIcon(
                    name = srv.name,
                    iconPreset = srv.iconPreset,
                    iconUrl = srv.iconUrl,
                    bannerColor = srv.bannerColor,
                    selected = selected,
                    hasActiveVoice = srv.id == activeVoiceServerId,
                    onClick = { onSelectServer(srv.id) },
                    modifier = Modifier.testTag("server_icon_${srv.id}"),
                )
            }
        }
        item {
            Surface(
                color = colors.cardBackground,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onAddServer)
                    .testTag("rail_add_server"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add a Server", tint = colors.online)
                }
            }
        }
        item {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    color = colors.cardBackground,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onDiscover)
                        .testTag("rail_discover"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Explore, contentDescription = "Discover Servers", tint = colors.online)
                    }
                }
                if (servers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 5.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.dnd)
                            .border(1.5.dp, colors.railBackground, RoundedCornerShape(8.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "NEW",
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.4.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RailPillRow(selected: Boolean, content: @Composable () -> Unit) {
    val colors = LocalConcordColors.current
    val pillHeight by animateDpAsState(
        targetValue = if (selected) 38.dp else 0.dp,
        animationSpec = spring(stiffness = 500f),
        label = "rail_pill",
    )
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (pillHeight > 0.dp) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .height(pillHeight)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(colors.textPrimary),
            )
        }
        content()
    }
}

@Composable
private fun ChannelSidebar(
    server: Server,
    channels: List<Channel>,
    voiceStates: List<VoiceState>,
    selectedChannelId: String?,
    onSelectChannel: (Channel) -> Unit,
    onCreateChannel: () -> Unit,
    onInvite: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = LocalConcordColors.current
    var searchQuery by remember(server.id) { mutableStateOf("") }
    val filteredChannels = remember(channels, searchQuery) {
        if (searchQuery.isBlank()) channels
        else channels.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }
    val grouped = remember(filteredChannels) { filteredChannels.groupBy { it.category } }
    val collapsed = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.sidebarBackground),
    ) {
        // Server Title Header (modern Discord mobile sheet top)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenSettings)
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = server.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.online),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "${server.memberUids.size} ${if (server.memberUids.size == 1) "Member" else "Members"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                    )
                }
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("server_settings_button")) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Server settings",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Authentic Discord Mobile Search Pill + Invite Circle Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.railBackground)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.brand),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Surface(
                color = colors.inputBackground,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onInvite)
                    .testTag("server_invite_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = "Invite people",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        HorizontalDivider(color = colors.divider, thickness = 0.5.dp, modifier = Modifier.padding(top = 4.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 4.dp, bottom = 104.dp),
        ) {
            grouped.forEach { (category, list) ->
                val isCollapsed = collapsed[category] == true
                item(key = "cat_$category") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { collapsed[category] = !isCollapsed }
                            .padding(start = 6.dp, top = 6.dp, bottom = 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isCollapsed) Icons.Rounded.KeyboardArrowRight else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.5.sp,
                            color = colors.textMuted,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onCreateChannel, modifier = Modifier.size(48.dp)) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Create channel",
                                tint = colors.textMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                if (!isCollapsed) {
                    items(list, key = { it.id }) { ch ->
                        val selected = ch.id == selectedChannelId
                        val voiceInChannel = if (ch.type == "voice") {
                            voiceStates.filter { it.channelId == ch.id }
                        } else emptyList()

                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) colors.elevatedSurface else Color.Transparent)
                                    .clickable { onSelectChannel(ch) }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("channel_${ch.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = when (ch.type) {
                                        "voice" -> Icons.Rounded.VolumeUp
                                        "announcement" -> Icons.Rounded.Campaign
                                        "forum" -> Icons.Rounded.Forum
                                        else -> Icons.Rounded.Tag
                                    },
                                    contentDescription = null,
                                    tint = if (selected) colors.textPrimary else colors.textMuted,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = ch.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 15.5.sp,
                                    color = if (selected) colors.textPrimary else colors.textSecondary,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (voiceInChannel.isNotEmpty()) {
                                    Surface(
                                        color = colors.inputBackground,
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Text(
                                            text = voiceInChannel.size.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.online,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            voiceInChannel.forEach { vp ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 34.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    UserAvatar(
                                        name = vp.displayName,
                                        avatarUrl = vp.avatarUrl,
                                        size = 24.dp,
                                        speaking = vp.speaking,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        vp.displayName,
                                        color = if (vp.speaking) colors.online else colors.textSecondary,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (vp.muted) {
                                        Icon(Icons.Rounded.MicOff, contentDescription = null, tint = colors.dnd, modifier = Modifier.size(14.dp))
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

@Composable
private fun MembersListPane(
    members: List<ServerMember>,
    onMemberClick: (ServerMember) -> Unit,
) {
    val colors = LocalConcordColors.current
    val grouped = remember(members) { members.groupBy { it.roleName } }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.sidebarBackground)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        grouped.forEach { (roleName, list) ->
            item(key = "role_$roleName") {
                Text(
                    text = "${roleName.uppercase()} — ${list.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = colors.textMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                )
            }
            items(list, key = { it.userId }) { m ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onMemberClick(m) }
                        .padding(vertical = 7.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatar(
                        name = m.displayName,
                        avatarUrl = m.avatarUrl,
                        size = 34.dp,
                        status = m.status,
                        cutoutColor = colors.sidebarBackground,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = m.nickname.ifBlank { m.displayName },
                                color = parseHexColor(m.roleColor, colors.textPrimary),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (m.roleName == "Owner") {
                                Spacer(Modifier.width(4.dp))
                                OwnerCrownIcon()
                            }
                        }
                        if (m.customStatus.isNotBlank()) {
                            Text(
                                text = m.customStatus,
                                color = colors.textMuted,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
