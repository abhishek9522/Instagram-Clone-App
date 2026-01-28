package com.instagram

// basic android
import android.graphics.Color
import android.os.Bundle
// activity + jetpack compose
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.auth.FirebaseAuth
import com.instagram.presentation.screens.AppNavigationScreen
import com.instagram.theme.InstagramCloneTheme
import com.instagram.viewmodels.MainViewModel
// hilt dependency
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint //hilt call
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    @Inject
    lateinit var firebaseAuth: FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // ui setup
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = lightScrim,
                darkScrim = darkScrim,
            ),
        )
        splashScreen.setKeepOnScreenCondition { mainViewModel.uiState.value.loading }
        // start jetpack compose ui
        setContent {
            InstagramCloneTheme {
                AppNavigationScreen(mainViewModel)
            }
        }
    }


    private val lightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
    private val darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

        }

