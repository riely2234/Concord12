package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.random.Random

class ServerRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun safeHandleStreamError(
        error: Throwable,
        uid: String,
        op: OperationType,
        path: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    fun observeMyServers(userId: String): Flow<List<Server>> = flow {
        emitAll(
            db.collection("servers")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Server::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, "servers")
                    throw error
                }
        )
    }

    fun observeDiscoverableServers(userId: String): Flow<List<Server>> = flow {
        emitAll(
            db.collection("servers")
                .whereEqualTo("discoverable", true)
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Server::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.memberUids.size }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, "servers")
                    throw error
                }
        )
    }

    fun observeChannels(serverId: String, userId: String): Flow<List<Channel>> = flow {
        val path = "servers/$serverId/channels"
        emitAll(
            db.collection("servers").document(serverId).collection("channels")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Channel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy<Channel> { it.category }.thenBy { it.position })
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMessages(serverId: String, channelId: String, userId: String): Flow<List<ChatMessage>> = flow {
        val path = "servers/$serverId/channels/$channelId/messages"
        emitAll(
            db.collection("servers").document(serverId)
                .collection("channels").document(channelId)
                .collection("messages")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMembers(serverId: String, userId: String): Flow<List<ServerMember>> = flow {
        val path = "servers/$serverId/members"
        emitAll(
            db.collection("servers").document(serverId).collection("members")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServerMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<ServerMember> { it.roleLevel }.thenBy { it.displayName.lowercase() })
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeRoles(serverId: String, userId: String): Flow<List<ServerRole>> = flow {
        val path = "servers/$serverId/roles"
        emitAll(
            db.collection("servers").document(serverId).collection("roles")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ServerRole::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.level }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeVoiceStates(serverId: String, userId: String): Flow<List<VoiceState>> = flow {
        val path = "servers/$serverId/voiceState"
        emitAll(
            db.collection("servers").document(serverId).collection("voiceState")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VoiceState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAuditLogs(serverId: String, userId: String): Flow<List<AuditLog>> = flow {
        val path = "servers/$serverId/auditLogs"
        emitAll(
            db.collection("servers").document(serverId).collection("auditLogs")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun cleanupLegacyStarterServers(): Result<Int> {
        val uid = auth.currentUser?.uid ?: return Result.success(0)
        val legacyNames = setOf("Concord Lounge", "Pixel Raiders", "Dev Foundry")
        return try {
            val snap = db.collection("servers")
                .whereEqualTo("ownerId", uid)
                .get()
                .await()
            var removed = 0
            for (doc in snap.documents) {
                val name = doc.getString("name").orEmpty()
                if (name in legacyNames) {
                    val serverId = doc.id
                    runCatching {
                        val inviteCode = doc.getString("inviteCode").orEmpty()
                        if (inviteCode.isNotBlank()) {
                            db.collection("invites").document(inviteCode).delete().await()
                        }
                        db.collection("servers").document(serverId).delete().await()
                        removed++
                    }
                }
            }
            Result.success(removed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createServerWithTemplate(
        profile: UserProfile,
        name: String,
        description: String,
        iconPreset: String,
        bannerColor: String,
        template: String,
        discoverable: Boolean = false,
        iconUrl: String = "",
        extraChannelName: String = "",
        extraChannelType: String = "text",
    ): Result<Server> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeName = name.trim().take(64).ifBlank { "My Server" }
        val inviteCode = generateInviteCode()
        val serverRef = db.collection("servers").document()
        val serverId = serverRef.id
        val baseSpecs = when (template) {
            "gaming" -> listOf(
                Triple("announcements", "INFORMATION", "announcement"),
                Triple("lobby", "TEXT CHANNELS", "text"),
                Triple("lfg-ranked", "TEXT CHANNELS", "text"),
                Triple("clips-and-highlights", "TEXT CHANNELS", "forum"),
                Triple("Squad Alpha", "VOICE CHANNELS", "voice"),
                Triple("AFK Lounge", "VOICE CHANNELS", "voice"),
            )
            "dev" -> listOf(
                Triple("changelog", "INFORMATION", "announcement"),
                Triple("general-dev", "TEXT CHANNELS", "text"),
                Triple("code-help", "TEXT CHANNELS", "forum"),
                Triple("showcase", "TEXT CHANNELS", "text"),
                Triple("Pair Programming", "VOICE CHANNELS", "voice"),
                Triple("Standup Stage", "VOICE CHANNELS", "voice"),
            )
            "import" -> listOf(
                Triple("welcome", "INFORMATION", "announcement"),
                Triple("general", "TEXT CHANNELS", "text"),
                Triple("Voice Lounge", "VOICE CHANNELS", "voice"),
            )
            else -> listOf(
                Triple("welcome", "INFORMATION", "announcement"),
                Triple("general", "TEXT CHANNELS", "text"),
                Triple("memes-and-media", "TEXT CHANNELS", "text"),
                Triple("community-forum", "TEXT CHANNELS", "forum"),
                Triple("General Voice", "VOICE CHANNELS", "voice"),
                Triple("Chill Radio", "VOICE CHANNELS", "voice"),
            )
        }
        val cleanExtra = extraChannelName.trim().lowercase(Locale.US)
            .replace(Regex("\\s+"), "-")
            .replace(Regex("[^a-z0-9\\-_]"), "")
            .take(48)
        val channelSpecs = if (cleanExtra.isNotBlank() && baseSpecs.none { it.first.equals(cleanExtra, ignoreCase = true) }) {
            val cat = if (extraChannelType == "voice") "VOICE CHANNELS" else "TEXT CHANNELS"
            val spec = Triple(if (extraChannelType == "voice") extraChannelName.trim().take(48) else cleanExtra, cat, extraChannelType)
            listOf(baseSpecs.first(), spec) + baseSpecs.drop(1)
        } else {
            baseSpecs
        }
        val safeIconUrl = iconUrl.trim().take(500)

        return try {
            val channelRefs = channelSpecs.map { serverRef.collection("channels").document() }
            val channelIds = channelRefs.map { it.id }

            // Create server first so isServerOwner(serverId) passes for subcollections
            serverRef.set(
                mapOf(
                    "name" to safeName,
                    "description" to description.trim().take(300),
                    "iconPreset" to iconPreset.take(40),
                    "iconUrl" to safeIconUrl,
                    "bannerColor" to bannerColor.take(16).ifBlank { "#5865F2" },
                    "ownerId" to uid,
                    "inviteCode" to inviteCode,
                    "memberUids" to listOf(uid),
                    "channelIds" to channelIds,
                    "discoverable" to discoverable,
                    "region" to "US West",
                    "verificationLevel" to "Medium",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val batch = db.batch()
            // Invite lookup
            batch.set(
                db.collection("invites").document(inviteCode),
                mapOf(
                    "serverId" to serverId,
                    "serverName" to safeName,
                    "iconPreset" to iconPreset.take(40),
                    "ownerId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            // Owner member doc
            batch.set(
                serverRef.collection("members").document(uid),
                mapOf(
                    "serverId" to serverId,
                    "userId" to uid,
                    "displayName" to profile.displayName.take(60),
                    "handle" to profile.handle.take(40),
                    "avatarUrl" to profile.avatarUrl.take(500),
                    "status" to profile.status.ifBlank { "online" },
                    "customStatus" to profile.customStatus.take(120),
                    "roleName" to "Owner",
                    "roleColor" to "#F0B232",
                    "roleLevel" to 100L,
                    "nickname" to "",
                    "memberUids" to listOf(uid),
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            // Default roles
            listOf(
                Triple("Owner", "#F0B232", 100L),
                Triple("Admin", "#F23F43", 80L),
                Triple("Moderator", "#23A55A", 50L),
                Triple("Member", "#B5BAC1", 10L),
            ).forEach { (rName, rColor, rLevel) ->
                batch.set(
                    serverRef.collection("roles").document(),
                    mapOf(
                        "serverId" to serverId,
                        "name" to rName,
                        "colorHex" to rColor,
                        "level" to rLevel,
                        "canManageChannels" to (rLevel >= 80L),
                        "canManageMessages" to (rLevel >= 50L),
                        "canKickMembers" to (rLevel >= 80L),
                        "canMentionEveryone" to (rLevel >= 50L),
                        "memberUids" to listOf(uid),
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            // Channels
            channelSpecs.forEachIndexed { idx, (chName, chCat, chType) ->
                val chRef = channelRefs[idx]
                val topic = when (chType) {
                    "voice" -> "Tap to join voice chat with live mic level detection"
                    "announcement" -> "Server updates and announcements"
                    "forum" -> "Start topic threads and discussions"
                    else -> "Welcome to #$chName — markdown, /poll, threads & reactions enabled!"
                }
                batch.set(
                    chRef,
                    mapOf(
                        "serverId" to serverId,
                        "name" to chName,
                        "topic" to topic,
                        "category" to chCat,
                        "type" to chType,
                        "position" to idx.toLong(),
                        "slowmodeSeconds" to 0L,
                        "nsfw" to false,
                        "memberUids" to listOf(uid),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                // Welcome message in first text/announcement channel
                if (idx == 1) {
                    batch.set(
                        chRef.collection("messages").document(),
                        mapOf(
                            "serverId" to serverId,
                            "channelId" to chRef.id,
                            "authorId" to uid,
                            "authorName" to profile.displayName.take(80),
                            "authorAvatar" to profile.avatarUrl.take(500),
                            "authorRoleColor" to "#F0B232",
                            "authorRoleName" to "Owner",
                            "content" to "Welcome to **$safeName**! Try `/poll`, `||spoilers||`, `` `inline code` ``, threads, reactions, or invite friends with code **`$inviteCode`**.",
                            "type" to "system",
                            "replyToId" to "",
                            "replyToAuthor" to "",
                            "replyToPreview" to "",
                            "pinned" to true,
                            "edited" to false,
                            "threadId" to "",
                            "threadCount" to 0L,
                            "attachmentName" to "",
                            "attachmentType" to "",
                            "attachmentSize" to "",
                            "attachmentUrl" to "",
                            "pollQuestion" to "",
                            "pollOptions" to emptyList<String>(),
                            "pollVotes" to emptyMap<String, List<String>>(),
                            "reactions" to mapOf("👋" to listOf(uid), "🔥" to listOf(uid)),
                            "memberUids" to listOf(uid),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            // Audit log
            batch.set(
                serverRef.collection("auditLogs").document(),
                mapOf(
                    "serverId" to serverId,
                    "actorId" to uid,
                    "actorName" to profile.displayName.take(80),
                    "action" to "SERVER_CREATED",
                    "target" to safeName,
                    "memberUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()

            Result.success(
                Server(
                    id = serverId,
                    name = safeName,
                    description = description.trim().take(300),
                    iconPreset = iconPreset,
                    iconUrl = safeIconUrl,
                    bannerColor = bannerColor,
                    ownerId = uid,
                    inviteCode = inviteCode,
                    memberUids = listOf(uid),
                    channelIds = channelIds,
                    discoverable = discoverable,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, serverRef.path)
            Result.failure(e)
        }
    }

    suspend fun joinServerByInvite(profile: UserProfile, rawCode: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val code = rawCode.trim().uppercase(Locale.US).replace(Regex("[^A-Z0-9\\-]"), "")
        if (code.length < 4) return Result.failure(IllegalArgumentException("Enter a valid invite code"))
        return try {
            val inviteSnap = db.collection("invites").document(code).get().await()
            if (!inviteSnap.exists()) return Result.failure(IllegalArgumentException("Invite code not found"))
            val serverId = inviteSnap.getString("serverId") ?: return Result.failure(IllegalArgumentException("Invalid invite"))
            joinServer(profile, serverId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "invites/$code")
            Result.failure(e)
        }
    }

    suspend fun joinServer(profile: UserProfile, serverId: String): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val serverRef = db.collection("servers").document(serverId)
            val snap = serverRef.get().await()
            val server = snap.toObject(Server::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("Server not found"))
            if (uid in server.memberUids) return Result.success(serverId)

            val newMembers = (server.memberUids + uid).distinct().take(50)
            serverRef.update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val batch = db.batch()
            server.channelIds.forEach { chId ->
                batch.update(
                    serverRef.collection("channels").document(chId),
                    mapOf(
                        "memberUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.set(
                serverRef.collection("members").document(uid),
                mapOf(
                    "serverId" to serverId,
                    "userId" to uid,
                    "displayName" to profile.displayName.take(60),
                    "handle" to profile.handle.take(40),
                    "avatarUrl" to profile.avatarUrl.take(500),
                    "status" to profile.status.ifBlank { "online" },
                    "customStatus" to profile.customStatus.take(120),
                    "roleName" to "Member",
                    "roleColor" to "#B5BAC1",
                    "roleLevel" to 10L,
                    "nickname" to "",
                    "memberUids" to newMembers,
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                serverRef.collection("auditLogs").document(),
                mapOf(
                    "serverId" to serverId,
                    "actorId" to uid,
                    "actorName" to profile.displayName.take(80),
                    "action" to "MEMBER_JOINED",
                    "target" to profile.displayName.take(80),
                    "memberUids" to newMembers,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(serverId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "servers/$serverId")
            Result.failure(e)
        }
    }

    suspend fun leaveServer(server: Server): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (server.ownerId == uid) return Result.failure(IllegalArgumentException("Owners must delete the server instead of leaving"))
        return try {
            val serverRef = db.collection("servers").document(server.id)
            val batch = db.batch()
            batch.update(
                serverRef,
                mapOf(
                    "memberUids" to FieldValue.arrayRemove(uid),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            server.channelIds.forEach { chId ->
                batch.update(
                    serverRef.collection("channels").document(chId),
                    mapOf(
                        "memberUids" to FieldValue.arrayRemove(uid),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.delete(serverRef.collection("members").document(uid))
            batch.delete(serverRef.collection("voiceState").document(uid))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "servers/${server.id}")
            Result.failure(e)
        }
    }

    suspend fun updateServerSettings(
        server: Server,
        name: String,
        description: String,
        iconPreset: String,
        bannerColor: String,
        discoverable: Boolean,
        region: String,
        verificationLevel: String,
    ): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        db.collection("servers").document(server.id).update(
            mapOf(
                "name" to name.trim().take(64).ifBlank { server.name },
                "description" to description.trim().take(300),
                "iconPreset" to iconPreset.take(40),
                "bannerColor" to bannerColor.take(16).ifBlank { "#5865F2" },
                "discoverable" to discoverable,
                "region" to region.take(40),
                "verificationLevel" to verificationLevel.take(32),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        logAudit(server, uid, "Server Owner", "SERVER_UPDATED", name.trim().take(64))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "servers/${server.id}")
        Result.failure(e)
    }

    suspend fun deleteServer(serverId: String): Result<Unit> = try {
        db.collection("servers").document(serverId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "servers/$serverId")
        Result.failure(e)
    }

    suspend fun createChannel(
        server: Server,
        actorName: String,
        name: String,
        topic: String,
        category: String,
        type: String,
        position: Long,
        slowmodeSeconds: Long = 0L,
        nsfw: Boolean = false,
    ): Result<Channel> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanName = if (type == "voice") {
            name.trim().take(64).ifBlank { "New Voice" }
        } else {
            name.trim().lowercase(Locale.US).replace(Regex("\\s+"), "-").replace(Regex("[^a-z0-9\\-_]"), "").take(64).ifBlank { "new-channel" }
        }
        val chRef = db.collection("servers").document(server.id).collection("channels").document()
        return try {
            val batch = db.batch()
            batch.set(
                chRef,
                mapOf(
                    "serverId" to server.id,
                    "name" to cleanName,
                    "topic" to topic.trim().take(300),
                    "category" to category.trim().uppercase(Locale.US).take(48).ifBlank { "TEXT CHANNELS" },
                    "type" to type.take(20),
                    "position" to position,
                    "slowmodeSeconds" to slowmodeSeconds.coerceIn(0L, 21600L),
                    "nsfw" to nsfw,
                    "memberUids" to server.memberUids.take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("servers").document(server.id),
                mapOf(
                    "channelIds" to FieldValue.arrayUnion(chRef.id),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            logAudit(server, uid, actorName, "CHANNEL_CREATED", "#$cleanName")
            Result.success(
                Channel(
                    id = chRef.id,
                    serverId = server.id,
                    name = cleanName,
                    topic = topic.trim(),
                    category = category.trim().uppercase(Locale.US).ifBlank { "TEXT CHANNELS" },
                    type = type,
                    position = position,
                    slowmodeSeconds = slowmodeSeconds,
                    nsfw = nsfw,
                    memberUids = server.memberUids,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, chRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteChannel(server: Server, channel: Channel, actorName: String): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        val batch = db.batch()
        batch.delete(db.collection("servers").document(server.id).collection("channels").document(channel.id))
        batch.update(
            db.collection("servers").document(server.id),
            mapOf("channelIds" to FieldValue.arrayRemove(channel.id), "updatedAt" to FieldValue.serverTimestamp())
        )
        batch.commit().await()
        logAudit(server, uid, actorName, "CHANNEL_DELETED", "#${channel.name}")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "servers/${server.id}/channels/${channel.id}")
        Result.failure(e)
    }

    suspend fun sendMessage(
        server: Server,
        channel: Channel,
        sender: UserProfile,
        member: ServerMember?,
        content: String,
        replyTo: ChatMessage? = null,
        threadId: String = "",
        attachmentName: String = "",
        attachmentType: String = "",
        attachmentSize: String = "",
        attachmentUrl: String = "",
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList(),
        messageTypeOverride: String? = null,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val trimmed = content.trim().take(4000)
        if (trimmed.isBlank() && attachmentName.isBlank() && pollQuestion.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        val type = messageTypeOverride ?: when {
            pollQuestion.isNotBlank() -> "poll"
            attachmentName.isNotBlank() -> "attachment"
            replyTo != null -> "reply"
            else -> "default"
        }
        val msgRef = db.collection("servers").document(server.id)
            .collection("channels").document(channel.id)
            .collection("messages").document()
        return try {
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "serverId" to server.id,
                    "channelId" to channel.id,
                    "authorId" to uid,
                    "authorName" to (member?.nickname?.ifBlank { sender.displayName } ?: sender.displayName).take(80),
                    "authorAvatar" to sender.avatarUrl.take(500),
                    "authorRoleColor" to (member?.roleColor ?: "#F2F3F5").take(16),
                    "authorRoleName" to (member?.roleName ?: "Member").take(40),
                    "content" to trimmed,
                    "type" to type,
                    "replyToId" to (replyTo?.id ?: ""),
                    "replyToAuthor" to (replyTo?.authorName?.take(80) ?: ""),
                    "replyToPreview" to (replyTo?.content?.take(200) ?: ""),
                    "pinned" to false,
                    "edited" to false,
                    "threadId" to threadId.take(128),
                    "threadCount" to 0L,
                    "attachmentName" to attachmentName.take(160),
                    "attachmentType" to attachmentType.take(80),
                    "attachmentSize" to attachmentSize.take(40),
                    "attachmentUrl" to attachmentUrl.take(600),
                    "pollQuestion" to pollQuestion.take(200),
                    "pollOptions" to pollOptions.take(6),
                    "pollVotes" to emptyMap<String, List<String>>(),
                    "reactions" to emptyMap<String, List<String>>(),
                    "memberUids" to server.memberUids.take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (threadId.isNotBlank()) {
                val parentRef = db.collection("servers").document(server.id)
                    .collection("channels").document(channel.id)
                    .collection("messages").document(threadId)
                batch.update(
                    parentRef,
                    mapOf(
                        "threadCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            if (replyTo != null && replyTo.authorId != uid) {
                runCatching {
                    db.collection("users").document(replyTo.authorId).collection("notifications").document().set(
                        mapOf(
                            "userId" to replyTo.authorId,
                            "type" to "reply",
                            "title" to "Reply in #${channel.name}",
                            "body" to "${sender.displayName}: ${trimmed.take(120)}",
                            "serverId" to server.id,
                            "channelId" to channel.id,
                            "senderId" to uid,
                            "senderName" to sender.displayName.take(80),
                            "senderAvatar" to sender.avatarUrl.take(500),
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun editMessage(serverId: String, channelId: String, messageId: String, newContent: String): Result<Unit> {
        val trimmed = newContent.trim().take(4000)
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        return try {
            db.collection("servers").document(serverId)
                .collection("channels").document(channelId)
                .collection("messages").document(messageId)
                .update(mapOf("content" to trimmed, "edited" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "servers/$serverId/channels/$channelId/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(serverId: String, channelId: String, messageId: String): Result<Unit> = try {
        db.collection("servers").document(serverId)
            .collection("channels").document(channelId)
            .collection("messages").document(messageId)
            .delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "servers/$serverId/channels/$channelId/messages/$messageId")
        Result.failure(e)
    }

    suspend fun togglePinMessage(serverId: String, channelId: String, message: ChatMessage): Result<Unit> = try {
        db.collection("servers").document(serverId)
            .collection("channels").document(channelId)
            .collection("messages").document(message.id)
            .update(mapOf("pinned" to !message.pinned, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "servers/$serverId/channels/$channelId/messages/${message.id}")
        Result.failure(e)
    }

    suspend fun toggleReaction(serverId: String, channelId: String, message: ChatMessage, emoji: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val updated = message.reactions.toMutableMap()
            val list = updated[emoji]?.toMutableList() ?: mutableListOf()
            if (uid in list) list.remove(uid) else list.add(uid)
            if (list.isEmpty()) updated.remove(emoji) else updated[emoji] = list
            db.collection("servers").document(serverId)
                .collection("channels").document(channelId)
                .collection("messages").document(message.id)
                .update(mapOf("reactions" to updated, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "servers/$serverId/channels/$channelId/messages/${message.id}")
            Result.failure(e)
        }
    }

    suspend fun votePoll(serverId: String, channelId: String, message: ChatMessage, optionIndex: Int): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val updated = message.pollVotes.mapValues { it.value.toMutableList() }.toMutableMap()
            // Single choice: remove previous vote from other options
            updated.values.forEach { it.remove(uid) }
            val key = optionIndex.toString()
            val targetList = updated[key] ?: mutableListOf()
            targetList.add(uid)
            updated[key] = targetList
            val cleanMap = updated.filterValues { it.isNotEmpty() }
            db.collection("servers").document(serverId)
                .collection("channels").document(channelId)
                .collection("messages").document(message.id)
                .update(mapOf("pollVotes" to cleanMap, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "servers/$serverId/channels/$channelId/messages/${message.id}")
            Result.failure(e)
        }
    }

    suspend fun createRole(
        server: Server,
        actorName: String,
        name: String,
        colorHex: String,
        level: Long,
        canManageChannels: Boolean,
        canManageMessages: Boolean,
        canKickMembers: Boolean,
        canMentionEveryone: Boolean,
    ): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        db.collection("servers").document(server.id).collection("roles").document().set(
            mapOf(
                "serverId" to server.id,
                "name" to name.trim().take(40).ifBlank { "Role" },
                "colorHex" to colorHex.take(16).ifBlank { "#5865F2" },
                "level" to level.coerceIn(1L, 99L),
                "canManageChannels" to canManageChannels,
                "canManageMessages" to canManageMessages,
                "canKickMembers" to canKickMembers,
                "canMentionEveryone" to canMentionEveryone,
                "memberUids" to server.memberUids.take(50),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        logAudit(server, uid, actorName, "ROLE_CREATED", name.trim().take(40))
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "servers/${server.id}/roles")
        Result.failure(e)
    }

    suspend fun deleteRole(server: Server, role: ServerRole, actorName: String): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        db.collection("servers").document(server.id).collection("roles").document(role.id).delete().await()
        logAudit(server, uid, actorName, "ROLE_DELETED", role.name)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "servers/${server.id}/roles/${role.id}")
        Result.failure(e)
    }

    suspend fun assignRoleToMember(server: Server, memberId: String, role: ServerRole, actorName: String): Result<Unit> = try {
        val uid = auth.currentUser?.uid ?: error("Not signed in")
        db.collection("servers").document(server.id).collection("members").document(memberId).update(
            mapOf(
                "roleName" to role.name,
                "roleColor" to role.colorHex,
                "roleLevel" to role.level,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
        ).await()
        logAudit(server, uid, actorName, "ROLE_ASSIGNED", "${role.name} -> $memberId")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "servers/${server.id}/members/$memberId")
        Result.failure(e)
    }

    suspend fun joinVoiceChannel(server: Server, channel: Channel, profile: UserProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("servers").document(server.id).collection("voiceState").document(uid).set(
                mapOf(
                    "serverId" to server.id,
                    "channelId" to channel.id,
                    "userId" to uid,
                    "displayName" to profile.displayName.take(60),
                    "avatarUrl" to profile.avatarUrl.take(500),
                    "muted" to false,
                    "deafened" to false,
                    "speaking" to false,
                    "videoOn" to false,
                    "screenSharing" to false,
                    "soundEmoji" to "",
                    "memberUids" to server.memberUids.take(50),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "servers/${server.id}/voiceState/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateVoiceState(
        serverId: String,
        muted: Boolean? = null,
        deafened: Boolean? = null,
        speaking: Boolean? = null,
        videoOn: Boolean? = null,
        screenSharing: Boolean? = null,
        soundEmoji: String? = null,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
        if (muted != null) updates["muted"] = muted
        if (deafened != null) updates["deafened"] = deafened
        if (speaking != null) updates["speaking"] = speaking
        if (videoOn != null) updates["videoOn"] = videoOn
        if (screenSharing != null) updates["screenSharing"] = screenSharing
        if (soundEmoji != null) updates["soundEmoji"] = soundEmoji.take(16)
        return try {
            db.collection("servers").document(serverId).collection("voiceState").document(uid)
                .update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "servers/$serverId/voiceState/$uid")
            Result.failure(e)
        }
    }

    suspend fun leaveVoiceChannel(serverId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            db.collection("servers").document(serverId).collection("voiceState").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "servers/$serverId/voiceState/$uid")
            Result.failure(e)
        }
    }

    private suspend fun logAudit(server: Server, actorId: String, actorName: String, action: String, target: String) {
        runCatching {
            db.collection("servers").document(server.id).collection("auditLogs").document().set(
                mapOf(
                    "serverId" to server.id,
                    "actorId" to actorId,
                    "actorName" to actorName.take(80),
                    "action" to action.take(80),
                    "target" to target.take(160),
                    "memberUids" to server.memberUids.take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString {
            repeat(6) { append(chars[Random.nextInt(chars.length)]) }
        }
    }
}
