package com.whidpdonk.hadre.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.whidpdonk.hadre.data.local.entity.ConversationEntity
import com.whidpdonk.hadre.data.model.MediaType
import com.whidpdonk.hadre.presentation.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ConversationItem(
    conversation: ConversationEntity,
    isOnline: Boolean = false,
    onClick: () -> Unit
) {
    val timeLabel = formatTime(conversation.lastMessageTimestampMs)
    val hasUnread = conversation.unreadCount > 0
    val preview   = buildPreview(conversation)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Avatar
        CircularAvatar(
            imageUrl = conversation.otherUserPhoto,
            name     = conversation.otherUserName,
            size     = 52.dp,
            isOnline = isOnline
        )

        Spacer(Modifier.width(12.dp))

        // Name + preview
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = conversation.otherUserName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (hasUnread) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text  = timeLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (hasUnread) PurpleLight else TextTertiary,
                        fontWeight = if (hasUnread) FontWeight.SemiBold else FontWeight.Normal
                    )
                )
            }

            Spacer(Modifier.height(3.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = preview,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (hasUnread) TextPrimary else TextSecondary,
                        fontWeight = if (hasUnread) FontWeight.Medium else FontWeight.Normal
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (hasUnread) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(GradientPrimary)
                            )
                    ) {
                        Text(
                            text  = if (conversation.unreadCount > 99) "99+" else conversation.unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color    = androidx.compose.ui.graphics.Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }

    // Subtle divider
    Divider(
        modifier  = Modifier.padding(start = 80.dp, end = 16.dp),
        color     = DividerColor,
        thickness = 0.5.dp
    )
}

private fun buildPreview(conv: ConversationEntity): String {
    val mediaType = try { MediaType.valueOf(conv.lastMessageMediaType) } catch (_: Exception) { MediaType.NONE }
    return when (mediaType) {
        MediaType.IMAGE -> "📷 Photo"
        MediaType.VIDEO -> "🎥 Video"
        MediaType.AUDIO -> "🎵 Audio"
        MediaType.FILE  -> "📎 File"
        MediaType.NONE  -> conv.lastMessageText.ifEmpty { "Start a conversation" }
    }
}

private fun formatTime(ms: Long): String {
    if (ms == 0L) return ""
    val now  = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = ms }
    return when {
        now.get(Calendar.DATE) == then.get(Calendar.DATE) ->
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))
        now.get(Calendar.WEEK_OF_YEAR) == then.get(Calendar.WEEK_OF_YEAR) ->
            SimpleDateFormat("EEE", Locale.getDefault()).format(Date(ms))
        else ->
            SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(ms))
    }
}
