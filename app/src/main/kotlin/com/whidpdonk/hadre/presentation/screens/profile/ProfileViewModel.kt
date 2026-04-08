package com.whidpdonk.hadre.presentation.screens.profile

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whidpdonk.hadre.data.model.User
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User?           = null,
    val isOwnProfile: Boolean = false,
    val isEditing: Boolean    = false,
    val isLoading: Boolean    = true,
    val isSaving: Boolean     = false,
    val editName: String      = "",
    val editStatus: String    = "",
    val errorMessage: String? = null,
    val saveSuccess: Boolean  = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val uid: String = savedStateHandle["uid"] ?: "me"

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { loadProfile() }

    private fun loadProfile() {
        viewModelScope.launch {
            val currentUid = authRepository.currentUserId
            val targetUid  = if (uid == "me") currentUid else uid
            val isOwn      = targetUid == currentUid
            val user       = userRepository.getUser(targetUid)
            _uiState.update {
                it.copy(
                    user         = user,
                    isOwnProfile = isOwn,
                    isLoading    = false,
                    editName     = user?.name   ?: "",
                    editStatus   = user?.status ?: ""
                )
            }
        }
    }

    fun startEditing()  = _uiState.update { it.copy(isEditing = true) }
    fun cancelEditing() = _uiState.update {
        it.copy(isEditing = false, editName = it.user?.name ?: "", editStatus = it.user?.status ?: "")
    }

    fun onNameChanged(v: String)   = _uiState.update { it.copy(editName = v) }
    fun onStatusChanged(v: String) = _uiState.update { it.copy(editStatus = v) }

    fun saveProfile() {
        val name   = _uiState.value.editName.trim()
        val status = _uiState.value.editStatus.trim()
        if (name.isEmpty()) { _uiState.update { it.copy(errorMessage = "Name can't be empty") }; return }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                userRepository.updateProfile(name, status)
                _uiState.update {
                    it.copy(isSaving = false, isEditing = false, saveSuccess = true,
                        user = it.user?.copy(name = name, status = status))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }

    fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val newUrl = userRepository.updateAvatar(uri)
                _uiState.update { it.copy(isSaving = false, user = it.user?.copy(photoUrl = newUrl)) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = e.message) }
            }
        }
    }
}
