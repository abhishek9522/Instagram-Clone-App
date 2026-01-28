package com.instagram.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.*
import com.instagram.navigation.*
import com.instagram.viewmodels.MainViewModel

@Composable
fun AppNavigationScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.loading) {
        CircularProgressIndicator()
        return
    }

    // 🔥 NavController REMEMBER (VERY IMPORTANT)
    val navController = rememberNavController()

    // 🔥 startDestination ONLY ONCE
    val startDestination = remember(uiState.isUserLoggedIn) {
        if (uiState.isUserLoggedIn) {
            MainNavRoutes.UserFeedScreen
        } else {
            AuthNavRoutes.LoginScreen
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val routesWithNavBar = listOf(
        MainNavRoutes.UserFeedScreen::class.java.canonicalName,
        MainNavRoutes.SearchScreen::class.java.canonicalName,
        MainNavRoutes.ProfileScreen::class.java.canonicalName,
        MainNavRoutes.NotificationScreen::class.java.canonicalName,
        MainNavRoutes.ChatListScreen::class.java.canonicalName
    )

    val showBottomBar = routesWithNavBar.any { currentRoute == it }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(visible = showBottomBar) {
                BottomNavBar(navController, currentRoute)
            }
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            authNavGraph(navController)
            mainNavGraph(navController)
        }
    }
}
