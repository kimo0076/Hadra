package com.whidpdonk.hadre.presentation.navigation

// ─────────────────────────────────────────────────────────────────────────────
// Sealed class defining all destinations
// ─────────────────────────────────────────────────────────────────────────────
sealed class Screen(val route: String) {
    object Splash       : Screen("splash")
    object Login        : Screen("login")
    object SignUp       : Screen("sign_up")
    object ChatList     : Screen("chat_list")
    object Conversation : Screen("conversation/{conversationId}/{otherUserId}") {
        fun createRoute(conversationId: String, otherUserId: String) =
            "conversation/$conversationId/$otherUserId"
    }
    object NewChat      : Screen("new_chat")
    object Profile      : Screen("profile/{uid}") {
        fun createRoute(uid: String) = "profile/$uid"
        fun selfRoute()              = "profile/me"
    }
    object Settings     : Screen("settings")
}
