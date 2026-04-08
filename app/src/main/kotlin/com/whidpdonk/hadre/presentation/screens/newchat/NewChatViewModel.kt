package com.whidpdonk.hadre.presentation.screens.newchat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whidpdonk.hadre.data.model.User
import com.whidpdonk.hadre.data.remote.FirestoreService
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.data.repository.ChatRepository
import com.whidpdonk.hadre.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NewChatUiState(
    val searchQuery: String         = "",
    val searchResults: List<User>   = emptyList(),
    val isSearching: Boolean        = false,
    val hasSearched: Boolean        = false,      // true after first search attempt
    val openConversationId: String? = null,
    val openOtherUserId: String?    = null,
    val errorMessage: String?       = null
)

// ─────────────────────────────────────────────────────────────────────────────
// Privacy model: users MUST search — no list shown by default
// Search hits Firestore prefix-match on name or exact email
// ─────────────────────────────────────────────────────────────────────────────
@HiltViewModel
class NewChatViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
    private val firestoreService: FirestoreService
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewChatUiState())
    val uiState: StateFlow<NewChatUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, errorMessage = null) }

        // Cancel previous debounce
        searchJob?.cancel()

        if (query.trim().length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), hasSearched = false, isSearching = false) }
            return
        }

        // Debounce 400ms then search Firestore
        searchJob = viewModelScope.launch {
            delay(400)
            _uiState.update { it.copy(isSearching = true) }
            try {
                val currentUid = authRepository.currentUserId
                val results = firestoreService.searchUsers(query.trim())
                    .filter { it.uid != currentUid }
                _uiState.update {
                    it.copy(
                        searchResults = results,
                        isSearching   = false,
                        hasSearched   = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSearching  = false,
                        hasSearched  = true,
                        errorMessage = "Search failed. Check your connection."
                    )
                }
            }
        }
    }

    fun startChat(otherUser: User) {
        viewModelScope.launch {
            val currentUser = userRepository.getCurrentUser() ?: return@launch
            val conversation = chatRepository.getOrCreateConversation(currentUser, otherUser)
            _uiState.update {
                it.copy(
                    openConversationId = conversation.id,
                    openOtherUserId    = otherUser.uid
                )
            }
        }
    }
}
