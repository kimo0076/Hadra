package com.whidpdonk.hadre.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import com.google.accompanist.systemuicontroller.rememberSystemUiController

private val HadreDarkColorScheme = darkColorScheme(
    primary          = PurplePrimary,
    onPrimary        = TextOnPurple,
    primaryContainer = PurpleContainer,
    onPrimaryContainer = PurpleLight,
    secondary        = BlueAccent,
    onSecondary      = TextOnPurple,
    tertiary         = PurpleLight,
    background       = BackgroundBase,
    onBackground     = TextPrimary,
    surface          = SurfaceCard,
    onSurface        = TextPrimary,
    surfaceVariant   = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline          = DividerColor,
    error            = ErrorRed,
    onError          = Color.White,
    inverseSurface   = TextPrimary,
    inverseOnSurface = BackgroundBase,
)

@Composable
fun HadreTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = HadreDarkColorScheme
    val systemUiController = rememberSystemUiController()

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = BackgroundBase,
            darkIcons = false
        )
        systemUiController.setNavigationBarColor(
            color = SurfaceElevated,
            darkIcons = false
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = HadreTypography,
        shapes = HadreShapes,
        content = content
    )
}

val HadreShapes = Shapes(
    extraSmall  = androidx.compose.foundation.shape.RoundedCornerShape(6),
    small       = androidx.compose.foundation.shape.RoundedCornerShape(10),
    medium      = androidx.compose.foundation.shape.RoundedCornerShape(16),
    large       = androidx.compose.foundation.shape.RoundedCornerShape(22),
    extraLarge  = androidx.compose.foundation.shape.RoundedCornerShape(28),
)
