package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val handle: String = "",
    val discriminator: String = "0001",
    val bio: String = "",
    val pronouns: String = "",
    val customStatus: String = "",
    val customStatusEmoji: String = "",
    val status: String = "online",
    val avatarUrl: String = "",
    val bannerColor: String = "#5865F2",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DirectoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val discriminator: String = "0001",
    val friendCode: String = "",
    val bio: String = "",
    val pronouns: String = "",
    val customStatus: String = "",
    val customStatusEmoji: String = "",
    val status: String = "online",
    val avatarUrl: String = "",
    val bannerColor: String = "#5865F2",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FriendRelation(
    @DocumentId val id: String = "",
    val friendId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val avatarUrl: String = "",
    val status: String = "pending_out",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "system",
    val title: String = "",
    val body: String = "",
    val serverId: String = "",
    val channelId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatar: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Server(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconPreset: String = "default",
    val iconUrl: String = "",
    val bannerColor: String = "#5865F2",
    val ownerId: String = "",
    val inviteCode: String = "",
    val memberUids: List<String> = emptyList(),
    val channelIds: List<String> = emptyList(),
    val discoverable: Boolean = false,
    val region: String = "US West",
    val verificationLevel: String = "Medium",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class InviteCode(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val serverName: String = "",
    val iconPreset: String = "default",
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Channel(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val name: String = "",
    val topic: String = "",
    val category: String = "TEXT CHANNELS",
    val type: String = "text",
    val position: Long = 0L,
    val slowmodeSeconds: Long = 0L,
    val nsfw: Boolean = false,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val channelId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val authorRoleColor: String = "#F2F3F5",
    val authorRoleName: String = "Member",
    val content: String = "",
    val type: String = "default",
    val replyToId: String = "",
    val replyToAuthor: String = "",
    val replyToPreview: String = "",
    val pinned: Boolean = false,
    val edited: Boolean = false,
    val threadId: String = "",
    val threadCount: Long = 0L,
    val attachmentName: String = "",
    val attachmentType: String = "",
    val attachmentSize: String = "",
    val attachmentUrl: String = "",
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, List<String>> = emptyMap(),
    val reactions: Map<String, List<String>> = emptyMap(),
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ServerMember(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val avatarUrl: String = "",
    val status: String = "online",
    val customStatus: String = "",
    val roleName: String = "Member",
    val roleColor: String = "#B5BAC1",
    val roleLevel: Long = 10L,
    val nickname: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ServerRole(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val name: String = "",
    val colorHex: String = "#5865F2",
    val level: Long = 10L,
    val canManageChannels: Boolean = false,
    val canManageMessages: Boolean = false,
    val canKickMembers: Boolean = false,
    val canMentionEveryone: Boolean = false,
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VoiceState(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val channelId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val muted: Boolean = false,
    val deafened: Boolean = false,
    val speaking: Boolean = false,
    val videoOn: Boolean = false,
    val screenSharing: Boolean = false,
    val soundEmoji: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val serverId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val action: String = "",
    val target: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val name: String = "",
    val groupChat: Boolean = false,
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderName: String = "",
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DmMessage(
    @DocumentId val id: String = "",
    val dmId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorAvatar: String = "",
    val content: String = "",
    val type: String = "default",
    val replyToId: String = "",
    val replyToAuthor: String = "",
    val replyToPreview: String = "",
    val edited: Boolean = false,
    val pinned: Boolean = false,
    val reactions: Map<String, List<String>> = emptyMap(),
    val attachmentName: String = "",
    val attachmentType: String = "",
    val attachmentSize: String = "",
    val attachmentUrl: String = "",
    val pollQuestion: String = "",
    val pollOptions: List<String> = emptyList(),
    val pollVotes: Map<String, List<String>> = emptyMap(),
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
