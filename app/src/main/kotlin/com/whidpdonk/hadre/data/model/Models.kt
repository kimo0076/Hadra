package com.whidpdonk.hadre.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// ─────────────────────────────────────────────────────────────────────────────
// User
// Firestore path: users/{uid}
// ─────────────────────────────────────────────────────────────────────────────
data class User(
    @DocumentId val uid: String       = "",
    val name: String                  = "",
    val email: String                 = "",
    val photoUrl: String              = "",
    val status: String                = "Hey, I'm using Hadre!",
    val presence: UserPresence        = UserPresence.OFFLINE,
    @ServerTimestamp
    val lastSeen: Timestamp?          = null,
    val fcmToken: String              = "",
    @ServerTimestamp
    val createdAt: Timestamp?         = null
)

enum class UserPresence { ONLINE, AWAY, OFFLINE }

// ─────────────────────────────────────────────────────────────────────────────
// Conversation
// Firestore path: conversations/{conversationId}
// conversationId = sorted(uid1, uid2).join("_")
// ─────────────────────────────────────────────────────────────────────────────
data class Conversation(
    @DocumentId val id: String        = "",
    val participants: List<String>    = emptyList(),      // [uid1, uid2]
    val participantNames: Map<String, String> = emptyMap(),
    val participantPhotos: Map<String, String> = emptyMap(),
    val lastMessage: LastMessage?     = null,
    val unreadCount: Map<String, Int> = emptyMap(),       // {uid -> count}
    @ServerTimestamp
    val updatedAt: Timestamp?         = null,
    @ServerTimestamp
    val createdAt: Timestamp?         = null
)

data class LastMessage(
    val text: String         = "",
    val senderId: String     = "",
    val mediaType: MediaType = MediaType.NONE,
    @ServerTimestamp
    val timestamp: Timestamp? = null
)

// ─────────────────────────────────────────────────────────────────────────────
// Message
// Firestore path: conversations/{conversationId}/messages/{messageId}
// ─────────────────────────────────────────────────────────────────────────────
data class Message(
    @DocumentId val id: String        = "",
    val conversationId: String        = "",
    val senderId: String              = "",
    val text: String                  = "",
    val mediaUrl: String              = "",
    val mediaType: MediaType          = MediaType.NONE,
    val mediaThumbnailUrl: String     = "",  // for video previews
    val replyToMessageId: String      = "",
    val replyToText: String           = "",
    val status: MessageStatus         = MessageStatus.SENDING,
    @ServerTimestamp
    val timestamp: Timestamp?         = null,
    val localId: String               = "",  // UUID used before Firestore id assigned
    val isDeleted: Boolean            = false
)

enum class MessageStatus {
    SENDING,    // optimistic – local only
    SENT,       // written to Firestore
    DELIVERED,  // other device received
    READ        // other user opened conversation
}

enum class MediaType {
    NONE, IMAGE, VIDEO, AUDIO, FILE
}
