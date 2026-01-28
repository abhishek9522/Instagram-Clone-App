package com.instagram.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.instagram.presentation.screens.chatScreens.ChatScreen
import com.instagram.presentation.screens.postScreens.AllPostsScreen
import com.instagram.presentation.screens.postScreens.CreatePostScreen
import com.instagram.presentation.screens.searchScreens.SearchScreen
import com.instagram.presentation.screens.userScreens.NotificationsScreen
import com.instagram.presentation.screens.userScreens.ProfileScreen
import com.instagram.presentation.screens.userScreens.UpdateProfileScreen

fun NavGraphBuilder.mainNavGraph(navController: NavController) {

    composable<MainNavRoutes.UserFeedScreen> {
        AllPostsScreen(
            navigateTo = { navController.navigate(it) }
        )
    }

    composable<MainNavRoutes.SearchScreen> {
        SearchScreen()
    }

    composable<MainNavRoutes.ChatListScreen> {
        ChatScreen()
    }

    composable<MainNavRoutes.NotificationScreen> {
        NotificationsScreen()
    }

    composable<MainNavRoutes.ProfileScreen> {
        ProfileScreen(
            navigateTo = { navController.navigate(it) },
            onSignOut = {
                navController.navigate(AuthNavRoutes.LoginScreen) {
                    popUpTo(0) {
                        inclusive = true
                    }
                }
            }
        )
    }

    composable<MainNavRoutes.CreatePostScreen> {
        CreatePostScreen(
            navigateUp = { navController.navigateUp() }
        )
    }

    composable<MainNavRoutes.UpdateScreen> {
        UpdateProfileScreen(
            navigateTo = { navController.navigate(it) }
        )
    }
}
