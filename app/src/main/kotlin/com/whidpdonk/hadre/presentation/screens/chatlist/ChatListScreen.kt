package com.whidpdonk.hadre.presentation.screens.chatlist

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.whidpdonk.hadre.presentation.components.*
import com.whidpdonk.hadre.presentation.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    viewModel: ChatListViewModel,
    onConversationClick: (conversationId: String, otherUserId: String) -> Unit,
    onNewChatClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    // Restart sync every time this screen is composed (e.g. after back navigation)
    LaunchedEffect(Unit) { viewModel.onResume() }

    Scaffold(
        containerColor = BackgroundBase,
        topBar = {
            Surface(
                color    = SurfaceElevated.copy(alpha = 0.95f),
                shadowElevation = 0.dp,
                tonalElevation  = 0.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Avatar + greeting
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularAvatar(
                                imageUrl = uiState.currentUserPhoto,
                                name     = uiState.currentUserName,
                                size     = 38.dp,
                                modifier = Modifier.clickable { onProfileClick() }
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Hadre",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    "${uiState.conversations.size} conversations",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                )
                            }
                        }

                        // Actions
                        Row {
                            IconButton(onClick = onNewChatClick) {
                                Icon(
                                    Icons.Rounded.EditNote, "New chat",
                                    tint = TextPrimary, modifier = Modifier.size(24.dp)
                                )
                            }
                            Box {
                                IconButton(onClick = { showMenu = !showMenu }) {
                                    Icon(
                                        Icons.Rounded.MoreVert, "Menu",
                                        tint = TextPrimary, modifier = Modifier.size(22.dp)
                                    )
                                }
                                DropdownMenu(
                                    expanded        = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    modifier        = Modifier.background(SurfaceCard)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Profile", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Rounded.Person, null, tint = TextSecondary) },
                                        onClick = { showMenu = false; onProfileClick() }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Settings", color = TextPrimary) },
                                        leadingIcon = { Icon(Icons.Rounded.Settings, null, tint = TextSecondary) },
                                        onClick = { showMenu = false; onSettingsClick() }
                                    )
                                    Divider(color = DividerColor)
                                    DropdownMenuItem(
                                        text = { Text("Sign Out", color = ErrorRed) },
                                        leadingIcon = { Icon(Icons.Rounded.Logout, null, tint = ErrorRed) },
                                        onClick = { showMenu = false; viewModel.signOut() }
                                    )
                                }
                            }
                        }
                    }

                    // Search bar (decorative / future)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceCard)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Search, "Search",
                                tint = TextTertiary, modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Search conversations...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick          = onNewChatClick,
                containerColor   = PurplePrimary,
                contentColor     = Color.White,
                shape            = CircleShape,
                modifier         = Modifier.shadow(16.dp, CircleShape)
            ) {
                Icon(Icons.Rounded.Edit, "New Chat", modifier = Modifier.size(22.dp))
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                // Skeleton loading
                Column(modifier = Modifier.fillMaxSize()) {
                    repeat(7) { SkeletonConversationItem() }
                }
            } else if (uiState.conversations.isEmpty()) {
                // Empty state
                EmptyChatsState(onNewChatClick = onNewChatClick)
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(
                        items = uiState.conversations,
                        key   = { it.id }
                    ) { conversation ->
                        ConversationItem(
                            conversation = conversation,
                            isOnline     = false, // TODO: observe presence
                            onClick      = {
                                onConversationClick(conversation.id, conversation.otherUserId)
                            }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun EmptyChatsState(onNewChatClick: () -> Unit) {
    Column(
        modifier             = Modifier.fillMaxSize(),
        horizontalAlignment  = Alignment.CenterHorizontally,
        verticalArrangement  = Arrangement.Center
    ) {
        // Glowing icon
        Box(
            contentAlignment = Alignment.Center,
            modifier         = Modifier
                .size(96.dp)
                .background(
                    Brush.radialGradient(listOf(PurplePrimary.copy(0.2f), Color.Transparent)),
                    CircleShape
                )
        ) {
            Icon(
                Icons.Rounded.Forum, null,
                tint     = PurplePrimary,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text("No conversations yet", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "Start a new chat to connect",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
        Spacer(Modifier.height(28.dp))
        PrimaryButton(
            text    = "  Start Chatting",
            onClick = onNewChatClick,
            modifier = Modifier.width(200.dp)
        )
    }
}

@Composable
private fun SkeletonConversationItem() {
    val shimmerBrush = Brush.linearGradient(
        listOf(SurfaceCard, SurfaceElevated, SurfaceCard),
        start = Offset(0f, 0f), end = Offset(400f, 0f)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(shimmerBrush))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Box(Modifier.fillMaxWidth(0.5f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(shimmerBrush))
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth(0.8f).height(11.dp).clip(RoundedCornerShape(6.dp)).background(shimmerBrush))
        }
    }
}
