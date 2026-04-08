package com.whidpdonk.hadre.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.whidpdonk.hadre.data.model.User
import com.whidpdonk.hadre.data.model.UserPresence
import com.whidpdonk.hadre.data.remote.FirestoreService
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

sealed class AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestoreService: FirestoreService
) {
    val currentUser: FirebaseUser? get() = auth.currentUser
    val currentUserId: String get() = auth.currentUser?.uid ?: ""
    val isLoggedIn: Boolean get() = auth.currentUser != null

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signUp(
        name: String,
        email: String,
        password: String
    ): AuthResult = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user   = result.user!!

        // Update display name in Firebase Auth
        user.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(name).build()
        ).await()

        // Create Firestore user document
        val appUser = User(
            uid   = user.uid,
            name  = name,
            email = email
        )
        firestoreService.createOrUpdateUser(appUser)

        AuthResult.Success(user)
    } catch (e: Exception) {
        AuthResult.Error(e.message ?: "Sign-up failed")
    }

    suspend fun signIn(email: String, password: String): AuthResult = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        AuthResult.Success(result.user!!)
    } catch (e: Exception) {
        AuthResult.Error(e.message ?: "Sign-in failed")
    }

    suspend fun signOut() {
        currentUserId.takeIf { it.isNotEmpty() }?.let {
            firestoreService.updatePresence(it, UserPresence.OFFLINE)
        }
        auth.signOut()
    }

    suspend fun sendPasswordReset(email: String): Boolean = try {
        auth.sendPasswordResetEmail(email).await()
        true
    } catch (_: Exception) { false }

    suspend fun updatePresenceOnline() {
        currentUserId.takeIf { it.isNotEmpty() }?.let {
            firestoreService.updatePresence(it, UserPresence.ONLINE)
        }
    }

    suspend fun updatePresenceOffline() {
        currentUserId.takeIf { it.isNotEmpty() }?.let {
            firestoreService.updatePresence(it, UserPresence.OFFLINE)
        }
    }
}
