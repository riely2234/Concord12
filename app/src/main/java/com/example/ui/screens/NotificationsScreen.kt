package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NotificationItem
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatShortAge
import com.example.ui.theme.LocalConcordColors

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNotification: (NotificationItem) -> Unit,
    onBackClick: (() -> Unit)? = null,
) {
    val colors = LocalConcordColors.current
    var filter by remember { mutableStateOf("All") }
    val filtered = remember(notifications, filter) {
        when (filter) {
            "Unreads" -> notifications.filter { !it.read }
            "Mentions" -> notifications.filter { it.type == "mention" || it.type == "reply" }
            else -> notifications
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.chatBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (onBackClick != null) 4.dp else 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBackClick != null) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                }
                Text(
                    "Notifications",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                )
            }
            IconButton(onClick = onMarkAllRead) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.inputBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.DoneAll, contentDescription = "Mark all read", tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("All", "Unreads", "Mentions").forEach { tab ->
                val selected = filter == tab
                Surface(
                    color = if (selected) colors.elevatedSurface else Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable { filter = tab },
                ) {
                    Text(
                        tab,
                        color = if (selected) colors.textPrimary else colors.textMuted,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = colors.divider, thickness = 0.5.dp)

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.cardBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Notifications, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("You're all caught up!", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text("Mentions, replies, and friend requests appear here.", style = MaterialTheme.typography.bodyMedium, color = colors.textMuted)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.id }) { n ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (n.read) Color.Transparent else colors.brand.copy(alpha = 0.08f))
                            .clickable {
                                if (!n.read) onMarkRead(n.id)
                                onOpenNotification(n)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(modifier = Modifier.size(44.dp)) {
                            UserAvatar(
                                name = n.senderName.ifBlank { "Concord" },
                                avatarUrl = n.senderAvatar,
                                size = 40.dp,
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(colors.chatBackground)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (n.type) {
                                            "friend_request" -> colors.online
                                            "mention", "reply" -> colors.brand
                                            else -> colors.elevatedSurface
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = when (n.type) {
                                        "mention" -> Icons.Rounded.AlternateEmail
                                        "reply" -> Icons.Rounded.Reply
                                        "friend_request" -> Icons.Rounded.PersonAdd
                                        else -> Icons.Rounded.Notifications
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    n.title,
                                    color = colors.textPrimary,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = formatShortAge(n.createdAt),
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(n.body, color = colors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (!n.read) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(colors.brand),
                            )
                        }
                    }
                    HorizontalDivider(color = colors.divider, thickness = 0.5.dp, modifier = Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}
