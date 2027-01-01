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
import kotlin.math.abs

class SocialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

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

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeDirectory(): Flow<List<DirectoryEntry>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("directory")
                .whereNotEqualTo("userId", "")
                .limit(50)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName.lowercase() }
                }
                .catch { error ->
                    safeHandleStreamError(error, uid, OperationType.LIST, "directory")
                    throw error
                }
        )
    }

    fun observeFriends(userId: String): Flow<List<FriendRelation>> = flow {
        val path = "users/$userId/friends"
        emitAll(
            db.collection("users").document(userId).collection("friends")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendRelation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName.lowercase() }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeDirectMessages(userId: String): Flow<List<DirectMessage>> = flow {
        emitAll(
            db.collection("directMessages")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DirectMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending {
                            (it.lastMessageAt ?: it.updatedAt ?: it.createdAt)?.toDate()?.time ?: 0L
                        }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, "directMessages")
                    throw error
                }
        )
    }

    fun observeDmMessages(dmId: String, userId: String): Flow<List<DmMessage>> = flow {
        val path = "directMessages/$dmId/messages"
        emitAll(
            db.collection("directMessages").document(dmId).collection("messages")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    safeHandleStreamError(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(): Result<UserProfile> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val dirRef = db.collection("directory").document(uid)
            val existingSnap = userRef.get().await()
            if (existingSnap.exists()) {
                val profile = existingSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                if (profile != null) {
                    val dirSnap = dirRef.get().await()
                    if (!dirSnap.exists()) {
                        val handle = profile.handle.ifBlank { deriveHandle(profile.displayName) }
                        val disc = profile.discriminator.ifBlank { deriveDiscriminator(uid) }
                        dirRef.set(
                            mapOf(
                                "userId" to uid,
                                "displayName" to profile.displayName.take(60),
                                "handle" to handle.take(40),
                                "discriminator" to disc,
                                "friendCode" to "$handle#$disc".take(50),
                                "bio" to profile.bio.take(400),
                                "pronouns" to profile.pronouns.take(40),
                                "customStatus" to profile.customStatus.take(120),
                                "customStatusEmoji" to profile.customStatusEmoji.take(16),
                                "status" to profile.status.ifBlank { "online" },
                                "avatarUrl" to profile.avatarUrl.take(500),
                                "bannerColor" to profile.bannerColor.ifBlank { "#5865F2" },
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        ).await()
                    }
                    return Result.success(profile)
                }
            }

            val displayName = (user.displayName?.trim().takeUnless { it.isNullOrBlank() }
                ?: user.email?.substringBefore("@")?.takeUnless { it.isNullOrBlank() }
                ?: "Concord User").take(60)
            val handle = deriveHandle(displayName)
            val disc = deriveDiscriminator(uid)
            val avatarUrl = user.photoUrl?.toString().orEmpty().take(500)
            val email = user.email.orEmpty().take(254)
            val friendCode = "$handle#$disc".take(50)

            val batch = db.batch()
            batch.set(
                userRef,
                mapOf(
                    "userId" to uid,
                    "email" to email,
                    "displayName" to displayName,
                    "handle" to handle,
                    "discriminator" to disc,
                    "bio" to "Hey there! I'm using Concord.",
                    "pronouns" to "",
                    "customStatus" to "",
                    "customStatusEmoji" to "",
                    "status" to "online",
                    "avatarUrl" to avatarUrl,
                    "bannerColor" to "#5865F2",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                dirRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "handle" to handle,
                    "discriminator" to disc,
                    "friendCode" to friendCode,
                    "bio" to "Hey there! I'm using Concord.",
                    "pronouns" to "",
                    "customStatus" to "",
                    "customStatusEmoji" to "",
                    "status" to "online",
                    "avatarUrl" to avatarUrl,
                    "bannerColor" to "#5865F2",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()

            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    email = email,
                    displayName = displayName,
                    handle = handle,
                    discriminator = disc,
                    bio = "Hey there! I'm using Concord.",
                    status = "online",
                    avatarUrl = avatarUrl,
                    bannerColor = "#5865F2",
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        handle: String,
        bio: String,
        pronouns: String,
        customStatus: String,
        customStatusEmoji: String,
        status: String,
        bannerColor: String,
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeName = displayName.trim().take(60).ifBlank { "Concord User" }
        val safeHandle = deriveHandle(handle.ifBlank { safeName })
        val safeStatus = if (status in listOf("online", "idle", "dnd", "invisible")) status else "online"
        val disc = deriveDiscriminator(uid)
        val friendCode = "$safeHandle#$disc".take(50)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to safeName,
                    "handle" to safeHandle,
                    "bio" to bio.trim().take(400),
                    "pronouns" to pronouns.trim().take(40),
                    "customStatus" to customStatus.trim().take(120),
                    "customStatusEmoji" to customStatusEmoji.trim().take(16),
                    "status" to safeStatus,
                    "bannerColor" to bannerColor.take(16).ifBlank { "#5865F2" },
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("directory").document(uid),
                mapOf(
                    "displayName" to safeName,
                    "handle" to safeHandle,
                    "friendCode" to friendCode,
                    "bio" to bio.trim().take(400),
                    "pronouns" to pronouns.trim().take(40),
                    "customStatus" to customStatus.trim().take(120),
                    "customStatusEmoji" to customStatusEmoji.trim().take(16),
                    "status" to safeStatus,
                    "bannerColor" to bannerColor.take(16).ifBlank { "#5865F2" },
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updatePresence(status: String, customStatus: String? = null, customEmoji: String? = null): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeStatus = if (status in listOf("online", "idle", "dnd", "invisible")) status else "online"
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to safeStatus,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (customStatus != null) updates["customStatus"] = customStatus.trim().take(120)
            if (customEmoji != null) updates["customStatusEmoji"] = customEmoji.trim().take(16)
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), updates)
            batch.update(db.collection("directory").document(uid), updates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(sender: UserProfile, target: DirectoryEntry): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (target.userId == uid) return Result.failure(IllegalArgumentException("You can't add yourself"))
        return try {
            val batch = db.batch()
            batch.set(
                db.collection("users").document(uid).collection("friends").document(target.userId),
                mapOf(
                    "friendId" to target.userId,
                    "displayName" to target.displayName.take(60),
                    "handle" to target.handle.take(40),
                    "avatarUrl" to target.avatarUrl.take(500),
                    "status" to "pending_out",
                    "note" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("users").document(target.userId).collection("friends").document(uid),
                mapOf(
                    "friendId" to uid,
                    "displayName" to sender.displayName.take(60),
                    "handle" to sender.handle.take(40),
                    "avatarUrl" to sender.avatarUrl.take(500),
                    "status" to "pending_in",
                    "note" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            val notifRef = db.collection("users").document(target.userId).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to target.userId,
                    "type" to "friend_request",
                    "title" to "New Friend Request",
                    "body" to "${sender.displayName} sent you a friend request.",
                    "serverId" to "",
                    "channelId" to "",
                    "senderId" to uid,
                    "senderName" to sender.displayName.take(80),
                    "senderAvatar" to sender.avatarUrl.take(500),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/friends/${target.userId}")
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(friendId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid).collection("friends").document(friendId),
                mapOf("status" to "accepted", "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.update(
                db.collection("users").document(friendId).collection("friends").document(uid),
                mapOf("status" to "accepted", "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/friends/$friendId")
            Result.failure(e)
        }
    }

    suspend fun blockFriend(target: DirectoryEntry): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).collection("friends").document(target.userId)
                .set(
                    mapOf(
                        "friendId" to target.userId,
                        "displayName" to target.displayName.take(60),
                        "handle" to target.handle.take(40),
                        "avatarUrl" to target.avatarUrl.take(500),
                        "status" to "blocked",
                        "note" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/friends/${target.userId}")
            Result.failure(e)
        }
    }

    suspend fun removeFriend(friendId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).collection("friends").document(friendId).delete().await()
            runCatching {
                db.collection("users").document(friendId).collection("friends").document(uid).delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$uid/friends/$friendId")
            Result.failure(e)
        }
    }

    suspend fun updateFriendNote(friendId: String, note: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).collection("friends").document(friendId)
                .update(mapOf("note" to note.trim().take(250), "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/friends/$friendId")
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update("read", true)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications/$notifId")
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(ids: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (ids.isEmpty()) return Result.success(Unit)
        return try {
            val batch = db.batch()
            ids.take(400).forEach { id ->
                batch.update(
                    db.collection("users").document(uid).collection("notifications").document(id),
                    "read",
                    true,
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/notifications")
            Result.failure(e)
        }
    }

    suspend fun openOrCreateDm(
        self: UserProfile,
        otherUsers: List<DirectoryEntry>,
        groupName: String = "",
    ): Result<DirectMessage> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (otherUsers.isEmpty()) return Result.failure(IllegalArgumentException("Select at least one participant"))
        val isGroup = otherUsers.size > 1
        val participantUids = (listOf(uid) + otherUsers.map { it.userId }).distinct().take(20)
        val sortedKey = if (!isGroup) participantUids.sorted().joinToString("_") else ""
        val dmRef = if (sortedKey.isNotEmpty() && sortedKey.length <= 120) {
            db.collection("directMessages").document("dm_$sortedKey")
        } else {
            db.collection("directMessages").document()
        }
        return try {
            val existing = dmRef.get().await()
            if (existing.exists()) {
                val found = existing.toObject(
                    DirectMessage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                if (found != null) return Result.success(found)
            }
            val names = mutableMapOf(uid to self.displayName.take(60))
            val avatars = mutableMapOf(uid to self.avatarUrl.take(500))
            otherUsers.forEach {
                names[it.userId] = it.displayName.take(60)
                avatars[it.userId] = it.avatarUrl.take(500)
            }
            val resolvedName = if (groupName.isNotBlank()) {
                groupName.trim().take(80)
            } else if (isGroup) {
                otherUsers.joinToString(", ") { it.displayName }.take(80)
            } else {
                otherUsers.first().displayName.take(80)
            }
            dmRef.set(
                mapOf(
                    "name" to resolvedName,
                    "groupChat" to isGroup,
                    "participantUids" to participantUids,
                    "participantNames" to names,
                    "participantAvatars" to avatars,
                    "lastMessage" to "",
                    "lastSenderName" to "",
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(
                DirectMessage(
                    id = dmRef.id,
                    name = resolvedName,
                    groupChat = isGroup,
                    participantUids = participantUids,
                    participantNames = names,
                    participantAvatars = avatars,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, dmRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendDmMessage(
        dm: DirectMessage,
        sender: UserProfile,
        content: String,
        replyTo: DmMessage? = null,
        attachmentName: String = "",
        attachmentType: String = "",
        attachmentSize: String = "",
        attachmentUrl: String = "",
        pollQuestion: String = "",
        pollOptions: List<String> = emptyList(),
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val trimmed = content.trim().take(4000)
        if (trimmed.isBlank() && attachmentName.isBlank() && pollQuestion.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        val type = when {
            pollQuestion.isNotBlank() -> "poll"
            attachmentName.isNotBlank() -> "attachment"
            replyTo != null -> "reply"
            else -> "default"
        }
        val dmRef = db.collection("directMessages").document(dm.id)
        val msgRef = dmRef.collection("messages").document()
        return try {
            val preview = when {
                pollQuestion.isNotBlank() -> "Poll: $pollQuestion"
                attachmentName.isNotBlank() -> "Attachment: $attachmentName"
                else -> trimmed
            }.take(240)
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "dmId" to dm.id,
                    "authorId" to uid,
                    "authorName" to sender.displayName.take(80),
                    "authorAvatar" to sender.avatarUrl.take(500),
                    "content" to trimmed,
                    "type" to type,
                    "replyToId" to (replyTo?.id ?: ""),
                    "replyToAuthor" to (replyTo?.authorName?.take(80) ?: ""),
                    "replyToPreview" to (replyTo?.content?.take(200) ?: ""),
                    "edited" to false,
                    "pinned" to false,
                    "reactions" to emptyMap<String, List<String>>(),
                    "attachmentName" to attachmentName.take(160),
                    "attachmentType" to attachmentType.take(80),
                    "attachmentSize" to attachmentSize.take(40),
                    "attachmentUrl" to attachmentUrl.take(600),
                    "pollQuestion" to pollQuestion.take(200),
                    "pollOptions" to pollOptions.take(6),
                    "pollVotes" to emptyMap<String, List<String>>(),
                    "participantUids" to dm.participantUids.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                dmRef,
                mapOf(
                    "lastMessage" to preview,
                    "lastSenderName" to sender.displayName.take(80),
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleDmReaction(dmId: String, message: DmMessage, emoji: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val updated = message.reactions.toMutableMap()
            val list = updated[emoji]?.toMutableList() ?: mutableListOf()
            if (uid in list) list.remove(uid) else list.add(uid)
            if (list.isEmpty()) updated.remove(emoji) else updated[emoji] = list
            db.collection("directMessages").document(dmId).collection("messages").document(message.id)
                .update(mapOf("reactions" to updated, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "directMessages/$dmId/messages/${message.id}")
            Result.failure(e)
        }
    }

    suspend fun editDmMessage(dmId: String, messageId: String, newContent: String): Result<Unit> {
        val trimmed = newContent.trim().take(4000)
        if (trimmed.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        return try {
            db.collection("directMessages").document(dmId).collection("messages").document(messageId)
                .update(mapOf("content" to trimmed, "edited" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "directMessages/$dmId/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun deleteDmMessage(dmId: String, messageId: String): Result<Unit> = try {
        db.collection("directMessages").document(dmId).collection("messages").document(messageId)
            .delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "directMessages/$dmId/messages/$messageId")
        Result.failure(e)
    }

    companion object {
        fun deriveHandle(name: String): String {
            val cleaned = name.lowercase().replace(Regex("[^a-z0-9._]"), "")
            return cleaned.ifBlank { "user" }.take(28)
        }

        fun deriveDiscriminator(uid: String): String {
            val num = abs(uid.hashCode()) % 9999
            return num.toString().padStart(4, '0')
        }
    }
}
