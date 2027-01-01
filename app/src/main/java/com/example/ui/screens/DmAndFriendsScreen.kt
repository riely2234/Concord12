package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DirectMessage
import com.example.data.DirectoryEntry
import com.example.data.DmMessage
import com.example.data.FriendRelation
import com.example.ui.components.DateDividerRow
import com.example.ui.components.EmojiPickerSheet
import com.example.ui.components.MessageComposer
import com.example.ui.components.PollCard
import com.example.ui.components.ReactionBar
import com.example.ui.components.RichMarkdownText
import com.example.ui.components.UserAvatar
import com.example.ui.components.avatarFallbackColor
import com.example.ui.components.formatDateDivider
import com.example.ui.components.formatDayKey
import com.example.ui.components.formatMessageTimestamp
import com.example.ui.components.formatShortAge
import com.example.ui.theme.LocalConcordColors

@Composable
fun DmAndFriendsSidebar(
    currentUserId: String,
    dms: List<DirectMessage>,
    friends: List<FriendRelation>,
    directory: List<DirectoryEntry>,
    selectedDmId: String?,
    initialShowFriends: Boolean = false,
    onSelectDm: (DirectMessage) -> Unit,
    onOpenDmWith: (DirectoryEntry) -> Unit,
    onCreateGroupDm: (List<DirectoryEntry>, String) -> Unit,
    onSendFriendRequest: (DirectoryEntry) -> Unit,
    onAcceptFriend: (String) -> Unit,
    onRemoveFriend: (String) -> Unit,
    onOpenDiscover: () -> Unit = {},
) {
    val colors = LocalConcordColors.current
    var showFriendsView by remember(initialShowFriends) { mutableStateOf(initialShowFriends) }
    var showSearchBar by remember { mutableStateOf(false) }
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var showGroupDmDialog by remember { mutableStateOf(false) }
    var friendsTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val otherUsers = remember(directory, currentUserId) {
        directory.filter { it.userId != currentUserId }
    }
    val pendingCount = remember(friends) { friends.count { it.status == "pending_in" } }
    val filteredDms = remember(dms, searchQuery, currentUserId) {
        if (searchQuery.isBlank()) dms
        else dms.filter { dm ->
            val title = dm.name.ifBlank {
                dm.participantNames.entries.firstOrNull { it.key != currentUserId }?.value.orEmpty()
            }
            title.contains(searchQuery, ignoreCase = true) || dm.lastMessage.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.sidebarBackground),
    ) {
        // Bold Discord Mobile Title ("Messages" / "Friends")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 14.dp, top = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (showFriendsView) "Friends" else "Messages",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
            )
            if (showFriendsView) {
                Surface(
                    color = colors.inputBackground,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable { showFriendsView = false },
                ) {
                    Text(
                        text = "Messages",
                        color = colors.textPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // Authentic Screenshot 2 Action Row: Search | Requests | Add Friends pill | Blurple +
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Search Square-Pill Button
            Surface(
                color = if (showSearchBar) colors.elevatedSurface else colors.cardBackground,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .border(0.5.dp, colors.divider, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showSearchBar = !showSearchBar },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search conversations",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Requests / Friends Inbox Button
            Box {
                Surface(
                    color = if (showFriendsView) colors.elevatedSurface else colors.cardBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .border(0.5.dp, colors.divider, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showFriendsView = !showFriendsView
                            if (showFriendsView && pendingCount > 0) friendsTab = 1
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = "Friend requests",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                if (pendingCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors.dnd)
                            .border(1.5.dp, colors.sidebarBackground, CircleShape),
                    )
                }
            }

            // Wide Add Friends Pill Button
            Surface(
                color = colors.cardBackground,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { showAddFriendDialog = true }
                    .testTag("add_friend_button"),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(17.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Add Friends",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Signature Blurple '+' New Message / Group DM Button
            Surface(
                color = colors.brand,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showGroupDmDialog = true }
                    .testTag("new_group_dm_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New message",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Expandable Live Search Bar
        AnimatedVisibility(visible = showSearchBar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 10.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.railBackground)
                    .border(0.5.dp, colors.divider, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            "Find or start a conversation",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = colors.textMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (!showFriendsView) {
            // Horizontal Active / Playing Now Rich Cards matching Screenshot 2
            if (otherUsers.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    items(otherUsers.take(10), key = { it.userId }) { u ->
                        ActiveContactCard(
                            user = u,
                            onClick = { onOpenDmWith(u) },
                        )
                    }
                }
            } else {
                // Clean subtle onboarding card when user has no friends yet
                Surface(
                    color = colors.cardBackground,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 12.dp)
                        .border(0.5.dp, colors.divider, RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenDiscover),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(colors.brand, Color(0xFF9B59B6))
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Group, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Explore communities",
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                            )
                            Text(
                                text = "Join servers only when you choose",
                                color = colors.textMuted,
                                fontSize = 12.5.sp,
                            )
                        }
                    }
                }
            }

            if (filteredDms.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp)
                        .padding(bottom = 96.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(colors.cardBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("No messages yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Tap Add Friends or the + button to start a conversation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 104.dp),
                ) {
                    items(filteredDms, key = { it.id }) { dm ->
                        val title = dm.name.ifBlank {
                            dm.participantNames.entries.firstOrNull { it.key != currentUserId }?.value ?: "Direct Message"
                        }
                        val avatar = dm.participantAvatars.entries.firstOrNull { it.key != currentUserId }?.value.orEmpty()
                        val selected = dm.id == selectedDmId
                        val peerId = dm.participantUids.firstOrNull { it != currentUserId }
                        val peer = remember(directory, peerId) { directory.firstOrNull { it.userId == peerId } }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) colors.cardBackground else Color.Transparent)
                                .clickable { onSelectDm(dm) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatar(
                                name = title,
                                avatarUrl = avatar,
                                size = 46.dp,
                                status = peer?.status ?: "online",
                                cutoutColor = if (selected) colors.cardBackground else colors.sidebarBackground,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = title,
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (dm.groupChat) {
                                            Spacer(Modifier.width(6.dp))
                                            DmTagChip(label = "GRP ${dm.participantUids.size}")
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = formatShortAge(dm.lastMessageAt ?: dm.updatedAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted,
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                val preview = when {
                                    dm.lastMessage.isNotBlank() && dm.lastSenderName.isNotBlank() ->
                                        if (dm.groupChat) "${dm.lastSenderName}: ${dm.lastMessage}" else dm.lastMessage
                                    peer?.customStatus?.isNotBlank() == true -> peer.customStatus
                                    dm.groupChat -> "${dm.participantUids.size} members"
                                    else -> "Say hello!"
                                }
                                Text(
                                    text = preview,
                                    color = if (dm.lastMessage.isBlank() && peer?.status == "online") colors.online else colors.textMuted,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val tabLabels = listOf("All", "Pending", "Blocked")
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    val active = friendsTab == idx
                    Surface(
                        color = if (active) colors.brand else colors.cardBackground,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable { friendsTab = idx },
                    ) {
                        Text(
                            text = if (idx == 1 && pendingCount > 0) "$label ($pendingCount)" else label,
                            color = if (active) Color.White else colors.textSecondary,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }
            HorizontalDivider(color = colors.divider, thickness = 0.5.dp, modifier = Modifier.padding(top = 6.dp))
            val filtered = when (friendsTab) {
                0 -> friends.filter { it.status == "accepted" }
                1 -> friends.filter { it.status == "pending_in" || it.status == "pending_out" }
                else -> friends.filter { it.status == "blocked" }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Text(
                            "Nothing here yet. Tap Add Friends above to connect.",
                            color = colors.textMuted,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
                items(filtered, key = { it.friendId }) { f ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(
                            name = f.displayName,
                            avatarUrl = f.avatarUrl,
                            size = 42.dp,
                            status = if (f.status == "accepted") "online" else null,
                            cutoutColor = colors.sidebarBackground,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(f.displayName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(
                                when (f.status) {
                                    "pending_in" -> "Incoming Friend Request"
                                    "pending_out" -> "Outgoing Request"
                                    "blocked" -> "Blocked"
                                    else -> "@${f.handle}"
                                },
                                color = colors.textMuted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (f.status == "pending_in") {
                            IconButton(onClick = { onAcceptFriend(f.friendId) }) {
                                Icon(Icons.Rounded.Check, contentDescription = "Accept", tint = colors.online)
                            }
                        }
                        IconButton(onClick = { onRemoveFriend(f.friendId) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = colors.dnd)
                        }
                    }
                }
            }
        }
    }

    if (showAddFriendDialog) {
        var query by remember { mutableStateOf("") }
        val candidates = remember(directory, query, currentUserId) {
            directory.filter { it.userId != currentUserId }.filter {
                query.isBlank() ||
                    it.displayName.contains(query, ignoreCase = true) ||
                    it.friendCode.contains(query, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showAddFriendDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("Add Friend", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Search name or user#0001") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    candidates.take(8).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatar(name = entry.displayName, avatarUrl = entry.avatarUrl, size = 34.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.displayName, color = colors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text(entry.friendCode, color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = {
                                onSendFriendRequest(entry)
                                showAddFriendDialog = false
                            }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Send request", tint = colors.brand)
                            }
                        }
                    }
                    if (candidates.isEmpty()) {
                        Text("No other users found yet. Invite friends to sign in!", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddFriendDialog = false }) { Text("Done") }
            },
        )
    }

    if (showGroupDmDialog) {
        var groupName by remember { mutableStateOf("") }
        val selected = remember { mutableStateListOf<DirectoryEntry>() }
        val candidates = remember(directory, currentUserId) { directory.filter { it.userId != currentUserId } }
        AlertDialog(
            onDismissRequest = { showGroupDmDialog = false },
            containerColor = colors.sheetBackground,
            title = { Text("New Message / Group DM", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = groupName, onValueChange = { groupName = it }, label = { Text("Group Name (optional)") }, singleLine = true)
                    candidates.take(10).forEach { u ->
                        val checked = selected.any { it.userId == u.userId }
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (checked) selected.removeAll { it.userId == u.userId } else selected.add(u)
                            },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = checked, onCheckedChange = {
                                if (it) selected.add(u) else selected.removeAll { e -> e.userId == u.userId }
                            })
                            Text(u.displayName, color = colors.textPrimary)
                        }
                    }
                    if (candidates.isEmpty()) {
                        Text("Add friends first to start a DM or group chat.", color = colors.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGroupDm(selected.toList(), groupName)
                        showGroupDmDialog = false
                    },
                    enabled = selected.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brand),
                ) { Text("Start") }
            },
            dismissButton = { TextButton(onClick = { showGroupDmDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ActiveContactCard(
    user: DirectoryEntry,
    onClick: () -> Unit,
) {
    val colors = LocalConcordColors.current
    val baseColor = avatarFallbackColor(user.displayName)
    Surface(
        color = colors.cardBackground,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(198.dp)
            .border(0.5.dp, colors.divider, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(baseColor, baseColor.copy(alpha = 0.65f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                UserAvatar(
                    name = user.displayName,
                    avatarUrl = user.avatarUrl,
                    size = 42.dp,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatar(
                        name = user.displayName,
                        avatarUrl = user.avatarUrl,
                        size = 24.dp,
                    )
                    Icon(
                        imageVector = Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = if (user.status == "online") colors.online else colors.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = user.displayName,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = user.customStatus.ifBlank { user.status.replaceFirstChar { it.uppercase() } },
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DmTagChip(label: String) {
    val colors = LocalConcordColors.current
    Surface(
        color = colors.elevatedSurface,
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.border(0.5.dp, colors.divider, RoundedCornerShape(6.dp)),
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun DmChatPane(
    dm: DirectMessage,
    messages: List<DmMessage>,
    currentUserId: String,
    fontScale: Float,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onSendMessage: (String, DmMessage?) -> Unit,
    onToggleReaction: (DmMessage, String) -> Unit,
) {
    val colors = LocalConcordColors.current
    var text by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<DmMessage?>(null) }
    var reactionTarget by remember { mutableStateOf<DmMessage?>(null) }
    var showComposerEmoji by remember { mutableStateOf(false) }

    val title = dm.name.ifBlank {
        dm.participantNames.entries.firstOrNull { it.key != currentUserId }?.value ?: "Direct Message"
    }
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    LaunchedEffect(messages.size, dm.id, imeVisible) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.chatBackground)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.headerBackground)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                }
            } else Spacer(Modifier.width(12.dp))
            Icon(Icons.Rounded.AlternateEmail, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        }
        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)

        LazyColumn(state = listState, modifier = Modifier.weight(1f).fillMaxWidth()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)) {
                    UserAvatar(name = title, avatarUrl = "", size = 68.dp, status = "online", cutoutColor = colors.chatBackground)
                    Spacer(Modifier.height(10.dp))
                    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "This is the beginning of your direct message history with $title.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textMuted,
                    )
                }
            }
            itemsIndexed(messages, key = { _, m -> m.id }) { idx, msg ->
                val prev = messages.getOrNull(idx - 1)
                val showDateDivider = prev == null || formatDayKey(prev.createdAt) != formatDayKey(msg.createdAt)
                if (showDateDivider) {
                    DateDividerRow(formatDateDivider(msg.createdAt))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp),
                ) {
                    UserAvatar(name = msg.authorName, avatarUrl = msg.authorAvatar, size = 40.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(msg.authorName, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.5.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(formatMessageTimestamp(msg.createdAt), color = colors.textMuted, style = MaterialTheme.typography.bodySmall, fontSize = 11.5.sp)
                        }
                        if (msg.content.isNotBlank()) {
                            RichMarkdownText(text = msg.content, fontScale = fontScale)
                        }
                        if (msg.type == "poll" && msg.pollQuestion.isNotBlank()) {
                            PollCard(
                                question = msg.pollQuestion,
                                options = msg.pollOptions,
                                votes = msg.pollVotes,
                                currentUserId = currentUserId,
                                onVote = { },
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        ReactionBar(
                            reactions = msg.reactions,
                            currentUserId = currentUserId,
                            onToggle = { emoji -> onToggleReaction(msg, emoji) },
                            onAddClick = { reactionTarget = msg },
                        )
                    }
                }
            }
        }

        MessageComposer(
            placeholder = "Message @$title",
            value = text,
            onValueChange = { text = it },
            onSend = {
                if (text.isNotBlank()) {
                    onSendMessage(text, replyTo)
                    text = ""
                    replyTo = null
                }
            },
            onPlusClick = { text = "/" },
            onEmojiClick = { showComposerEmoji = true },
            replyAuthor = replyTo?.authorName,
            onCancelContext = { replyTo = null },
        )
    }

    if (reactionTarget != null) {
        val target = reactionTarget!!
        EmojiPickerSheet(onDismiss = { reactionTarget = null }, onEmojiSelected = { onToggleReaction(target, it) })
    }
    if (showComposerEmoji) {
        EmojiPickerSheet(onDismiss = { showComposerEmoji = false }, onEmojiSelected = { text += it })
    }
}
