package com.whidpdonk.hadre.presentation.screens.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.whidpdonk.hadre.presentation.components.*
import com.whidpdonk.hadre.presentation.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// Login Screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToSignUp: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) { if (uiState.isSuccess) onNavigateToHome() }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundBase)) {
        // Glow orbs
        Box(
            modifier = Modifier.size(400.dp).offset(x = (-80).dp, y = (-100).dp)
                .background(brush = Brush.radialGradient(listOf(PurplePrimary.copy(alpha = 0.14f), Color.Transparent)), shape = CircleShape)
        )
        Box(
            modifier = Modifier.size(300.dp).align(Alignment.BottomEnd).offset(x = 60.dp, y = 80.dp)
                .background(brush = Brush.radialGradient(listOf(BlueAccent.copy(alpha = 0.10f), Color.Transparent)), shape = CircleShape)
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(80.dp))

            // Logo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp)
                    .background(Brush.linearGradient(GradientPrimary), CircleShape)
                    .shadow(16.dp, CircleShape)
            ) {
                Text("H", style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color.White, fontWeight = FontWeight.ExtraBold
                ))
            }

            Spacer(Modifier.height(24.dp))
            Text("Welcome back", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(6.dp))
            Text("Sign in to continue",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
            Spacer(Modifier.height(40.dp))

            HadreTextField(
                value = email, onValueChange = { email = it; viewModel.clearError() },
                placeholder = "Email address",
                leadingIcon = { Icon(Icons.Rounded.Email, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                isError = uiState.emailError != null, errorText = uiState.emailError ?: ""
            )
            Spacer(Modifier.height(14.dp))

            HadreTextField(
                value = password, onValueChange = { password = it; viewModel.clearError() },
                placeholder = "Password",
                leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    IconButton(onClick = { showPass = !showPass }) {
                        Icon(if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                },
                isPassword = !showPass,
                isError = uiState.passError != null, errorText = uiState.passError ?: ""
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                TextButton(onClick = { showResetDialog = true }) {
                    Text("Forgot password?",
                        style = MaterialTheme.typography.labelMedium.copy(color = PurpleLight))
                }
            }

            AnimatedVisibility(visible = uiState.errorMessage != null) {
                Column {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ErrorRed.copy(alpha = 0.12f))
                            .border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(uiState.errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            PrimaryButton(
                text = "Sign In", onClick = { viewModel.signIn(email, password) },
                isLoading = uiState.isLoading, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(28.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = DividerColor)
                Text("  or  ", style = MaterialTheme.typography.labelMedium.copy(color = TextTertiary))
                HorizontalDivider(modifier = Modifier.weight(1f), color = DividerColor)
            }
            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                TextButton(onClick = onNavigateToSignUp, contentPadding = PaddingValues(0.dp)) {
                    Text("Sign Up", style = MaterialTheme.typography.bodyMedium.copy(
                        color = PurpleLight, fontWeight = FontWeight.SemiBold))
                }
            }
            Spacer(Modifier.height(40.dp))
        }

        LoadingOverlay(isVisible = uiState.isLoading)
    }

    if (showResetDialog) {
        var resetEmail by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = SurfaceCard,
            title = { Text("Reset Password", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column {
                    Text("Enter your email to receive a reset link.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                    Spacer(Modifier.height(16.dp))
                    HadreTextField(value = resetEmail, onValueChange = { resetEmail = it },
                        placeholder = "Email address")
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.sendPasswordReset(resetEmail); showResetDialog = false }) {
                    Text("Send", color = PurpleLight)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Sign Up Screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val uiState     by viewModel.uiState.collectAsState()
    var name        by remember { mutableStateOf("") }
    var email       by remember { mutableStateOf("") }
    var password    by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var showPass    by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isSuccess) { if (uiState.isSuccess) onNavigateToHome() }

    Box(modifier = Modifier.fillMaxSize().background(BackgroundBase)) {
        Box(
            modifier = Modifier.size(350.dp).align(Alignment.TopEnd).offset(x = 80.dp, y = (-60).dp)
                .background(brush = Brush.radialGradient(listOf(BlueAccent.copy(alpha = 0.10f), Color.Transparent)), shape = CircleShape)
        )

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(64.dp))
            Text("Create Account", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(6.dp))
            Text("Join Hadre and start chatting",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
            Spacer(Modifier.height(36.dp))

            // Name
            HadreTextField(
                value = name, onValueChange = { name = it; viewModel.clearError() },
                placeholder = "Full name",
                leadingIcon = { Icon(Icons.Rounded.Person, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                isError = uiState.nameError != null, errorText = uiState.nameError ?: ""
            )
            Spacer(Modifier.height(14.dp))

            // Email
            HadreTextField(
                value = email, onValueChange = { email = it; viewModel.clearError() },
                placeholder = "Email address",
                leadingIcon = { Icon(Icons.Rounded.Email, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                isError = uiState.emailError != null, errorText = uiState.emailError ?: ""
            )
            Spacer(Modifier.height(14.dp))

            // Password
            HadreTextField(
                value = password,
                onValueChange = { password = it; viewModel.onPasswordChanged(it) },
                placeholder = "Password (min 8 characters)",
                leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    IconButton(onClick = { showPass = !showPass }) {
                        Icon(if (showPass) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    }
                },
                isPassword = !showPass,
                isError = uiState.passError != null, errorText = uiState.passError ?: ""
            )

            // Password strength indicator
            if (password.isNotEmpty()) {
                PasswordStrengthBar(strength = uiState.passwordStrength)
                Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(14.dp))

            // Confirm password
            HadreTextField(
                value = confirmPass,
                onValueChange = { confirmPass = it; viewModel.clearError() },
                placeholder = "Confirm password",
                leadingIcon = { Icon(Icons.Rounded.LockOpen, null, tint = TextSecondary, modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    // Show match indicator
                    if (confirmPass.isNotEmpty()) {
                        Icon(
                            if (password == confirmPass) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            null,
                            tint = if (password == confirmPass) SuccessGreen else ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                isPassword = !showPass,
                isError = uiState.confirmError != null, errorText = uiState.confirmError ?: ""
            )

            Spacer(Modifier.height(8.dp))

            AnimatedVisibility(visible = uiState.errorMessage != null) {
                Column {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ErrorRed.copy(alpha = 0.12f))
                            .border(1.dp, ErrorRed.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ErrorOutline, null,
                                tint = ErrorRed, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(uiState.errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            PrimaryButton(
                text = "Create Account",
                onClick = { viewModel.signUp(name, email, password, confirmPass) },
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))
            Text(
                "By signing up, you agree to our Terms of Service and Privacy Policy",
                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Already have an account? ",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                TextButton(onClick = onNavigateToLogin, contentPadding = PaddingValues(0.dp)) {
                    Text("Sign In", style = MaterialTheme.typography.bodyMedium.copy(
                        color = PurpleLight, fontWeight = FontWeight.SemiBold))
                }
            }
            Spacer(Modifier.height(40.dp))
        }

        LoadingOverlay(isVisible = uiState.isLoading)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Password Strength Bar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun PasswordStrengthBar(strength: PasswordStrength) {
    val (color, label, filled) = when (strength) {
        PasswordStrength.WEAK   -> Triple(ErrorRed, "Weak", 1)
        PasswordStrength.MEDIUM -> Triple(AwayOrange, "Medium", 2)
        PasswordStrength.STRONG -> Triple(SuccessGreen, "Strong", 3)
        PasswordStrength.NONE   -> Triple(DividerColor, "", 0)
    }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < filled) color else DividerColor)
                )
            }
        }
        if (label.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = color))
        }
    }
}
