package com.whidpdonk.hadre.data.repository

import android.net.Uri
import com.whidpdonk.hadre.data.local.dao.UserDao
import com.whidpdonk.hadre.data.local.entity.UserEntity
import com.whidpdonk.hadre.data.model.User
import com.whidpdonk.hadre.data.remote.CloudinaryService
import com.whidpdonk.hadre.data.remote.FirestoreService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val firestoreService: FirestoreService,
    private val cloudinaryService: CloudinaryService,
    private val authRepository: AuthRepository
) {
    // ── All users (for contacts/new chat screen) ───────────────────────────
    fun observeAllUsers(): Flow<List<UserEntity>> = userDao.observeAll()

    fun searchUsers(query: String): Flow<List<UserEntity>> = userDao.search(query)

    suspend fun syncAllUsers() {
        val users = firestoreService.getAllUsers()
        userDao.upsertAll(users.map { it.toEntity() })
    }

    // ── Current user profile ───────────────────────────────────────────────
    fun observeCurrentUser(): Flow<UserEntity?> {
        val uid = authRepository.currentUserId
        return userDao.observeAll().map { list -> list.firstOrNull { it.uid == uid } }
    }

    suspend fun getCurrentUser(): User? =
        firestoreService.getUser(authRepository.currentUserId)

    suspend fun getUser(uid: String): User? = firestoreService.getUser(uid)

    suspend fun updateProfile(name: String, status: String) {
        val uid  = authRepository.currentUserId
        val user = firestoreService.getUser(uid) ?: return
        firestoreService.createOrUpdateUser(user.copy(name = name, status = status))
        userDao.upsert(user.copy(name = name, status = status).toEntity())
    }

    suspend fun updateAvatar(uri: Uri): String {
        val uid    = authRepository.currentUserId
        val result = cloudinaryService.uploadAvatar(uri, uid)
        val user   = firestoreService.getUser(uid) ?: return result.url
        firestoreService.createOrUpdateUser(user.copy(photoUrl = result.url))
        userDao.upsert(user.copy(photoUrl = result.url).toEntity())
        return result.url
    }

    suspend fun updateFcmToken(token: String) {
        val uid = authRepository.currentUserId
        if (uid.isNotEmpty()) firestoreService.updateFcmToken(uid, token)
    }
}

private fun User.toEntity() = UserEntity(
    uid       = uid,
    name      = name,
    email     = email,
    photoUrl  = photoUrl,
    status    = status,
    presence  = presence.name,
    lastSeenMs = lastSeen?.toDate()?.time ?: 0L
)
