package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.HeadsetOff
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ScreenShare
import androidx.compose.material.icons.rounded.StopScreenShare
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.VoiceState
import com.example.ui.components.ProfileBannerBackdrop
import com.example.ui.components.UserAvatar
import com.example.ui.components.avatarFallbackColor
import com.example.ui.theme.LocalConcordColors
import com.example.ui.theme.parseHexColor
import com.example.voice.observeMicLevel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceChannelScreen(
    serverName: String,
    channelName: String,
    participants: List<VoiceState>,
    currentUserId: String,
    userBannerColor: String = "#6B0F1A",
    userBannerPath: String = "",
    localAvatarPath: String = "",
    muted: Boolean,
    deafened: Boolean,
    videoOn: Boolean,
    screenSharing: Boolean,
    inputSensitivity: Float,
    onMinimize: () -> Unit,
    onInvitePeople: () -> Unit = {},
    onToggleMute: () -> Unit,
    onToggleDeafen: () -> Unit,
    onToggleVideo: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onSpeakingChange: (Boolean) -> Unit,
    onSoundboard: (String) -> Unit,
    onLeave: () -> Unit,
) {
    val colors = LocalConcordColors.current
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var lastSpeakingSent by remember { mutableStateOf(false) }
    var showSoundboard by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> hasMicPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val micLevel by remember(hasMicPermission, muted, deafened) {
        observeMicLevel(enabled = hasMicPermission && !muted && !deafened)
    }.collectAsState(initial = 0f)

    LaunchedEffect(micLevel, muted, inputSensitivity) {
        val speakingNow = !muted && !deafened && micLevel > inputSensitivity
        if (speakingNow != lastSpeakingSent) {
            lastSpeakingSent = speakingNow
            onSpeakingChange(speakingNow)
            delay(350)
        }
    }

    BackHandler(onBack = onMinimize)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.railBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Authentic Discord Mobile Voice Call Top Bar (Screenshot 161610)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onMinimize,
                modifier = Modifier.testTag("voice_minimize_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimize voice room",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onMinimize)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = channelName,
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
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

            // Active White Speaker Pill (toggles audio deafen/output)
            Surface(
                color = if (!deafened) {
                    if (colors.isDark) Color.White else colors.textPrimary
                } else {
                    colors.dnd.copy(alpha = 0.2f)
                },
                shape = CircleShape,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleDeafen)
                    .testTag("voice_audio_toggle"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (deafened) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = if (deafened) "Unmute audio output" else "Speaker active",
                        tint = if (!deafened) {
                            if (colors.isDark) Color(0xFF141517) else Color.White
                        } else colors.dnd,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(onClick = onInvitePeople) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = "Add people to voice chat",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(onClick = onMinimize) {
                Icon(
                    imageVector = Icons.Rounded.ChatBubbleOutline,
                    contentDescription = "Open chat",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(21.dp),
                )
            }
        }

        // Main Call Stage
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (participants.size <= 1) {
                val solo = participants.firstOrNull()
                val activeSpeaking = if (solo != null && solo.userId == currentUserId) {
                    !muted && !deafened && micLevel > inputSensitivity
                } else solo?.speaking == true
                val baseColor = parseHexColor(userBannerColor, Color(0xFF5B0B0B))
                val cardTint = if (colors.isDark) baseColor.copy(alpha = 0.85f) else baseColor.copy(alpha = 0.18f)
                val borderColor by animateColorAsState(
                    targetValue = if (activeSpeaking) colors.online else Color.Transparent,
                    label = "solo_speaking_border",
                )

                Surface(
                    color = cardTint,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(370.dp)
                        .border(if (activeSpeaking) 3.dp else 0.dp, borderColor, RoundedCornerShape(24.dp)),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ProfileBannerBackdrop(
                            bannerPath = userBannerPath,
                            bannerColor = cardTint,
                            scrimAlpha = if (colors.isDark) 0.32f else 0.14f,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        if (solo?.videoOn == true || solo?.screenSharing == true) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.align(Alignment.TopStart),
                            ) {
                                Text(
                                    text = if (solo.screenSharing) "SCREEN" else "LIVE",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        if (!solo?.soundEmoji.isNullOrBlank()) {
                            Text(
                                text = solo?.soundEmoji.orEmpty(),
                                fontSize = 32.sp,
                                modifier = Modifier.align(Alignment.TopEnd),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = if (colors.isDark) 0.4f else 0.15f))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            val soloAvatar = if (solo?.userId == currentUserId && localAvatarPath.isNotBlank()) {
                                localAvatarPath
                            } else solo?.avatarUrl.orEmpty()
                            UserAvatar(
                                name = solo?.displayName ?: "You",
                                avatarUrl = soloAvatar,
                                size = 102.dp,
                                speaking = activeSpeaking,
                            )
                        }
                        // Bottom-center translucent name pill (Screenshot 161610!)
                        Surface(
                            color = Color.Black.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.BottomCenter),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (solo?.muted == true || muted) {
                                    Icon(Icons.Rounded.MicOff, contentDescription = "Muted", tint = colors.dnd, modifier = Modifier.size(14.dp))
                                }
                                if (solo?.deafened == true || deafened) {
                                    Icon(Icons.Rounded.HeadsetOff, contentDescription = "Deafened", tint = colors.dnd, modifier = Modifier.size(14.dp))
                                }
                                Text(
                                    text = solo?.displayName ?: serverName,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    modifier = Modifier.fillMaxSize().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(participants, key = { it.userId }) { p ->
                        val isSelf = p.userId == currentUserId
                        val activeSpeaking = if (isSelf) (!muted && !deafened && micLevel > inputSensitivity) else p.speaking
                        val borderColor by animateColorAsState(
                            targetValue = if (activeSpeaking) colors.online else Color.Transparent,
                            label = "voice_card_border",
                        )
                        val tileTint = avatarFallbackColor(p.displayName).copy(alpha = if (colors.isDark) 0.28f else 0.16f)

                        Surface(
                            color = tileTint,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .height(196.dp)
                                .border(if (activeSpeaking) 2.5.dp else 0.dp, borderColor, RoundedCornerShape(22.dp)),
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                                if (p.videoOn || p.screenSharing) {
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.align(Alignment.TopStart),
                                    ) {
                                        Text(
                                            text = if (p.screenSharing) "SCREEN" else "LIVE",
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                if (p.soundEmoji.isNotBlank()) {
                                    Text(p.soundEmoji, fontSize = 24.sp, modifier = Modifier.align(Alignment.TopEnd))
                                }
                                UserAvatar(
                                    name = p.displayName,
                                    avatarUrl = p.avatarUrl,
                                    size = 80.dp,
                                    speaking = activeSpeaking,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.52f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.align(Alignment.BottomCenter),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (p.muted) {
                                            Icon(Icons.Rounded.MicOff, contentDescription = "Muted", tint = colors.dnd, modifier = Modifier.size(13.dp))
                                        }
                                        if (p.deafened) {
                                            Icon(Icons.Rounded.HeadsetOff, contentDescription = "Deafened", tint = colors.dnd, modifier = Modifier.size(13.dp))
                                        }
                                        Text(
                                            text = p.displayName + if (isSelf) " (You)" else "",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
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
        }

        // Subtle mic level indicator (only visible while unmuted)
        if (!hasMicPermission) {
            Text(
                text = "Tap here to enable microphone",
                color = colors.brand,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    .padding(vertical = 4.dp),
            )
        } else if (!muted && !deafened) {
            LinearProgressIndicator(
                progress = { micLevel },
                color = if (micLevel > inputSensitivity) colors.online else colors.brand,
                trackColor = colors.cardBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp)
                    .height(3.dp)
                    .clip(CircleShape),
            )
        }

        // "Add people to Voice Chat" Rounded Card (Screenshot 161610!)
        Surface(
            color = colors.sidebarBackground,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .border(
                    width = 0.5.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.06f) else colors.divider,
                    shape = RoundedCornerShape(18.dp),
                )
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onInvitePeople),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Add people to Voice Chat",
                        color = colors.textPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Let the group know you are here!",
                        color = colors.textMuted,
                        fontSize = 12.5.sp,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textMuted,
                )
            }
        }

        // Bottom Rounded Call Control Bar (Screenshot 161610!)
        Surface(
            color = colors.sidebarBackground,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .border(
                    width = 0.5.dp,
                    color = if (colors.isDark) Color.White.copy(alpha = 0.06f) else colors.divider,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 4.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.textMuted.copy(alpha = 0.45f)),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VoiceBarIcon(
                        icon = if (videoOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = "Video",
                        highlighted = videoOn,
                        highlightColor = colors.brand,
                        onClick = onToggleVideo,
                    )
                    VoiceBarIcon(
                        icon = if (muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = "Mic",
                        highlighted = muted,
                        highlightColor = colors.dnd,
                        onClick = onToggleMute,
                    )
                    VoiceBarIcon(
                        icon = if (screenSharing) Icons.Rounded.StopScreenShare else Icons.Rounded.ScreenShare,
                        label = "Share",
                        highlighted = screenSharing,
                        highlightColor = colors.online,
                        onClick = onToggleScreenShare,
                    )
                    VoiceBarIcon(
                        icon = Icons.Rounded.Campaign,
                        label = "Soundboard",
                        highlighted = false,
                        highlightColor = colors.brand,
                        onClick = { showSoundboard = true },
                    )
                    // Iconic Red Rounded-Square Hang Up Button
                    Surface(
                        color = colors.dnd,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .size(54.dp)
                            .clickable(onClick = onLeave)
                            .testTag("voice_leave_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CallEnd,
                                contentDescription = "Leave voice channel",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSoundboard) {
        ModalBottomSheet(
            onDismissRequest = { showSoundboard = false },
            containerColor = colors.sheetBackground,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Soundboard",
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("🎺", "👏", "😂", "🔥", "🎉", "🦆").forEach { s ->
                        Surface(
                            color = colors.cardBackground,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .size(50.dp)
                                .clickable {
                                    onSoundboard(s)
                                    showSoundboard = false
                                },
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(s, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceBarIcon(
    icon: ImageVector,
    label: String,
    highlighted: Boolean,
    highlightColor: Color,
    onClick: () -> Unit,
) {
    val colors = LocalConcordColors.current
    Surface(
        color = if (highlighted) highlightColor else Color.Transparent,
        shape = CircleShape,
        modifier = Modifier
            .size(50.dp)
            .clickable(onClick = onClick),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) Color.White else colors.textPrimary,
                modifier = Modifier.size(25.dp),
            )
        }
    }
}
