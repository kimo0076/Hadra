package com.whidpdonk.hadre.presentation.screens.splash

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.presentation.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    authRepository: AuthRepository,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    // Animations
    var logoVisible    by remember { mutableStateOf(false) }
    var taglineVisible by remember { mutableStateOf(false) }
    var dotsVisible    by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue    = if (logoVisible) 1f else 0.4f,
        animationSpec  = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label          = "logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue   = if (logoVisible) 1f else 0f,
        animationSpec = tween(600),
        label         = "logo_alpha"
    )

    LaunchedEffect(Unit) {
        delay(200); logoVisible    = true
        delay(500); taglineVisible = true
        delay(400); dotsVisible    = true
        delay(900)
        if (authRepository.isLoggedIn) onNavigateToHome()
        else onNavigateToLogin()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1A0E3A), BackgroundBase))
            ),
        contentAlignment = Alignment.Center
    ) {
        // Background glow orbs
        GlowOrb(offset = Offset(0.2f, 0.2f), color = PurplePrimary.copy(alpha = 0.15f), size = 300.dp)
        GlowOrb(offset = Offset(0.8f, 0.7f), color = BlueAccent.copy(alpha = 0.10f),   size = 250.dp)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // ── Logo ─────────────────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier
                    .size(100.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .background(
                        Brush.linearGradient(GradientPrimary),
                        CircleShape
                    )
                    .shadow(24.dp, CircleShape)
            ) {
                Text("H", style = MaterialTheme.typography.displayMedium.copy(
                    color      = Color.White,
                    fontWeight = FontWeight.ExtraBold
                ))
            }

            Spacer(Modifier.height(28.dp))

            // ── App name ──────────────────────────────────────────────
            AnimatedVisibility(
                visible = logoVisible,
                enter   = fadeIn(tween(500)) + slideInVertically { it / 3 }
            ) {
                Text(
                    text  = "Hadre",
                    style = MaterialTheme.typography.displayMedium.copy(
                        color      = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            // ── Tagline ───────────────────────────────────────────────
            AnimatedVisibility(
                visible = taglineVisible,
                enter   = fadeIn(tween(600))
            ) {
                Text(
                    text  = "Talk. Connect. Be Present.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }

            Spacer(Modifier.height(64.dp))

            // ── Loading indicator ─────────────────────────────────────
            AnimatedVisibility(visible = dotsVisible, enter = fadeIn()) {
                CircularProgressIndicator(
                    color       = PurplePrimary.copy(alpha = 0.6f),
                    strokeWidth = 2.dp,
                    modifier    = Modifier.size(28.dp)
                )
            }
        }

        // ── Bottom watermark ─────────────────────────────────────────
        Text(
            text     = "v1.0",
            style    = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}

@Composable
private fun GlowOrb(offset: Offset, color: Color, size: Dp) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(
                    x = (maxWidth  * offset.x) - size / 2,
                    y = (maxHeight * offset.y) - size / 2
                )
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(color, Color.Transparent)
                    ),
                    shape = CircleShape
                )
        )
    }
}
