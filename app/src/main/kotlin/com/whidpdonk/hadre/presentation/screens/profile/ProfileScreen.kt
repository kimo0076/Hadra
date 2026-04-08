package com.whidpdonk.hadre.presentation.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.whidpdonk.hadre.presentation.components.GlassCard
import com.whidpdonk.hadre.presentation.components.HadreTextField
import com.whidpdonk.hadre.presentation.components.LoadingOverlay
import com.whidpdonk.hadre.presentation.components.PrimaryButton
import com.whidpdonk.hadre.presentation.theme.*

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.uploadAvatar(it) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1A0E3A), BackgroundBase))
                    )
            ) {
                IconButton(
                    onClick  = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopStart)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Rounded.ArrowBackIos, "Back", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }

                if (uiState.isOwnProfile && !uiState.isEditing) {
                    IconButton(
                        onClick  = { viewModel.startEditing() },
                        modifier = Modifier
                            .padding(16.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.3f))
                    ) {
                        Icon(Icons.Rounded.Edit, "Edit", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                Column(
                    modifier            = Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        val user = uiState.user
                        if (user?.photoUrl?.isNotEmpty() == true) {
                            AsyncImage(
                                model              = user.photoUrl,
                                contentDescription = user.name,
                                contentScale       = ContentScale.Crop,
                                modifier           = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, PurplePrimary, CircleShape)
                                    .shadow(12.dp, CircleShape)
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier         = Modifier
                                    .size(90.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(GradientPrimary))
                                    .border(3.dp, PurplePrimary, CircleShape)
                            ) {
                                Text(
                                    (user?.name ?: "?").take(2).uppercase(),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = Color.White, fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        if (uiState.isOwnProfile) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier         = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PurplePrimary)
                                    .border(2.dp, BackgroundBase, CircleShape)
                                    .clickable { avatarPicker.launch("image/*") }
                            ) {
                                Icon(Icons.Rounded.CameraAlt, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            Column(
                modifier            = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(8.dp))

                if (uiState.isEditing) {
                    HadreTextField(
                        value         = uiState.editName,
                        onValueChange = viewModel::onNameChanged,
                        placeholder   = "Your name",
                        leadingIcon   = { Icon(Icons.Rounded.Person, null, tint = TextSecondary) }
                    )
                    Spacer(Modifier.height(12.dp))
                    HadreTextField(
                        value         = uiState.editStatus,
                        onValueChange = viewModel::onStatusChanged,
                        placeholder   = "Status message...",
                        leadingIcon   = { Icon(Icons.Rounded.Info, null, tint = TextSecondary) },
                        singleLine    = false
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick  = { viewModel.cancelEditing() },
                            shape    = RoundedCornerShape(14.dp),
                            colors   = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                            border   = BorderStroke(1.dp, DividerColor),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Cancel") }
                        PrimaryButton(
                            text      = "Save",
                            onClick   = { viewModel.saveProfile() },
                            isLoading = uiState.isSaving,
                            modifier  = Modifier.weight(1f)
                        )
                    }
                } else {
                    Text(
                        uiState.user?.name ?: "",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        uiState.user?.email ?: "",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                    Spacer(Modifier.height(8.dp))
                    if (uiState.user?.status?.isNotEmpty() == true) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceCard)
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                uiState.user!!.status,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                ProfileInfoCard()
            }
        }

        if (uiState.isLoading) LoadingOverlay(true)
    }
}

@Composable
private fun ProfileInfoCard() {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            ProfileInfoRow(Icons.Rounded.Notifications, "Notifications", "Enabled")
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
            ProfileInfoRow(Icons.Rounded.Lock, "Privacy", "Contacts only")
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
            ProfileInfoRow(Icons.Rounded.Info, "About", "Hadre v1.0")
        }
    }
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Text(value, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
    }
}
