package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.AuditLog
import com.example.data.Channel
import com.example.data.ChatMessage
import com.example.data.DirectMessage
import com.example.data.DirectoryEntry
import com.example.data.DiscordInvitePreview
import com.example.data.DmMessage
import com.example.data.FriendRelation
import com.example.data.NotificationItem
import com.example.data.PreferencesRepository
import com.example.data.Server
import com.example.data.ServerMember
import com.example.data.ServerRepository
import com.example.data.ServerRole
import com.example.data.SlashCommandProcessor
import com.example.data.SocialRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VoiceState
import com.example.ui.theme.ConcordThemeMode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RootTab { HOME, NOTIFICATIONS, YOU }

@OptIn(ExperimentalCoroutinesApi::class)
class ConcordViewModel(
    val currentUserId: String,
    private val serverRepository: ServerRepository,
    private val socialRepository: SocialRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents = _toastEvents.asSharedFlow()

    private val _activeTab = MutableStateFlow(RootTab.HOME)
    val activeTab: StateFlow<RootTab> = _activeTab.asStateFlow()

    private val _selectedServerId = MutableStateFlow<String?>(null)
    val selectedServerId: StateFlow<String?> = _selectedServerId.asStateFlow()

    private val _selectedChannelId = MutableStateFlow<String?>(null)
    val selectedChannelId: StateFlow<String?> = _selectedChannelId.asStateFlow()

    private val _selectedDmId = MutableStateFlow<String?>(null)
    val selectedDmId: StateFlow<String?> = _selectedDmId.asStateFlow()

    private val _activeThreadParentId = MutableStateFlow<String?>(null)
    val activeThreadParentId: StateFlow<String?> = _activeThreadParentId.asStateFlow()

    private val _activeVoiceServerId = MutableStateFlow<String?>(null)
    val activeVoiceServerId: StateFlow<String?> = _activeVoiceServerId.asStateFlow()

    private val _activeVoiceChannelId = MutableStateFlow<String?>(null)
    val activeVoiceChannelId: StateFlow<String?> = _activeVoiceChannelId.asStateFlow()

    private val _showVoiceFullScreen = MutableStateFlow(false)
    val showVoiceFullScreen: StateFlow<Boolean> = _showVoiceFullScreen.asStateFlow()

    private val _localMuted = MutableStateFlow(false)
    val localMuted: StateFlow<Boolean> = _localMuted.asStateFlow()

    private val _localDeafened = MutableStateFlow(false)
    val localDeafened: StateFlow<Boolean> = _localDeafened.asStateFlow()

    private val _localVideoOn = MutableStateFlow(false)
    val localVideoOn: StateFlow<Boolean> = _localVideoOn.asStateFlow()

    private val _localScreenSharing = MutableStateFlow(false)
    val localScreenSharing: StateFlow<Boolean> = _localScreenSharing.asStateFlow()

    private val _mobileShowingChat = MutableStateFlow(false)
    val mobileShowingChat: StateFlow<Boolean> = _mobileShowingChat.asStateFlow()

    private val _isBootstrapping = MutableStateFlow(true)
    val isBootstrapping: StateFlow<Boolean> = _isBootstrapping.asStateFlow()

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppPreferences(),
        )

    private fun <T> Flow<T>.toUiState(tag: String, fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("ConcordVM", "Error in $tag", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        socialRepository.observeProfile(currentUserId)
            .toUiState("profile", "Failed to load profile")

    val directory: StateFlow<UiState<List<DirectoryEntry>>> =
        socialRepository.observeDirectory()
            .toUiState("directory", "Failed to load users")

    val friends: StateFlow<UiState<List<FriendRelation>>> =
        socialRepository.observeFriends(currentUserId)
            .toUiState("friends", "Failed to load friends")

    val notifications: StateFlow<UiState<List<NotificationItem>>> =
        socialRepository.observeNotifications(currentUserId)
            .toUiState("notifications", "Failed to load notifications")

    val myServers: StateFlow<UiState<List<Server>>> =
        serverRepository.observeMyServers(currentUserId)
            .toUiState("myServers", "Failed to load servers")

    val discoverServers: StateFlow<UiState<List<Server>>> =
        serverRepository.observeDiscoverableServers(currentUserId)
            .toUiState("discoverServers", "Failed to load discoverable servers")

    val directMessages: StateFlow<UiState<List<DirectMessage>>> =
        socialRepository.observeDirectMessages(currentUserId)
            .toUiState("directMessages", "Failed to load DMs")

    val channels: StateFlow<UiState<List<Channel>>> =
        _selectedServerId.flatMapLatest { serverId ->
            if (serverId.isNullOrBlank()) flowOf(emptyList())
            else serverRepository.observeChannels(serverId, currentUserId)
        }.toUiState("channels", "Failed to load channels")

    val messages: StateFlow<UiState<List<ChatMessage>>> =
        combine(_selectedServerId, _selectedChannelId) { sId, cId -> sId to cId }
            .flatMapLatest { (sId, cId) ->
                if (sId.isNullOrBlank() || cId.isNullOrBlank()) flowOf(emptyList())
                else serverRepository.observeMessages(sId, cId, currentUserId)
            }.toUiState("messages", "Failed to load messages")

    val members: StateFlow<UiState<List<ServerMember>>> =
        _selectedServerId.flatMapLatest { sId ->
            if (sId.isNullOrBlank()) flowOf(emptyList())
            else serverRepository.observeMembers(sId, currentUserId)
        }.toUiState("members", "Failed to load members")

    val roles: StateFlow<UiState<List<ServerRole>>> =
        _selectedServerId.flatMapLatest { sId ->
            if (sId.isNullOrBlank()) flowOf(emptyList())
            else serverRepository.observeRoles(sId, currentUserId)
        }.toUiState("roles", "Failed to load roles")

    val voiceStates: StateFlow<UiState<List<VoiceState>>> =
        _selectedServerId.flatMapLatest { sId ->
            if (sId.isNullOrBlank()) flowOf(emptyList())
            else serverRepository.observeVoiceStates(sId, currentUserId)
        }.toUiState("voiceStates", "Failed to load voice state")

    val activeVoiceStates: StateFlow<UiState<List<VoiceState>>> =
        _activeVoiceServerId.flatMapLatest { sId ->
            if (sId.isNullOrBlank()) flowOf(emptyList())
            else serverRepository.observeVoiceStates(sId, currentUserId)
        }.toUiState("activeVoiceStates", "Failed to load active call")

    val auditLogs: StateFlow<UiState<List<AuditLog>>> =
        _selectedServerId.flatMapLatest { sId ->
            if (sId.isNullOrBlank()) flowOf(emptyList())
            else serverRepository.observeAuditLogs(sId, currentUserId)
        }.toUiState("auditLogs", "Failed to load audit logs")

    val dmMessages: StateFlow<UiState<List<DmMessage>>> =
        _selectedDmId.flatMapLatest { dmId ->
            if (dmId.isNullOrBlank()) flowOf(emptyList())
            else socialRepository.observeDmMessages(dmId, currentUserId)
        }.toUiState("dmMessages", "Failed to load DM messages")

    init {
        bootstrapAccount()
    }

    private fun bootstrapAccount() {
        viewModelScope.launch {
            _isBootstrapping.value = true
            val profileResult = socialRepository.ensureUserProfile()
            profileResult.onSuccess {
                val prefs = runCatching { preferencesRepository.preferences.first() }.getOrNull()
                if (prefs != null && !prefs.cleanedStarterServers) {
                    val res = serverRepository.cleanupLegacyStarterServers()
                    if (res.isSuccess) {
                        preferencesRepository.setCleanedStarterServers(true)
                        if ((res.getOrNull() ?: 0) > 0) {
                            _selectedServerId.value = null
                            _selectedChannelId.value = null
                            _mobileShowingChat.value = false
                        }
                    }
                }
            }.onFailure { err ->
                emitToast(err.localizedMessage ?: "Failed to initialize profile")
            }
            _isBootstrapping.value = false
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun setTab(tab: RootTab) {
        _activeTab.value = tab
    }

    fun selectHomeDms() {
        _selectedServerId.value = null
        _selectedChannelId.value = null
        _activeThreadParentId.value = null
        _mobileShowingChat.value = false
    }

    fun selectServer(serverId: String) {
        if (_selectedServerId.value != serverId) {
            _selectedServerId.value = serverId
            _selectedDmId.value = null
            _selectedChannelId.value = null
            _activeThreadParentId.value = null
            _mobileShowingChat.value = false
        }
    }

    fun selectChannel(channelId: String) {
        _selectedChannelId.value = channelId
        _selectedDmId.value = null
        _activeThreadParentId.value = null
        _mobileShowingChat.value = true
    }

    fun selectDm(dmId: String?) {
        _selectedDmId.value = dmId
        if (dmId != null) {
            _selectedServerId.value = null
            _selectedChannelId.value = null
            _mobileShowingChat.value = true
        } else {
            _mobileShowingChat.value = false
        }
    }

    fun setMobileShowingChat(show: Boolean) {
        _mobileShowingChat.value = show
    }

    fun openThread(parentMessageId: String?) {
        _activeThreadParentId.value = parentMessageId
    }

    fun setShowVoiceFullScreen(show: Boolean) {
        _showVoiceFullScreen.value = show
    }

    private fun currentProfileOrNull(): UserProfile? =
        (userProfile.value as? UiState.Success)?.data

    private fun currentServerOrNull(): Server? {
        val list = (myServers.value as? UiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.id == _selectedServerId.value }
    }

    private fun currentChannelOrNull(): Channel? {
        val list = (channels.value as? UiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.id == _selectedChannelId.value }
    }

    private fun currentMemberOrNull(): ServerMember? {
        val list = (members.value as? UiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.userId == currentUserId }
    }

    private fun currentDmOrNull(): DirectMessage? {
        val list = (directMessages.value as? UiState.Success)?.data.orEmpty()
        return list.firstOrNull { it.id == _selectedDmId.value }
    }

    fun sendChannelMessage(
        rawText: String,
        replyTo: ChatMessage? = null,
        threadId: String = "",
        attachmentName: String = "",
        attachmentType: String = "",
        attachmentSize: String = "",
        attachmentUrl: String = "",
    ) {
        val server = currentServerOrNull() ?: return
        val channel = currentChannelOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        val member = currentMemberOrNull()

        val outcome = SlashCommandProcessor.process(rawText)
        when (outcome) {
            is SlashCommandProcessor.Outcome.LocalHint -> {
                emitToast(outcome.text)
            }
            is SlashCommandProcessor.Outcome.Poll -> {
                viewModelScope.launch {
                    serverRepository.sendMessage(
                        server = server,
                        channel = channel,
                        sender = profile,
                        member = member,
                        content = "",
                        threadId = threadId,
                        pollQuestion = outcome.question,
                        pollOptions = outcome.options,
                    ).onFailure { emitToast(it.localizedMessage ?: "Failed to create poll") }
                }
            }
            is SlashCommandProcessor.Outcome.PlainText -> {
                viewModelScope.launch {
                    serverRepository.sendMessage(
                        server = server,
                        channel = channel,
                        sender = profile,
                        member = member,
                        content = outcome.text,
                        replyTo = replyTo,
                        threadId = threadId,
                        attachmentName = attachmentName,
                        attachmentType = attachmentType,
                        attachmentSize = attachmentSize,
                        attachmentUrl = attachmentUrl,
                    ).onFailure { emitToast(it.localizedMessage ?: "Failed to send message") }
                }
            }
        }
    }

    fun createPollInChannel(question: String, options: List<String>, threadId: String = "") {
        val server = currentServerOrNull() ?: return
        val channel = currentChannelOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        val member = currentMemberOrNull()
        viewModelScope.launch {
            serverRepository.sendMessage(
                server = server,
                channel = channel,
                sender = profile,
                member = member,
                content = "",
                threadId = threadId,
                pollQuestion = question.trim(),
                pollOptions = options.map { it.trim() }.filter { it.isNotBlank() }.take(6),
            ).onFailure { emitToast(it.localizedMessage ?: "Failed to post poll") }
        }
    }

    fun editChannelMessage(messageId: String, newContent: String) {
        val sId = _selectedServerId.value ?: return
        val cId = _selectedChannelId.value ?: return
        viewModelScope.launch {
            serverRepository.editMessage(sId, cId, messageId, newContent)
                .onFailure { emitToast(it.localizedMessage ?: "Failed to edit message") }
        }
    }

    fun deleteChannelMessage(messageId: String) {
        val sId = _selectedServerId.value ?: return
        val cId = _selectedChannelId.value ?: return
        viewModelScope.launch {
            serverRepository.deleteMessage(sId, cId, messageId)
                .onFailure { emitToast(it.localizedMessage ?: "Failed to delete message") }
        }
    }

    fun togglePin(message: ChatMessage) {
        val sId = _selectedServerId.value ?: return
        val cId = _selectedChannelId.value ?: return
        viewModelScope.launch {
            serverRepository.togglePinMessage(sId, cId, message)
                .onSuccess { emitToast(if (message.pinned) "Message unpinned" else "Message pinned") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to update pin") }
        }
    }

    fun toggleReaction(message: ChatMessage, emoji: String) {
        val sId = _selectedServerId.value ?: return
        val cId = _selectedChannelId.value ?: return
        viewModelScope.launch {
            serverRepository.toggleReaction(sId, cId, message, emoji)
                .onFailure { emitToast(it.localizedMessage ?: "Failed to react") }
        }
    }

    fun votePoll(message: ChatMessage, optionIndex: Int) {
        val sId = _selectedServerId.value ?: return
        val cId = _selectedChannelId.value ?: return
        viewModelScope.launch {
            serverRepository.votePoll(sId, cId, message, optionIndex)
                .onFailure { emitToast(it.localizedMessage ?: "Failed to record vote") }
        }
    }

    fun createServer(
        name: String,
        description: String,
        iconPreset: String,
        bannerColor: String,
        template: String,
        discoverable: Boolean,
        iconUrl: String = "",
    ) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.createServerWithTemplate(
                profile = profile,
                name = name,
                description = description,
                iconPreset = iconPreset,
                bannerColor = bannerColor,
                template = template,
                discoverable = discoverable,
                iconUrl = iconUrl,
            ).onSuccess { server ->
                selectServer(server.id)
                emitToast("Created ${server.name}")
            }.onFailure { emitToast(it.localizedMessage ?: "Failed to create server") }
        }
    }

    fun importDiscordServer(
        preview: DiscordInvitePreview,
        template: String,
        discoverable: Boolean,
    ) {
        val profile = currentProfileOrNull() ?: return
        val extraType = if (preview.channelType == 2 || preview.channelType == 13) "voice" else "text"
        val desc = buildString {
            if (preview.description.isNotBlank()) append(preview.description)
            else append("Imported from Discord (${preview.code})")
            if (preview.memberCount > 0) append(" • ${preview.memberCount} members on Discord")
        }.take(300)
        viewModelScope.launch {
            serverRepository.createServerWithTemplate(
                profile = profile,
                name = preview.name,
                description = desc,
                iconPreset = "default",
                bannerColor = "#5865F2",
                template = template,
                discoverable = discoverable,
                iconUrl = preview.iconUrl,
                extraChannelName = preview.channelName,
                extraChannelType = extraType,
            ).onSuccess { server ->
                selectServer(server.id)
                emitToast("Transferred ${server.name} from Discord!")
            }.onFailure { emitToast(it.localizedMessage ?: "Failed to import server") }
        }
    }

    fun joinByInvite(code: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.joinServerByInvite(profile, code)
                .onSuccess { serverId ->
                    selectServer(serverId)
                    emitToast("Joined server!")
                }.onFailure { emitToast(it.localizedMessage ?: "Invalid invite code") }
        }
    }

    fun joinServer(serverId: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.joinServer(profile, serverId)
                .onSuccess {
                    selectServer(serverId)
                    emitToast("Joined server!")
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to join server") }
        }
    }

    fun leaveCurrentServer() {
        val server = currentServerOrNull() ?: return
        viewModelScope.launch {
            serverRepository.leaveServer(server)
                .onSuccess {
                    selectHomeDms()
                    emitToast("Left ${server.name}")
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to leave server") }
        }
    }

    fun deleteCurrentServer() {
        val server = currentServerOrNull() ?: return
        viewModelScope.launch {
            serverRepository.deleteServer(server.id)
                .onSuccess {
                    selectHomeDms()
                    emitToast("Deleted ${server.name}")
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to delete server") }
        }
    }

    fun updateServerSettings(
        name: String,
        description: String,
        iconPreset: String,
        bannerColor: String,
        discoverable: Boolean,
        region: String,
        verificationLevel: String,
    ) {
        val server = currentServerOrNull() ?: return
        viewModelScope.launch {
            serverRepository.updateServerSettings(
                server = server,
                name = name,
                description = description,
                iconPreset = iconPreset,
                bannerColor = bannerColor,
                discoverable = discoverable,
                region = region,
                verificationLevel = verificationLevel,
            ).onSuccess { emitToast("Server settings saved") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to save settings") }
        }
    }

    fun createChannel(
        name: String,
        topic: String,
        category: String,
        type: String,
        slowmodeSeconds: Long = 0L,
        nsfw: Boolean = false,
    ) {
        val server = currentServerOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        val count = ((channels.value as? UiState.Success)?.data?.size ?: 0).toLong()
        viewModelScope.launch {
            serverRepository.createChannel(
                server = server,
                actorName = profile.displayName,
                name = name,
                topic = topic,
                category = category,
                type = type,
                position = count,
                slowmodeSeconds = slowmodeSeconds,
                nsfw = nsfw,
            ).onSuccess { ch ->
                if (ch.type != "voice") selectChannel(ch.id)
                emitToast("Created #${ch.name}")
            }.onFailure { emitToast(it.localizedMessage ?: "Failed to create channel") }
        }
    }

    fun deleteChannel(channel: Channel) {
        val server = currentServerOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.deleteChannel(server, channel, profile.displayName)
                .onSuccess {
                    if (_selectedChannelId.value == channel.id) _selectedChannelId.value = null
                    emitToast("Deleted #${channel.name}")
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to delete channel") }
        }
    }

    fun createRole(
        name: String,
        colorHex: String,
        level: Long,
        canManageChannels: Boolean,
        canManageMessages: Boolean,
        canKickMembers: Boolean,
        canMentionEveryone: Boolean,
    ) {
        val server = currentServerOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.createRole(
                server, profile.displayName, name, colorHex, level,
                canManageChannels, canManageMessages, canKickMembers, canMentionEveryone,
            ).onSuccess { emitToast("Role created") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to create role") }
        }
    }

    fun deleteRole(role: ServerRole) {
        val server = currentServerOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.deleteRole(server, role, profile.displayName)
                .onSuccess { emitToast("Deleted ${role.name}") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to delete role") }
        }
    }

    fun assignRole(memberId: String, role: ServerRole) {
        val server = currentServerOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.assignRoleToMember(server, memberId, role, profile.displayName)
                .onSuccess { emitToast("Assigned ${role.name}") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to assign role") }
        }
    }

    fun joinVoiceChannel(server: Server, channel: Channel) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            serverRepository.joinVoiceChannel(server, channel, profile)
                .onSuccess {
                    _activeVoiceServerId.value = server.id
                    _activeVoiceChannelId.value = channel.id
                    _localMuted.value = false
                    _localDeafened.value = false
                    _localVideoOn.value = false
                    _localScreenSharing.value = false
                    _showVoiceFullScreen.value = true
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to join voice") }
        }
    }

    fun leaveVoiceChannel() {
        val sId = _activeVoiceServerId.value ?: return
        viewModelScope.launch {
            serverRepository.leaveVoiceChannel(sId)
            _activeVoiceServerId.value = null
            _activeVoiceChannelId.value = null
            _showVoiceFullScreen.value = false
            _localMuted.value = false
            _localDeafened.value = false
            _localVideoOn.value = false
            _localScreenSharing.value = false
        }
    }

    fun toggleMute() {
        val sId = _activeVoiceServerId.value ?: return
        val next = !_localMuted.value
        _localMuted.value = next
        viewModelScope.launch {
            serverRepository.updateVoiceState(sId, muted = next, speaking = if (next) false else null)
        }
    }

    fun toggleDeafen() {
        val sId = _activeVoiceServerId.value ?: return
        val next = !_localDeafened.value
        _localDeafened.value = next
        if (next) _localMuted.value = true
        viewModelScope.launch {
            serverRepository.updateVoiceState(sId, deafened = next, muted = if (next) true else _localMuted.value)
        }
    }

    fun toggleVideo() {
        val sId = _activeVoiceServerId.value ?: return
        val next = !_localVideoOn.value
        _localVideoOn.value = next
        viewModelScope.launch { serverRepository.updateVoiceState(sId, videoOn = next) }
    }

    fun toggleScreenShare() {
        val sId = _activeVoiceServerId.value ?: return
        val next = !_localScreenSharing.value
        _localScreenSharing.value = next
        viewModelScope.launch { serverRepository.updateVoiceState(sId, screenSharing = next) }
    }

    fun setSpeaking(speaking: Boolean) {
        val sId = _activeVoiceServerId.value ?: return
        if (_localMuted.value && speaking) return
        viewModelScope.launch { serverRepository.updateVoiceState(sId, speaking = speaking) }
    }

    fun triggerSoundboard(emoji: String) {
        val sId = _activeVoiceServerId.value ?: return
        viewModelScope.launch {
            serverRepository.updateVoiceState(sId, soundEmoji = emoji)
            emitToast("Played sound $emoji")
        }
    }

    // --- Social: Profile, Friends, Notifications, DMs ---

    fun updateProfile(
        displayName: String,
        handle: String,
        bio: String,
        pronouns: String,
        customStatus: String,
        customStatusEmoji: String,
        status: String,
        bannerColor: String,
    ) {
        viewModelScope.launch {
            socialRepository.updateProfile(
                displayName, handle, bio, pronouns, customStatus, customStatusEmoji, status, bannerColor
            ).onSuccess { emitToast("Profile updated") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to update profile") }
        }
    }

    fun updatePresence(status: String, customStatus: String? = null, customEmoji: String? = null) {
        viewModelScope.launch {
            socialRepository.updatePresence(status, customStatus, customEmoji)
                .onSuccess { emitToast("Status set to ${status.replaceFirstChar { it.uppercase() }}") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to update status") }
        }
    }

    fun sendFriendRequest(target: DirectoryEntry) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            socialRepository.sendFriendRequest(profile, target)
                .onSuccess { emitToast("Friend request sent to ${target.displayName}") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to send request") }
        }
    }

    fun acceptFriend(friendId: String) {
        viewModelScope.launch {
            socialRepository.acceptFriendRequest(friendId)
                .onSuccess { emitToast("Friend added!") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to accept request") }
        }
    }

    fun removeFriend(friendId: String) {
        viewModelScope.launch {
            socialRepository.removeFriend(friendId)
                .onSuccess { emitToast("Removed") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to remove") }
        }
    }

    fun blockUser(target: DirectoryEntry) {
        viewModelScope.launch {
            socialRepository.blockFriend(target)
                .onSuccess { emitToast("Blocked ${target.displayName}") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to block user") }
        }
    }

    fun updateFriendNote(friendId: String, note: String) {
        viewModelScope.launch {
            socialRepository.updateFriendNote(friendId, note)
                .onSuccess { emitToast("Note saved") }
                .onFailure { emitToast(it.localizedMessage ?: "Failed to save note") }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { socialRepository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        val unread = (notifications.value as? UiState.Success)?.data
            ?.filter { !it.read }?.map { it.id }.orEmpty()
        viewModelScope.launch {
            socialRepository.markAllNotificationsRead(unread)
                .onSuccess { emitToast("Inbox cleared") }
        }
    }

    fun openDmWith(target: DirectoryEntry) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            socialRepository.openOrCreateDm(profile, listOf(target))
                .onSuccess { dm ->
                    _activeTab.value = RootTab.HOME
                    selectDm(dm.id)
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to open DM") }
        }
    }

    fun createGroupDm(targets: List<DirectoryEntry>, name: String) {
        val profile = currentProfileOrNull() ?: return
        viewModelScope.launch {
            socialRepository.openOrCreateDm(profile, targets, name)
                .onSuccess { dm ->
                    _activeTab.value = RootTab.HOME
                    selectDm(dm.id)
                    emitToast("Group DM created")
                }.onFailure { emitToast(it.localizedMessage ?: "Failed to create group DM") }
        }
    }

    fun sendDmMessage(
        rawText: String,
        replyTo: DmMessage? = null,
        attachmentName: String = "",
        attachmentType: String = "",
        attachmentSize: String = "",
        attachmentUrl: String = "",
    ) {
        val dm = currentDmOrNull() ?: return
        val profile = currentProfileOrNull() ?: return
        val outcome = SlashCommandProcessor.process(rawText)
        when (outcome) {
            is SlashCommandProcessor.Outcome.LocalHint -> emitToast(outcome.text)
            is SlashCommandProcessor.Outcome.Poll -> viewModelScope.launch {
                socialRepository.sendDmMessage(dm, profile, "", pollQuestion = outcome.question, pollOptions = outcome.options)
            }
            is SlashCommandProcessor.Outcome.PlainText -> viewModelScope.launch {
                socialRepository.sendDmMessage(
                    dm, profile, outcome.text, replyTo, attachmentName, attachmentType, attachmentSize, attachmentUrl
                ).onFailure { emitToast(it.localizedMessage ?: "Failed to send message") }
            }
        }
    }

    fun toggleDmReaction(message: DmMessage, emoji: String) {
        val dmId = _selectedDmId.value ?: return
        viewModelScope.launch { socialRepository.toggleDmReaction(dmId, message, emoji) }
    }

    fun editDmMessage(messageId: String, newContent: String) {
        val dmId = _selectedDmId.value ?: return
        viewModelScope.launch { socialRepository.editDmMessage(dmId, messageId, newContent) }
    }

    fun deleteDmMessage(messageId: String) {
        val dmId = _selectedDmId.value ?: return
        viewModelScope.launch { socialRepository.deleteDmMessage(dmId, messageId) }
    }

    // --- Local Preferences ---
    fun setThemeMode(mode: ConcordThemeMode) = viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    fun setCompactMode(v: Boolean) = viewModelScope.launch { preferencesRepository.setCompactMode(v) }
    fun setFontScale(v: Float) = viewModelScope.launch { preferencesRepository.setFontScale(v) }
    fun setNoiseSuppression(v: Boolean) = viewModelScope.launch { preferencesRepository.setNoiseSuppression(v) }
    fun setPushToTalk(v: Boolean) = viewModelScope.launch { preferencesRepository.setPushToTalk(v) }
    fun setInputSensitivity(v: Float) = viewModelScope.launch { preferencesRepository.setInputSensitivity(v) }
    fun setMentionAlerts(v: Boolean) = viewModelScope.launch { preferencesRepository.setMentionAlerts(v) }
    fun setDmAlerts(v: Boolean) = viewModelScope.launch { preferencesRepository.setDmAlerts(v) }
    fun setAllowServerDms(v: Boolean) = viewModelScope.launch { preferencesRepository.setAllowServerDms(v) }
    fun setReadReceipts(v: Boolean) = viewModelScope.launch { preferencesRepository.setReadReceipts(v) }
    fun setExplicitFilter(v: Boolean) = viewModelScope.launch { preferencesRepository.setExplicitFilter(v) }
    fun setNameStyle(v: String) = viewModelScope.launch { preferencesRepository.setNameStyle(v) }
    fun setBoardNote(v: String) = viewModelScope.launch { preferencesRepository.setBoardNote(v) }
    fun setWishlistRaw(v: String) = viewModelScope.launch { preferencesRepository.setWishlistRaw(v) }
    fun setRecapSeen(v: Boolean) = viewModelScope.launch { preferencesRepository.setRecapSeen(v) }
    fun setTypingIndicator(v: Boolean) = viewModelScope.launch { preferencesRepository.setTypingIndicator(v) }
    fun setHideMutedChannels(v: Boolean) = viewModelScope.launch { preferencesRepository.setHideMutedChannels(v) }
    fun setLocalAvatarPath(path: String) = viewModelScope.launch { preferencesRepository.setLocalAvatarPath(path) }
    fun setLocalBannerPath(path: String) = viewModelScope.launch { preferencesRepository.setLocalBannerPath(path) }
    fun resetPreferences() = viewModelScope.launch {
        preferencesRepository.resetPreferences()
        emitToast("Preferences reset to defaults")
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
