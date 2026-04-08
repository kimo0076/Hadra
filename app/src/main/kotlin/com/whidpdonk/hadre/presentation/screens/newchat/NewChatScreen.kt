package com.whidpdonk.hadre.presentation.screens.newchat

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.whidpdonk.hadre.data.model.User
import com.whidpdonk.hadre.presentation.components.CircularAvatar
import com.whidpdonk.hadre.presentation.components.HadreTopBar
import com.whidpdonk.hadre.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewChatScreen(
    viewModel: NewChatViewModel,
    onBack: () -> Unit,
    onConversationOpened: (conversationId: String, otherUserId: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.openConversationId) {
        val convId      = uiState.openConversationId ?: return@LaunchedEffect
        val otherUserId = uiState.openOtherUserId    ?: return@LaunchedEffect
        onConversationOpened(convId, otherUserId)
    }

    Scaffold(
        containerColor = BackgroundBase,
        topBar = { HadreTopBar(title = "New Chat", showBack = true, onBack = onBack) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // ── Search bar ────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceCard)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (uiState.searchQuery.isEmpty()) {
                        Text("Search by name or email...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary))
                    }
                    BasicTextField(
                        value         = uiState.searchQuery,
                        onValueChange = viewModel::onSearchChanged,
                        textStyle     = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                        singleLine    = true,
                        cursorBrush   = SolidColor(PurplePrimary),
                        modifier      = Modifier.fillMaxWidth()
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchChanged("") }, modifier = Modifier.size(20.dp)) {
                        Icon(Icons.Rounded.Close, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // ── Content area ──────────────────────────────────────────────
            when {
                // Searching spinner
                uiState.isSearching -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PurplePrimary)
                    }
                }

                // Initial state - prompt to search
                !uiState.hasSearched && uiState.searchQuery.length < 2 -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(80.dp)
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                            listOf(PurplePrimary.copy(0.2f), Color.Transparent)
                                        ),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(Icons.Rounded.PersonSearch, null,
                                    tint = PurplePrimary, modifier = Modifier.size(36.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("Find People",
                                style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Search by name or email to start a conversation. Type at least 2 characters.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Error
                uiState.errorMessage != null -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.WifiOff, null,
                                tint = TextTertiary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text(uiState.errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                textAlign = TextAlign.Center)
                        }
                    }
                }

                // No results
                uiState.hasSearched && uiState.searchResults.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.SearchOff, null,
                                tint = TextTertiary, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("No users found for \"${uiState.searchQuery}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text("Try searching by full name or exact email",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary),
                                textAlign = TextAlign.Center)
                        }
                    }
                }

                // Results list
                else -> {
                    Text(
                        "${uiState.searchResults.size} result${if (uiState.searchResults.size != 1) "s" else ""}",
                        style = MaterialTheme.typography.labelMedium.copy(color = TextTertiary),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.searchResults, key = { it.uid }) { user ->
                            UserResultRow(user = user, onClick = { viewModel.startChat(user) })
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserResultRow(user: User, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularAvatar(
            imageUrl = user.photoUrl,
            name     = user.name,
            size     = 48.dp,
            isOnline = user.presence.name == "ONLINE"
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(user.name, style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(
                user.status.ifEmpty { user.email },
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = TextTertiary, modifier = Modifier.size(18.dp))
    }
    HorizontalDivider(modifier = Modifier.padding(start = 76.dp), color = DividerColor, thickness = 0.5.dp)
}
