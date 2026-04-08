package com.whidpdonk.hadre.data.repository

import android.net.Uri
import com.google.firebase.Timestamp
import com.whidpdonk.hadre.data.local.dao.ConversationDao
import com.whidpdonk.hadre.data.local.dao.MessageDao
import com.whidpdonk.hadre.data.local.entity.ConversationEntity
import com.whidpdonk.hadre.data.local.entity.MessageEntity
import com.whidpdonk.hadre.data.model.*
import com.whidpdonk.hadre.data.remote.CloudinaryService
import com.whidpdonk.hadre.data.remote.FirestoreService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val messageDao: MessageDao,
    private val conversationDao: ConversationDao,
    private val firestoreService: FirestoreService,
    private val cloudinaryService: CloudinaryService,
    private val authRepository: AuthRepository
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    // ── Observe conversations from local cache ────────────────────────────
    fun observeConversations(): Flow<List<ConversationEntity>> =
        conversationDao.observeAll()

    // ── Start real-time Firestore sync for this user's conversations ──────
    fun startConversationSync(uid: String) {
        scope.launch {
            firestoreService.observeConversations(uid).collect { conversations ->
                val entities = conversations.map { it.toEntity(uid) }
                conversationDao.upsertAll(entities)
            }
        }
    }

    // ── Observe messages from local Room cache ────────────────────────────
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>> =
        messageDao.observeMessages(conversationId)

    // ── Start real-time Firestore sync for messages in a conversation ─────
    fun startMessageSync(conversationId: String) {
        scope.launch {
            firestoreService.observeMessages(conversationId).collect { messages ->
                val entities = messages.map { it.toEntity() }
                messageDao.insertMessages(entities)
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Send a text message (optimistic local insert → Firestore write)
    // ─────────────────────────────────────────────────────────────────────
    suspend fun sendTextMessage(
        conversationId: String,
        text: String,
        replyToMessage: MessageEntity? = null
    ) {
        val localId = UUID.randomUUID().toString()
        val senderId = authRepository.currentUserId

        // 1. Insert locally with SENDING status immediately (optimistic)
        val localEntity = MessageEntity(
            localId        = localId,
            conversationId = conversationId,
            senderId       = senderId,
            text           = text,
            status         = MessageStatus.SENDING.name,
            timestampMs    = System.currentTimeMillis(),
            replyToMessageId = replyToMessage?.id ?: "",
            replyToText      = replyToMessage?.text ?: ""
        )
        messageDao.insertMessage(localEntity)

        // 2. Write to Firestore
        try {
            val message = Message(
                localId        = localId,
                conversationId = conversationId,
                senderId       = senderId,
                text           = text,
                status         = MessageStatus.SENT,
                replyToMessageId = replyToMessage?.id ?: "",
                replyToText      = replyToMessage?.text ?: ""
            )
            val firestoreId = firestoreService.sendMessage(message)

            // 3. Confirm locally
            messageDao.confirmSent(localId, firestoreId, MessageStatus.SENT.name)
        } catch (e: Exception) {
            // Mark as failed – UI can show retry option
            messageDao.updateStatus(localId, "FAILED")
        }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Send a media message
    // ─────────────────────────────────────────────────────────────────────
    suspend fun sendMediaMessage(
        conversationId: String,
        uri: Uri,
        mediaType: MediaType,
        caption: String = ""
    ) {
        val localId  = UUID.randomUUID().toString()
        val senderId = authRepository.currentUserId

        // 1. Insert locally with pendingUpload=true
        val localEntity = MessageEntity(
            localId          = localId,
            conversationId   = conversationId,
            senderId         = senderId,
            text             = caption,
            mediaType        = mediaType.name,
            localMediaPath   = uri.toString(),
            status           = MessageStatus.SENDING.name,
            timestampMs      = System.currentTimeMillis(),
            pendingUpload    = true
        )
        messageDao.insertMessage(localEntity)

        // 2. Upload to Cloudinary
        try {
            val uploadResult = when (mediaType) {
                MediaType.IMAGE -> cloudinaryService.uploadImage(uri)
                MediaType.VIDEO -> cloudinaryService.uploadVideo(uri)
                else            -> throw IllegalArgumentException("Unsupported type")
            }
            messageDao.updateMediaUrl(localId, uploadResult.url)

            // 3. Send message to Firestore with the Cloudinary URL
            val message = Message(
                localId            = localId,
                conversationId     = conversationId,
                senderId           = senderId,
                text               = caption,
                mediaUrl           = uploadResult.url,
                mediaThumbnailUrl  = uploadResult.thumbnailUrl,
                mediaType          = mediaType,
                status             = MessageStatus.SENT
            )
            val firestoreId = firestoreService.sendMessage(message)
            messageDao.confirmSent(localId, firestoreId, MessageStatus.SENT.name)
        } catch (e: Exception) {
            messageDao.updateStatus(localId, "FAILED")
        }
    }

    suspend fun markAsRead(conversationId: String) {
        conversationDao.clearUnread(conversationId)
        firestoreService.markMessagesAsRead(conversationId, authRepository.currentUserId)
    }

    suspend fun getOrCreateConversation(currentUser: User, otherUser: User): Conversation =
        firestoreService.getOrCreateConversation(currentUser, otherUser)

    fun conversationId(uid1: String, uid2: String): String =
        firestoreService.conversationId(uid1, uid2)
}

// ─────────────────────────────────────────────────────────────────────────────
// Extension mappers
// ─────────────────────────────────────────────────────────────────────────────

private fun Conversation.toEntity(currentUid: String): ConversationEntity {
    val otherUid   = participants.firstOrNull { it != currentUid } ?: ""
    return ConversationEntity(
        id                      = id,
        participantIds          = participants.joinToString(","),
        otherUserId             = otherUid,
        otherUserName           = participantNames[otherUid] ?: "",
        otherUserPhoto          = participantPhotos[otherUid] ?: "",
        lastMessageText         = lastMessage?.text ?: "",
        lastMessageSenderId     = lastMessage?.senderId ?: "",
        lastMessageMediaType    = lastMessage?.mediaType?.name ?: MediaType.NONE.name,
        lastMessageTimestampMs  = lastMessage?.timestamp?.toDate()?.time ?: 0L,
        unreadCount             = unreadCount[currentUid] ?: 0,
        updatedAtMs             = updatedAt?.toDate()?.time ?: 0L
    )
}

private fun Message.toEntity(): MessageEntity =
    MessageEntity(
        id             = id,
        localId        = localId.ifEmpty { id },
        conversationId = conversationId,
        senderId       = senderId,
        text           = text,
        mediaUrl       = mediaUrl,
        mediaType      = mediaType.name,
        mediaThumbnailUrl = mediaThumbnailUrl,
        replyToMessageId  = replyToMessageId,
        replyToText       = replyToText,
        status         = status.name,
        timestampMs    = timestamp?.toDate()?.time ?: System.currentTimeMillis(),
        isDeleted      = isDeleted
    )
