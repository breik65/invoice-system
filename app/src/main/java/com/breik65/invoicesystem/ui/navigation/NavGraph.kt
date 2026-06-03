package com.breik65.invoicesystem.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.breik65.invoicesystem.ui.screens.clients.ClientListScreen
import com.breik65.invoicesystem.ui.screens.clients.ClientFormScreen
import com.breik65.invoicesystem.ui.screens.invoices.InvoiceListScreen
import com.breik65.invoicesystem.ui.screens.invoices.InvoiceFormScreen
import com.breik65.invoicesystem.ui.screens.invoices.InvoiceDetailScreen
import com.breik65.invoicesystem.ui.screens.products.ProductListScreen
import com.breik65.invoicesystem.ui.screens.products.ProductFormScreen
import com.breik65.invoicesystem.ui.screens.reports.ReportScreen
import com.breik65.invoicesystem.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String) {
    object ClientList : Screen("clients")
    object ClientForm : Screen("clients/form?id={id}") {
        fun route(id: Long? = null) = if (id != null) "clients/form?id=$id" else "clients/form"
    }
    object InvoiceList : Screen("invoices")
    object InvoiceForm : Screen("invoices/form?id={id}") {
        fun route(id: Long? = null) = if (id != null) "invoices/form?id=$id" else "invoices/form"
    }
    object InvoiceDetail : Screen("invoices/{id}") {
        fun route(id: Long) = "invoices/$id"
    }
    object ProductList : Screen("products")
    object ProductForm : Screen("products/form?id={id}") {
        fun route(id: Long? = null) = if (id != null) "products/form?id=$id" else "products/form"
    }
    object Reports : Screen("reports")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.InvoiceList.route) {
        composable(Screen.ClientList.route) {
            ClientListScreen(navController)
        }
        composable(
            Screen.ClientForm.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { back ->
            ClientFormScreen(navController, back.arguments?.getLong("id").takeIf { it != -1L })
        }
        composable(Screen.InvoiceList.route) {
            InvoiceListScreen(navController)
        }
        composable(
            Screen.InvoiceForm.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { back ->
            InvoiceFormScreen(navController, back.arguments?.getLong("id").takeIf { it != -1L })
        }
        composable(
            Screen.InvoiceDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { back ->
            InvoiceDetailScreen(navController, back.arguments!!.getLong("id"))
        }
        composable(Screen.ProductList.route) {
            ProductListScreen(navController)
        }
        composable(
            Screen.ProductForm.route,
            arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
        ) { back ->
            ProductFormScreen(navController, back.arguments?.getLong("id").takeIf { it != -1L })
        }
        composable(Screen.Reports.route) {
            ReportScreen(navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController)
        }
    }
}
