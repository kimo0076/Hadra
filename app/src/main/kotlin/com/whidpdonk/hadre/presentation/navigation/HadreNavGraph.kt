package com.whidpdonk.hadre.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.*
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.presentation.screens.auth.LoginScreen
import com.whidpdonk.hadre.presentation.screens.auth.SignUpScreen
import com.whidpdonk.hadre.presentation.screens.chatlist.ChatListScreen
import com.whidpdonk.hadre.presentation.screens.conversation.ConversationScreen
import com.whidpdonk.hadre.presentation.screens.newchat.NewChatScreen
import com.whidpdonk.hadre.presentation.screens.profile.ProfileScreen
import com.whidpdonk.hadre.presentation.screens.settings.SettingsScreen
import com.whidpdonk.hadre.presentation.screens.splash.SplashScreen

@Composable
fun HadreNavGraph(
    navController: NavHostController,
    authRepository: AuthRepository
) {
    NavHost(
        navController    = navController,
        startDestination = Screen.Splash.route,
        enterTransition  = { slideInHorizontally(tween(300)) { it / 5 } + fadeIn(tween(250)) },
        exitTransition   = { slideOutHorizontally(tween(300)) { -it / 5 } + fadeOut(tween(200)) },
        popEnterTransition = { slideInHorizontally(tween(300)) { -it / 5 } + fadeIn(tween(250)) },
        popExitTransition  = { slideOutHorizontally(tween(300)) { it / 5 } + fadeOut(tween(200)) }
    ) {

        // ── Splash ────────────────────────────────────────────────────────
        composable(Screen.Splash.route) {
            SplashScreen(
                authRepository   = authRepository,
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.ChatList.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Login ─────────────────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel         = hiltViewModel(),
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                onNavigateToHome  = {
                    navController.navigate(Screen.ChatList.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ── Sign Up ───────────────────────────────────────────────────────
        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel         = hiltViewModel(),
                onNavigateToLogin = { navController.popBackStack() },
                onNavigateToHome  = {
                    navController.navigate(Screen.ChatList.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ── Chat List ─────────────────────────────────────────────────────
        composable(Screen.ChatList.route) {
            ChatListScreen(
                viewModel           = hiltViewModel(),
                onConversationClick = { convId, otherUid ->
                    navController.navigate(
                        Screen.Conversation.createRoute(convId, otherUid)
                    )
                },
                onNewChatClick  = { navController.navigate(Screen.NewChat.route) },
                onProfileClick  = { navController.navigate(Screen.Profile.selfRoute()) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) }
            )
        }

        // ── Conversation ──────────────────────────────────────────────────
        composable(
            route     = Screen.Conversation.route,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.StringType },
                navArgument("otherUserId")    { type = NavType.StringType }
            )
        ) {
            ConversationScreen(
                viewModel      = hiltViewModel(),
                onBack         = { navController.popBackStack() },
                onProfileClick = { uid -> navController.navigate(Screen.Profile.createRoute(uid)) }
            )
        }

        // ── New Chat ──────────────────────────────────────────────────────
        composable(Screen.NewChat.route) {
            NewChatScreen(
                viewModel              = hiltViewModel(),
                onBack                 = { navController.popBackStack() },
                onConversationOpened   = { convId, otherUid ->
                    navController.navigate(Screen.Conversation.createRoute(convId, otherUid)) {
                        popUpTo(Screen.NewChat.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Profile ───────────────────────────────────────────────────────
        composable(
            route     = Screen.Profile.route,
            arguments = listOf(navArgument("uid") { type = NavType.StringType })
        ) {
            ProfileScreen(
                viewModel = hiltViewModel(),
                onBack    = { navController.popBackStack() }
            )
        }

        // ── Settings ──────────────────────────────────────────────────────
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel    = hiltViewModel(),
                onBack       = { navController.popBackStack() },
                onSignedOut  = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
