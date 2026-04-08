package com.whidpdonk.hadre.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.whidpdonk.hadre.data.local.entity.MessageEntity
import com.whidpdonk.hadre.data.model.MediaType
import com.whidpdonk.hadre.data.model.MessageStatus
import com.whidpdonk.hadre.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

@Composable
fun MessageBubble(
    message: MessageEntity,
    isSentByMe: Boolean,
    onLongPress: (MessageEntity) -> Unit = {},
    onMediaClick: (String, MediaType) -> Unit = { _, _ -> }
) {
    val mediaType = MediaType.valueOf(message.mediaType)

    Row(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = if (isSentByMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart    = 20.dp,
                        topEnd      = 20.dp,
                        bottomStart = if (isSentByMe) 20.dp else 4.dp,
                        bottomEnd   = if (isSentByMe) 4.dp else 20.dp
                    )
                )
                .then(
                    if (isSentByMe)
                        Modifier.background(
                            Brush.linearGradient(
                                colors = GradientPrimary
                            )
                        )
                    else
                        Modifier.background(ReceivedBubble)
                )
                .pointerInput(message.localId) {
                    detectTapGestures(onLongPress = { onLongPress(message) })
                }
        ) {
            Column(modifier = Modifier.padding(
                start  = 12.dp, end = 12.dp,
                top    = 8.dp,
                bottom = 6.dp
            )) {
                // ── Reply preview ─────────────────────────────────────
                if (message.replyToText.isNotEmpty()) {
                    ReplyPreview(
                        text      = message.replyToText,
                        isSentByMe = isSentByMe
                    )
                    Spacer(Modifier.height(4.dp))
                }

                // ── Media content ─────────────────────────────────────
                when (mediaType) {
                    MediaType.IMAGE -> {
                        AsyncImage(
                            model            = message.mediaUrl.ifEmpty { message.localMediaPath },
                            contentDescription = "Image",
                            contentScale     = ContentScale.Crop,
                            modifier         = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        onMediaClick(message.mediaUrl, MediaType.IMAGE)
                                    }
                                }
                        )
                        if (message.text.isNotEmpty()) Spacer(Modifier.height(6.dp))
                    }
                    MediaType.VIDEO -> {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BackgroundDeep)
                                .pointerInput(Unit) {
                                    detectTapGestures {
                                        onMediaClick(message.mediaUrl, MediaType.VIDEO)
                                    }
                                }
                        ) {
                            if (message.mediaThumbnailUrl.isNotEmpty()) {
                                AsyncImage(
                                    model = message.mediaThumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "Play",
                                    tint     = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        if (message.text.isNotEmpty()) Spacer(Modifier.height(6.dp))
                    }
                    else -> {}
                }

                // ── Text content ──────────────────────────────────────
                if (message.text.isNotEmpty()) {
                    Text(
                        text  = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isSentByMe) Color.White else TextPrimary
                        )
                    )
                }

                // ── Timestamp + status ────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment     = Alignment.CenterVertically,
                    modifier              = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                ) {
                    Text(
                        text  = timeFormatter.format(Date(message.timestampMs)),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSentByMe)
                                Color.White.copy(alpha = 0.65f)
                            else
                                TextTertiary
                        )
                    )
                    if (isSentByMe) {
                        Spacer(Modifier.width(3.dp))
                        MessageStatusIcon(status = message.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReplyPreview(text: String, isSentByMe: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSentByMe) Color.White.copy(alpha = 0.15f)
                else BackgroundBase.copy(alpha = 0.5f)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            Modifier
                .width(2.dp)
                .height(32.dp)
                .background(
                    if (isSentByMe) Color.White else PurpleLight,
                    RoundedCornerShape(1.dp)
                )
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text     = text,
            maxLines = 2,
            style    = MaterialTheme.typography.bodySmall.copy(
                color = if (isSentByMe) Color.White.copy(alpha = 0.8f) else TextSecondary
            )
        )
    }
}

@Composable
private fun MessageStatusIcon(status: String) {
    when (status) {
        MessageStatus.SENDING.name -> Icon(
            Icons.Rounded.Schedule, null,
            tint = Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(14.dp)
        )
        MessageStatus.SENT.name -> Icon(
            Icons.Rounded.Check, null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(14.dp)
        )
        MessageStatus.DELIVERED.name -> Icon(
            Icons.Rounded.DoneAll, null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(14.dp)
        )
        MessageStatus.READ.name -> Icon(
            Icons.Rounded.DoneAll, null,
            tint = BlueAccent,
            modifier = Modifier.size(14.dp)
        )
        "FAILED" -> Icon(
            Icons.Rounded.ErrorOutline, null,
            tint = ErrorRed,
            modifier = Modifier.size(14.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DateSeparator – shown between messages on different days
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun DateSeparator(dateLabel: String) {
    Row(
        modifier            = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Text(
                text  = dateLabel,
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
        }
    }
}
