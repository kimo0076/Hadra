package com.whidpdonk.hadre.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.whidpdonk.hadre.data.model.MediaType
import com.whidpdonk.hadre.data.model.MessageStatus

// ─────────────────────────────────────────────────────────────────────────────
// MessageEntity – local cache of messages
// ─────────────────────────────────────────────────────────────────────────────
@Entity(
    tableName = "messages",
    indices = [
        Index("conversationId"),
        Index("localId", unique = true)
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val rowId: Long              = 0,
    val id: String               = "",       // Firestore doc id (empty until synced)
    val localId: String          = "",       // UUID – stable local id
    val conversationId: String   = "",
    val senderId: String         = "",
    val text: String             = "",
    val mediaUrl: String         = "",
    val mediaType: String        = MediaType.NONE.name,
    val mediaThumbnailUrl: String = "",
    val replyToMessageId: String = "",
    val replyToText: String      = "",
    val status: String           = MessageStatus.SENDING.name,
    val timestampMs: Long        = System.currentTimeMillis(),
    val isDeleted: Boolean       = false,
    val pendingUpload: Boolean   = false,    // true while media is uploading
    val localMediaPath: String   = ""        // local file path before upload
)

// ─────────────────────────────────────────────────────────────────────────────
// ConversationEntity – local cache of conversation metadata
// ─────────────────────────────────────────────────────────────────────────────
@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey
    val id: String               = "",
    val participantIds: String   = "",   // JSON array ["uid1","uid2"]
    val otherUserId: String      = "",
    val otherUserName: String    = "",
    val otherUserPhoto: String   = "",
    val lastMessageText: String  = "",
    val lastMessageSenderId: String = "",
    val lastMessageMediaType: String = MediaType.NONE.name,
    val lastMessageTimestampMs: Long = 0L,
    val unreadCount: Int         = 0,
    val updatedAtMs: Long        = 0L
)

// ─────────────────────────────────────────────────────────────────────────────
// UserEntity – cached contact list
// ─────────────────────────────────────────────────────────────────────────────
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val uid: String          = "",
    val name: String         = "",
    val email: String        = "",
    val photoUrl: String     = "",
    val status: String       = "",
    val presence: String     = "OFFLINE",
    val lastSeenMs: Long     = 0L
)
