package com.whidpdonk.hadre.presentation.screens.conversation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.whidpdonk.hadre.data.model.MediaType
import com.whidpdonk.hadre.presentation.components.*
import com.whidpdonk.hadre.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    viewModel: ConversationViewModel,
    onBack: () -> Unit,
    onProfileClick: (String) -> Unit
) {
    val uiState      by viewModel.uiState.collectAsState()
    val listState     = rememberLazyListState()
    var showAttachMenu by remember { mutableStateOf(false) }

    // Media pickers
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.sendMedia(it, MediaType.IMAGE) }
        showAttachMenu = false
    }
    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.sendMedia(it, MediaType.VIDEO) }
        showAttachMenu = false
    }

    // Auto-scroll to bottom on new messages
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    // Restart message sync when screen is visible (fixes real-time update issue)
    LaunchedEffect(Unit) {
        viewModel.restartSync()
    }

    Scaffold(
        containerColor = BackgroundBase,
        topBar = {
            HadreTopBar(
                title     = uiState.otherUser?.name ?: "Chat",
                subtitle  = if (uiState.isOtherUserOnline) "online" else
                    uiState.otherUser?.lastSeen?.let { "last seen recently" } ?: "",
                avatarUrl = uiState.otherUser?.photoUrl ?: "",
                showBack  = true,
                onBack    = onBack,
                actions   = {
                    IconButton(onClick = { onProfileClick(viewModel.otherUserId) }) {
                        Icon(Icons.Rounded.Info, null, tint = TextSecondary)
                    }
                    IconButton(onClick = { /* voice call */ }) {
                        Icon(Icons.Rounded.Call, null, tint = TextSecondary)
                    }
                }
            )
        },
        bottomBar = {
            Column {
                // Reply banner
                AnimatedVisibility(
                    visible = uiState.replyToMessage != null,
                    enter   = slideInVertically { it },
                    exit    = slideOutVertically { it }
                ) {
                    uiState.replyToMessage?.let { reply ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SurfaceElevated)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .width(3.dp)
                                    .height(36.dp)
                                    .background(PurplePrimary, RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Reply",
                                    style = MaterialTheme.typography.labelSmall.copy(color = PurpleLight)
                                )
                                Text(
                                    reply.text.take(60),
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                    maxLines = 1
                                )
                            }
                            IconButton(onClick = viewModel::clearReply) {
                                Icon(Icons.Rounded.Close, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Input bar
                Surface(
                    color           = SurfaceElevated,
                    tonalElevation  = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .navigationBarsPadding()
                            .imePadding(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Attach button
                        IconButton(
                            onClick  = { showAttachMenu = !showAttachMenu },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                if (showAttachMenu) Icons.Rounded.Close else Icons.Rounded.AttachFile,
                                null,
                                tint = if (showAttachMenu) PurpleLight else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        // Text input
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(SurfaceCard)
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            if (uiState.inputText.isEmpty()) {
                                Text(
                                    "Message...",
                                    style    = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary),
                                    modifier = Modifier.align(Alignment.CenterStart).padding(vertical = 8.dp)
                                )
                            }
                            BasicTextField(
                                value         = uiState.inputText,
                                onValueChange = viewModel::onInputChanged,
                                textStyle     = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                maxLines      = 5,
                                modifier      = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                cursorBrush   = androidx.compose.ui.graphics.SolidColor(PurplePrimary)
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        // Send button
                        val canSend = uiState.inputText.trim().isNotEmpty()
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .then(
                                    if (canSend)
                                        Modifier.background(Brush.linearGradient(GradientPrimary))
                                    else
                                        Modifier.background(SurfaceCard)
                                )
                                .clickable(enabled = canSend) { viewModel.sendTextMessage() }
                        ) {
                            Icon(
                                Icons.Rounded.Send, "Send",
                                tint     = if (canSend) Color.White else TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Attachment picker row
                AnimatedVisibility(
                    visible = showAttachMenu,
                    enter   = expandVertically() + fadeIn(),
                    exit    = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceElevated)
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AttachOption(
                            icon  = Icons.Rounded.Image,
                            label = "Photo",
                            color = PurplePrimary,
                            onClick = { imagePicker.launch("image/*") }
                        )
                        AttachOption(
                            icon  = Icons.Rounded.Videocam,
                            label = "Video",
                            color = BlueAccent,
                            onClick = { videoPicker.launch("video/*") }
                        )
                        AttachOption(
                            icon  = Icons.Rounded.CameraAlt,
                            label = "Camera",
                            color = PurpleLight,
                            onClick = { /* open camera */ }
                        )
                        AttachOption(
                            icon  = Icons.Rounded.InsertDriveFile,
                            label = "File",
                            color = AwayOrange,
                            onClick = { /* file picker */ }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    color    = PurplePrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (uiState.messages.isEmpty()) {
                Column(
                    modifier             = Modifier.align(Alignment.Center),
                    horizontalAlignment  = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Rounded.ChatBubbleOutline, null,
                        tint     = TextTertiary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Say hello! 👋",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
            } else {
                LazyColumn(
                    state        = listState,
                    modifier     = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    var lastDate: String? = null

                    uiState.messages.forEachIndexed { index, message ->
                        val msgDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            .format(Date(message.timestampMs))

                        if (msgDate != lastDate) {
                            lastDate = msgDate
                            item(key = "date_$msgDate") {
                                DateSeparator(formatDateLabel(message.timestampMs))
                            }
                        }

                        item(key = message.localId) {
                            MessageBubble(
                                message    = message,
                                isSentByMe = message.senderId == viewModel.currentUserId,
                                onLongPress = { viewModel.setReplyTo(it) }
                            )
                        }
                    }

                    item { Spacer(Modifier.height(4.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AttachOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f))
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
    }
}

private fun formatDateLabel(ms: Long): String {
    val now  = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = ms }
    return when {
        now.get(Calendar.DATE) == then.get(Calendar.DATE) -> "Today"
        now.get(Calendar.DATE) - then.get(Calendar.DATE) == 1 -> "Yesterday"
        else -> SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date(ms))
    }
}

// Need BasicTextField import fix
@Composable
private fun BasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: androidx.compose.ui.text.TextStyle,
    maxLines: Int,
    modifier: Modifier,
    cursorBrush: androidx.compose.ui.graphics.Brush
) {
    androidx.compose.foundation.text.BasicTextField(
        value         = value,
        onValueChange = onValueChange,
        textStyle     = textStyle,
        maxLines      = maxLines,
        modifier      = modifier,
        cursorBrush   = cursorBrush
    )
}
