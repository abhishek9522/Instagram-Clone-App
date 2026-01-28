package com.instagram.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.instagram.presentation.screens.authScreens.LoginScreen
import com.instagram.presentation.screens.authScreens.RegisterScreen
import com.instagram.presentation.screens.authScreens.ResetPassword

fun NavGraphBuilder.authNavGraph(navController: NavHostController) {

    composable<AuthNavRoutes.LoginScreen> {
        LoginScreen(
            navigateTo = { route ->
                navController.navigate(route)
            }
        )
    }

    composable<AuthNavRoutes.RegisterScreen> {
        RegisterScreen(
            navigateTo = { navController.navigate(it) },
            navigateToUpdate = {
                navController.navigate(MainNavRoutes.UpdateScreen) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = true
                    }
                }
            }
        )
    }

    composable<AuthNavRoutes.PasswordScreen> {
        ResetPassword(
            navigateBack = { navController.popBackStack() }
        )
    }
}
