package com.cursokotlin.contactos_app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cursokotlin.contactos_app.viewmodel.ContactViewModel
import com.cursokotlin.contactos_app.ui.screen.detail.ContactDetailScreen
import com.cursokotlin.contactos_app.ui.screen.form.ContactFormScreen
import com.cursokotlin.contactos_app.ui.screen.list.ContactListScreen

sealed class Screen(val route: String) {
    data object List : Screen("list")
    data object Detail : Screen("detail/{contactId}") {
        fun createRoute(contactId: Int) = "detail/$contactId"
    }
    data object Form : Screen("form?contactId={contactId}") {
        fun createRoute(contactId: Int? = null): String {
            return if (contactId == null) "form" else "form?contactId=$contactId"
        }
    }
}

@Composable
fun AppNavigation(
    viewModel: ContactViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.List.route
    ) {
        composable(Screen.List.route) {
            ContactListScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("contactId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("contactId") ?: 0
            ContactDetailScreen(
                navController = navController,
                viewModel = viewModel,
                contactId = id
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("contactId") ?: 0
            ContactFormScreen(
                navController = navController,
                viewModel = viewModel,
                contactId = id
            )
        }
    }
}