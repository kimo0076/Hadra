package com.whidpdonk.hadre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.whidpdonk.hadre.data.repository.AuthRepository
import com.whidpdonk.hadre.presentation.navigation.HadreNavGraph
import com.whidpdonk.hadre.presentation.theme.BackgroundBase
import com.whidpdonk.hadre.presentation.theme.HadreTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            HadreTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = BackgroundBase) {
                    val navController = rememberNavController()
                    HadreNavGraph(
                        navController  = navController,
                        authRepository = authRepository
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (authRepository.isLoggedIn) {
            MainScope().launch { authRepository.updatePresenceOnline() }
        }
    }

    override fun onStop() {
        super.onStop()
        if (authRepository.isLoggedIn) {
            MainScope().launch { authRepository.updatePresenceOffline() }
        }
    }
}
