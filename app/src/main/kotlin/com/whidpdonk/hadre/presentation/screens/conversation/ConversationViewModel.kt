package com.whidpdonk.hadre.presentation.screens.conversation

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whidpdonk.hadre.data.local.entity.MessageEntity
import com.whidpdonk.hadre.data.model.MediaType
import com.whidpdonk.hadre.data.model.User
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.data.repository.ChatRepository
import com.whidpdonk.hadre.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConversationUiState(
    val messages: List<MessageEntity> = emptyList(),
    val otherUser: User? = null,
    val isLoading: Boolean = true,
    val isSending: Boolean = false,
    val replyToMessage: MessageEntity? = null,
    val isOtherUserOnline: Boolean = false,
    val inputText: String = ""
)

@HiltViewModel
class ConversationViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val conversationId: String = checkNotNull(savedStateHandle["conversationId"])
    val otherUserId: String    = checkNotNull(savedStateHandle["otherUserId"])
    val currentUserId: String  = authRepository.currentUserId

    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    init {
        // Start real-time Firestore message sync
        chatRepository.startMessageSync(conversationId)

        // Observe messages from local cache
        viewModelScope.launch {
            chatRepository.observeMessages(conversationId).collect { messages ->
                _uiState.update { it.copy(messages = messages, isLoading = false) }
            }
        }

        // Load other user profile
        viewModelScope.launch {
            userRepository.getUser(otherUserId)?.let { user ->
                _uiState.update { it.copy(otherUser = user) }
            }
        }

        // Mark messages as read when entering conversation
        viewModelScope.launch {
            chatRepository.markAsRead(conversationId)
        }
    }

    fun onInputChanged(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendTextMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isEmpty()) return
        val replyTo = _uiState.value.replyToMessage

        _uiState.update { it.copy(inputText = "", replyToMessage = null) }

        viewModelScope.launch {
            chatRepository.sendTextMessage(
                conversationId = conversationId,
                text           = text,
                replyToMessage = replyTo
            )
        }
    }

    fun sendMedia(uri: Uri, type: MediaType) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true) }
            chatRepository.sendMediaMessage(conversationId, uri, type)
            _uiState.update { it.copy(isSending = false) }
        }
    }

    fun setReplyTo(message: MessageEntity?) {
        _uiState.update { it.copy(replyToMessage = message) }
    }

    fun clearReply() = _uiState.update { it.copy(replyToMessage = null) }

    /** Called when screen becomes visible to restart the Firestore listener */
    fun restartSync() {
        chatRepository.startMessageSync(conversationId)
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch { chatRepository.markAsRead(conversationId) }
    }
}
