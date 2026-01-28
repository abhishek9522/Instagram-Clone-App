package com.instagram.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.instagram.navigation.MainNavRoutes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String?
) {
    val items = listOf(
        BottomNavItem("Home", Icons.Default.Home, MainNavRoutes.UserFeedScreen),
        BottomNavItem("Search", Icons.Default.Search, MainNavRoutes.SearchScreen),

        // 👇 Chat ko Profile ki jagah laya
        BottomNavItem("Chat", Icons.Default.Chat, MainNavRoutes.ChatListScreen),

        BottomNavItem("Notify", Icons.Default.Notifications, MainNavRoutes.NotificationScreen),

        // 👇 Profile ko last me shift kiya
        BottomNavItem("Profile", Icons.Default.Person, MainNavRoutes.ProfileScreen)
    )

    NavigationBar {
        items.forEach { item ->
            val selected = currentRoute == item.route::class.java.canonicalName

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: Any
)
