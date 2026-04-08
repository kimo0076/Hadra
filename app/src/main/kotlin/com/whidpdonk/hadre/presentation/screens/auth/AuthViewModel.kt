package com.whidpdonk.hadre.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.data.repository.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean    = false,
    val isSuccess: Boolean    = false,
    val errorMessage: String? = null,
    val nameError: String?    = null,
    val emailError: String?   = null,
    val passError: String?    = null,
    val confirmError: String? = null,
    val passwordStrength: PasswordStrength = PasswordStrength.NONE
)

enum class PasswordStrength { NONE, WEAK, MEDIUM, STRONG }

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn = authRepository.isLoggedIn

    // ── Sign In ───────────────────────────────────────────────────────────
    fun signIn(email: String, password: String) {
        if (!validateSignIn(email, password)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.signIn(email.trim(), password)) {
                is AuthResult.Success -> {
                    authRepository.updatePresenceOnline()
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is AuthResult.Error -> {
                    // Map Firebase error messages to user-friendly Arabic/English
                    val msg = when {
                        result.message.contains("password", ignoreCase = true) ||
                        result.message.contains("credential", ignoreCase = true) ->
                            "Incorrect email or password."
                        result.message.contains("no user", ignoreCase = true) ||
                        result.message.contains("user not found", ignoreCase = true) ->
                            "No account found with this email."
                        result.message.contains("network", ignoreCase = true) ||
                        result.message.contains("internet", ignoreCase = true) ->
                            "No internet connection. Please try again."
                        result.message.contains("too many", ignoreCase = true) ->
                            "Too many attempts. Try again later."
                        else -> result.message
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            }
        }
    }

    // ── Sign Up ───────────────────────────────────────────────────────────
    fun signUp(name: String, email: String, password: String, confirmPass: String) {
        if (!validateSignUp(name, email, password, confirmPass)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.signUp(name.trim(), email.trim(), password)) {
                is AuthResult.Success -> {
                    authRepository.updatePresenceOnline()
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is AuthResult.Error -> {
                    val msg = when {
                        result.message.contains("email already", ignoreCase = true) ||
                        result.message.contains("already in use", ignoreCase = true) ->
                            "This email is already registered. Please sign in."
                        result.message.contains("network", ignoreCase = true) ->
                            "No internet connection. Please try again."
                        result.message.contains("invalid email", ignoreCase = true) ->
                            "Please enter a valid email address."
                        else -> result.message
                    }
                    _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                }
            }
        }
    }

    // ── Password reset ────────────────────────────────────────────────────
    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val ok = authRepository.sendPasswordReset(email.trim())
            _uiState.update {
                it.copy(
                    isLoading    = false,
                    errorMessage = if (!ok) "Could not send reset email. Check the address." else null,
                    isSuccess    = ok
                )
            }
        }
    }

    // ── Password strength ─────────────────────────────────────────────────
    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(
            passwordStrength = evaluateStrength(password),
            passError = null
        ) }
    }

    private fun evaluateStrength(password: String): PasswordStrength {
        if (password.length < 6) return PasswordStrength.WEAK
        var score = 0
        if (password.length >= 8) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when {
            score >= 3 -> PasswordStrength.STRONG
            score >= 2 -> PasswordStrength.MEDIUM
            else       -> PasswordStrength.WEAK
        }
    }

    fun clearError() = _uiState.update {
        it.copy(errorMessage = null, nameError = null,
            emailError = null, passError = null, confirmError = null)
    }

    // ── Validation ────────────────────────────────────────────────────────
    private fun validateSignIn(email: String, password: String): Boolean {
        val emailErr = when {
            email.isBlank() -> "Email is required"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Invalid email format"
            else -> null
        }
        val passErr = if (password.isEmpty()) "Password is required" else null
        _uiState.update { it.copy(emailError = emailErr, passError = passErr) }
        return emailErr == null && passErr == null
    }

    private fun validateSignUp(
        name: String, email: String,
        pass: String, confirm: String
    ): Boolean {
        val nameErr = when {
            name.isBlank()    -> "Name is required"
            name.length < 2   -> "Name is too short"
            else              -> null
        }
        val emailErr = when {
            email.isBlank() -> "Email is required"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Invalid email format"
            else -> null
        }
        val passErr = when {
            pass.length < 6  -> "Password must be at least 6 characters"
            pass.length < 8  -> "Weak password — consider using 8+ characters"
            else             -> null
        }
        // Confirm password always checked independently
        val confirmErr = when {
            confirm.isEmpty()  -> "Please confirm your password"
            pass != confirm    -> "Passwords do not match"
            else               -> null
        }
        _uiState.update {
            it.copy(
                nameError    = nameErr,
                emailError   = emailErr,
                passError    = passErr,
                confirmError = confirmErr
            )
        }
        return nameErr == null && emailErr == null && passErr == null && confirmErr == null
    }
}
