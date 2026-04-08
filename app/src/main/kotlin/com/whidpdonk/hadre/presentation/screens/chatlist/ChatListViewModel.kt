package com.whidpdonk.hadre.presentation.screens.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whidpdonk.hadre.data.local.entity.ConversationEntity
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.data.repository.ChatRepository
import com.whidpdonk.hadre.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatListUiState(
    val conversations: List<ConversationEntity> = emptyList(),
    val isLoading: Boolean = true,
    val currentUserName: String  = "",
    val currentUserPhoto: String = ""
)

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatListUiState())
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()

    init {
        val uid = authRepository.currentUserId

        // ── Start Firestore real-time sync ────────────────────────────────
        // This keeps running as long as ViewModel is alive
        chatRepository.startConversationSync(uid)

        // ── Observe Room cache → UI ───────────────────────────────────────
        viewModelScope.launch {
            chatRepository.observeConversations()
                .distinctUntilChanged()
                .collect { list ->
                    _uiState.update { it.copy(conversations = list, isLoading = false) }
                }
        }

        // ── Load current user info ────────────────────────────────────────
        viewModelScope.launch {
            userRepository.getCurrentUser()?.let { user ->
                _uiState.update {
                    it.copy(currentUserName = user.name, currentUserPhoto = user.photoUrl)
                }
            }
        }
    }

    // Called when screen regains focus — restart sync if needed
    fun onResume() {
        val uid = authRepository.currentUserId
        chatRepository.startConversationSync(uid)
    }

    fun signOut() = viewModelScope.launch { authRepository.signOut() }
}
