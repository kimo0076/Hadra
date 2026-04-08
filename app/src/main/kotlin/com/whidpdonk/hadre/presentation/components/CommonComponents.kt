package com.whidpdonk.hadre.presentation.components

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.whidpdonk.hadre.presentation.theme.*

// ─────────────────────────────────────────────────────────────────────────────
// CircularAvatar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun CircularAvatar(
    imageUrl: String,
    name: String,
    size: Dp = 48.dp,
    isOnline: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size + if (isOnline) 4.dp else 0.dp)) {
        if (imageUrl.isNotEmpty()) {
            AsyncImage(
                model         = imageUrl,
                contentDescription = name,
                contentScale  = ContentScale.Crop,
                modifier      = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .border(1.5.dp, BorderGlass, CircleShape)
            )
        } else {
            // Gradient fallback with initials
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = GradientPrimary
                        )
                    )
                    .border(1.5.dp, BorderGlass, CircleShape)
            ) {
                Text(
                    text  = name.take(2).uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color      = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize   = (size.value * 0.28).sp
                    )
                )
            }
        }

        // Online status dot
        if (isOnline) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
                    .border(2.dp, BackgroundBase, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HadreTopBar - reusable top app bar
// ─────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HadreTopBar(
    title: String,
    subtitle: String = "",
    avatarUrl: String = "",
    showBack: Boolean = false,
    onBack: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (avatarUrl.isNotEmpty() || subtitle.isNotEmpty()) {
                    CircularAvatar(
                        imageUrl = avatarUrl,
                        name     = title,
                        size     = 36.dp,
                        isOnline = subtitle == "online"
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Column {
                    Text(
                        text  = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text  = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (subtitle == "online") OnlineGreen else TextSecondary
                            )
                        )
                    }
                }
            }
        },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Rounded.ArrowBackIos,
                        contentDescription = "Back",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor    = SurfaceElevated.copy(alpha = 0.95f),
            titleContentColor = TextPrimary,
            actionIconContentColor = TextSecondary
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// GlassCard – glassmorphism container
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(SurfaceCard.copy(alpha = 0.7f))
            .border(
                width = 1.dp,
                color = BorderGlass,
                shape = RoundedCornerShape(cornerRadius)
            )
    ) {
        content()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// HadreTextField – styled input field
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun HadreTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorText: String = "",
    singleLine: Boolean = true
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value         = value,
            onValueChange = onValueChange,
            placeholder   = {
                Text(placeholder, color = TextTertiary,
                    style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon   = leadingIcon,
            trailingIcon  = trailingIcon,
            isError       = isError,
            singleLine    = singleLine,
            visualTransformation = if (isPassword)
                androidx.compose.ui.text.input.PasswordVisualTransformation()
            else
                androidx.compose.ui.text.input.VisualTransformation.None,
            shape         = RoundedCornerShape(16.dp),
            colors        = OutlinedTextFieldDefaults.colors(
                focusedTextColor       = TextPrimary,
                unfocusedTextColor     = TextPrimary,
                focusedContainerColor  = SurfaceCard,
                unfocusedContainerColor = SurfaceCard,
                focusedBorderColor     = PurplePrimary,
                unfocusedBorderColor   = DividerColor,
                errorBorderColor       = ErrorRed,
                cursorColor            = PurplePrimary,
                focusedLeadingIconColor  = PurplePrimary,
                unfocusedLeadingIconColor = TextSecondary,
            ),
            modifier      = Modifier.fillMaxWidth(),
            textStyle     = MaterialTheme.typography.bodyMedium
        )
        if (isError && errorText.isNotEmpty()) {
            Text(
                text     = errorText,
                color    = ErrorRed,
                style    = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// PrimaryButton
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick  = onClick,
        enabled  = enabled && !isLoading,
        shape    = RoundedCornerShape(16.dp),
        colors   = ButtonDefaults.buttonColors(
            containerColor         = PurplePrimary,
            contentColor           = Color.White,
            disabledContainerColor = PurplePrimary.copy(alpha = 0.4f),
            disabledContentColor   = Color.White.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .height(54.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp))
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier  = Modifier.size(22.dp),
                color     = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(text, style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// LoadingOverlay
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun LoadingOverlay(isVisible: Boolean) {
    AnimatedVisibility(
        visible = isVisible,
        enter   = fadeIn(),
        exit    = fadeOut()
    ) {
        Box(
            modifier          = Modifier
                .fillMaxSize()
                .background(BackgroundBase.copy(alpha = 0.6f)),
            contentAlignment  = Alignment.Center
        ) {
            CircularProgressIndicator(color = PurplePrimary)
        }
    }
}
