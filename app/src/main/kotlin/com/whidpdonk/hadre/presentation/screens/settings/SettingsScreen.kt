package com.whidpdonk.hadre.presentation.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.presentation.components.GlassCard
import com.whidpdonk.hadre.presentation.components.HadreTopBar
import com.whidpdonk.hadre.presentation.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────
data class SettingsUiState(
    val notificationsEnabled: Boolean = true,
    val messagePreview: Boolean       = true,
    val soundEnabled: Boolean         = true,
    val vibrationEnabled: Boolean     = true,
    val readReceipts: Boolean         = true,
    val onlineStatus: Boolean         = true,
    val mediaAutoDownload: Boolean    = true,
    val appVersion: String            = "1.0.0"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun toggle(field: String) {
        _uiState.update { s ->
            when (field) {
                "notifications" -> s.copy(notificationsEnabled = !s.notificationsEnabled)
                "preview"       -> s.copy(messagePreview       = !s.messagePreview)
                "sound"         -> s.copy(soundEnabled         = !s.soundEnabled)
                "vibration"     -> s.copy(vibrationEnabled     = !s.vibrationEnabled)
                "readReceipts"  -> s.copy(readReceipts         = !s.readReceipts)
                "onlineStatus"  -> s.copy(onlineStatus         = !s.onlineStatus)
                "autoDownload"  -> s.copy(mediaAutoDownload    = !s.mediaAutoDownload)
                else            -> s
            }
        }
    }

    fun signOut() = viewModelScope.launch { authRepository.signOut() }
}

// ─────────────────────────────────────────────────────────────────────────────
// Screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onSignedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = BackgroundBase,
        topBar = { HadreTopBar(title = "Settings", showBack = true, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // ── Notifications ────────────────────────────────────────────
            SettingsSection(title = "Notifications") {
                SettingsToggleRow(Icons.Rounded.Notifications, "Push Notifications",
                    uiState.notificationsEnabled) { viewModel.toggle("notifications") }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.Preview, "Message Preview",
                    uiState.messagePreview) { viewModel.toggle("preview") }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.VolumeUp, "Sound",
                    uiState.soundEnabled) { viewModel.toggle("sound") }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.Vibration, "Vibration",
                    uiState.vibrationEnabled) { viewModel.toggle("vibration") }
            }

            Spacer(Modifier.height(16.dp))

            // ── Privacy ──────────────────────────────────────────────────
            SettingsSection(title = "Privacy") {
                SettingsToggleRow(Icons.Rounded.DoneAll, "Read Receipts",
                    uiState.readReceipts) { viewModel.toggle("readReceipts") }
                SettingsDivider()
                SettingsToggleRow(Icons.Rounded.Circle, "Show Online Status",
                    uiState.onlineStatus) { viewModel.toggle("onlineStatus") }
            }

            Spacer(Modifier.height(16.dp))

            // ── Media & Storage ──────────────────────────────────────────
            SettingsSection(title = "Media & Storage") {
                SettingsToggleRow(Icons.Rounded.Download, "Auto-download Media",
                    uiState.mediaAutoDownload) { viewModel.toggle("autoDownload") }
                SettingsDivider()
                SettingsNavRow(Icons.Rounded.DeleteSweep, "Clear Cache", onClick = {})
            }

            Spacer(Modifier.height(16.dp))

            // ── About ────────────────────────────────────────────────────
            SettingsSection(title = "About") {
                SettingsNavRow(Icons.Rounded.Info, "App Version", value = uiState.appVersion, onClick = {})
                SettingsDivider()
                SettingsNavRow(Icons.Rounded.Policy, "Privacy Policy", onClick = {})
                SettingsDivider()
                SettingsNavRow(Icons.Rounded.Description, "Terms of Service", onClick = {})
            }

            Spacer(Modifier.height(24.dp))

            // ── Sign Out ─────────────────────────────────────────────────
            OutlinedButton(
                onClick  = { viewModel.signOut(); onSignedOut() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(16.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                border   = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Rounded.Logout, null, tint = ErrorRed)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = ErrorRed, style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        text     = title.uppercase(),
        style    = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
        Column(content = content)
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(modifier = Modifier.padding(start = 52.dp), color = DividerColor, thickness = 0.5.dp)
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked         = checked,
            onCheckedChange = { onToggle() },
            colors          = SwitchDefaults.colors(
                checkedThumbColor   = Color.White,
                checkedTrackColor   = PurplePrimary,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = SurfaceElevated
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    label: String,
    value: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (value.isNotEmpty()) {
                Text(value, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                Spacer(Modifier.width(4.dp))
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = TextTertiary, modifier = Modifier.size(18.dp))
        }
    }
}
