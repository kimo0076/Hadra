package com.whidpdonk.hadre.presentation.theme

import androidx.compose.ui.graphics.Color

// ── Brand ─────────────────────────────────────────────────────────────────────
val PurplePrimary    = Color(0xFF7B5EA7)   // Soft violet – primary action
val PurpleLight      = Color(0xFF9D6FE8)   // Lighter variant
val BlueAccent       = Color(0xFF4B7BE8)   // Cool blue accent
val PurpleGlow       = Color(0xFF6A4BCC)   // Deeper glow
val PurpleContainer  = Color(0xFF2E1F5E)   // Container background

// ── Backgrounds ───────────────────────────────────────────────────────────────
val BackgroundDeep   = Color(0xFF080A18)   // Deepest background
val BackgroundBase   = Color(0xFF0D0F1F)   // Main background
val SurfaceCard      = Color(0xFF131628)   // Card surface
val SurfaceElevated  = Color(0xFF1A1D35)   // Elevated surface / bottom bar
val GlassOverlay     = Color(0x1AFFFFFF)   // Glassmorphism overlay

// ── Messages ──────────────────────────────────────────────────────────────────
val SentBubbleStart  = Color(0xFF6B42C8)   // Gradient start – sent
val SentBubbleEnd    = Color(0xFF4B7BE8)   // Gradient end – sent
val ReceivedBubble   = Color(0xFF1C2040)   // Received bubble solid

// ── Text ──────────────────────────────────────────────────────────────────────
val TextPrimary      = Color(0xFFF0F0F8)   // Main text
val TextSecondary    = Color(0xFF8B8BAE)   // Subtitle / hint
val TextTertiary     = Color(0xFF5A5A7A)   // Placeholder / muted
val TextOnPurple     = Color(0xFFFFFFFF)   // Text on purple surfaces

// ── Dividers & Borders ────────────────────────────────────────────────────────
val DividerColor     = Color(0xFF1E2240)
val BorderGlass      = Color(0x26FFFFFF)   // Subtle glass border

// ── Status ────────────────────────────────────────────────────────────────────
val OnlineGreen      = Color(0xFF3DDC84)
val AwayOrange       = Color(0xFFFFAB40)
val ErrorRed         = Color(0xFFCF6679)
val SuccessGreen     = Color(0xFF4CAF82)

// ── Gradients (used in Brush.linearGradient) ──────────────────────────────────
val GradientPrimary  = listOf(SentBubbleStart, SentBubbleEnd)
val GradientSurface  = listOf(SurfaceCard, BackgroundBase)
val GradientHero     = listOf(Color(0xFF1A0E3A), Color(0xFF0D0F1F))
