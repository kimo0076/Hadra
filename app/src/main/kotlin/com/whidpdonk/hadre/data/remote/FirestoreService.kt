package com.whidpdonk.hadre.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.*
import com.whidpdonk.hadre.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreService @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    // ── Collection references ──────────────────────────────────────────────
    private val usersCol        = firestore.collection("users")
    private val conversationsCol = firestore.collection("conversations")
    private fun messagesCol(convId: String) =
        conversationsCol.document(convId).collection("messages")

    // ─────────────────────────────────────────────────────────────────────
    // Users
    // ─────────────────────────────────────────────────────────────────────

    suspend fun createOrUpdateUser(user: User) {
        usersCol.document(user.uid).set(user, SetOptions.merge()).await()
    }

    suspend fun getUser(uid: String): User? =
        usersCol.document(uid).get().await().toObject(User::class.java)

    fun observeUser(uid: String): Flow<User?> = callbackFlow {
        val reg = usersCol.document(uid).addSnapshotListener { snap, _ ->
            trySend(snap?.toObject(User::class.java))
        }
        awaitClose { reg.remove() }
    }

    suspend fun searchUsers(query: String): List<User> {
        // Firestore doesn't have full-text – use prefix search on name
        val byName = usersCol
            .orderBy("name")
            .startAt(query)
            .endAt("$query\uF8FF")
            .limit(20)
            .get().await()
            .toObjects(User::class.java)
        return byName
    }

    suspend fun getAllUsers(): List<User> =
        usersCol.limit(200).get().await().toObjects(User::class.java)

    suspend fun updatePresence(uid: String, presence: UserPresence) {
        usersCol.document(uid).update(
            mapOf(
                "presence" to presence.name,
                "lastSeen" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updateFcmToken(uid: String, token: String) {
        usersCol.document(uid).update("fcmToken", token).await()
    }

    // ─────────────────────────────────────────────────────────────────────
    // Conversations
    // ─────────────────────────────────────────────────────────────────────

    /** Returns the deterministic conversation id for two users */
    fun conversationId(uid1: String, uid2: String): String =
        listOf(uid1, uid2).sorted().joinToString("_")

    suspend fun getOrCreateConversation(
        currentUser: User,
        otherUser: User
    ): Conversation {
        val convId = conversationId(currentUser.uid, otherUser.uid)
        val docRef = conversationsCol.document(convId)
        val snap   = docRef.get().await()

        if (!snap.exists()) {
            val conv = Conversation(
                id           = convId,
                participants = listOf(currentUser.uid, otherUser.uid),
                participantNames  = mapOf(
                    currentUser.uid to currentUser.name,
                    otherUser.uid   to otherUser.name
                ),
                participantPhotos = mapOf(
                    currentUser.uid to currentUser.photoUrl,
                    otherUser.uid   to otherUser.photoUrl
                ),
                unreadCount  = mapOf(currentUser.uid to 0, otherUser.uid to 0)
            )
            docRef.set(conv).await()
            return conv
        }
        return snap.toObject(Conversation::class.java)!!
    }

    fun observeConversations(uid: String): Flow<List<Conversation>> = callbackFlow {
        val reg = conversationsCol
            .whereArrayContains("participants", uid)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, _ ->
                val list = snap?.toObjects(Conversation::class.java) ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    // ─────────────────────────────────────────────────────────────────────
    // Messages
    // ─────────────────────────────────────────────────────────────────────

    suspend fun sendMessage(message: Message): String {
        val col = messagesCol(message.conversationId)
        val ref = if (message.id.isEmpty()) col.document() else col.document(message.id)

        val msgWithId = message.copy(id = ref.id)
        val batch = firestore.batch()

        // Write message
        batch.set(ref, msgWithId)

        // Update conversation lastMessage + unreadCount
        val convRef = conversationsCol.document(message.conversationId)
        batch.update(
            convRef,
            mapOf(
                "lastMessage" to LastMessage(
                    text      = if (message.mediaType != MediaType.NONE) "[${message.mediaType.name}]" else message.text,
                    senderId  = message.senderId,
                    mediaType = message.mediaType,
                    timestamp = null  // server will fill
                ),
                "updatedAt" to FieldValue.serverTimestamp(),
                // Increment unread for every participant EXCEPT sender
                // Done via cloud function in production; here we set directly
            )
        )
        batch.commit().await()
        return ref.id
    }

    fun observeMessages(conversationId: String, limit: Long = 60): Flow<List<Message>> =
        callbackFlow {
            val reg = messagesCol(conversationId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .addSnapshotListener { snap, _ ->
                    val list = snap?.toObjects(Message::class.java)?.reversed() ?: emptyList()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }

    suspend fun loadOlderMessages(
        conversationId: String,
        beforeTimestamp: Timestamp,
        limit: Long = 30
    ): List<Message> =
        messagesCol(conversationId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .startAfter(beforeTimestamp)
            .limit(limit)
            .get().await()
            .toObjects(Message::class.java)
            .reversed()

    suspend fun markMessagesAsRead(conversationId: String, currentUid: String) {
        val batch = firestore.batch()
        // Clear unread counter
        batch.update(
            conversationsCol.document(conversationId),
            "unreadCount.$currentUid", 0
        )
        batch.commit().await()
    }

    suspend fun deleteMessage(conversationId: String, messageId: String) {
        messagesCol(conversationId)
            .document(messageId)
            .update("isDeleted", true)
            .await()
    }
}
