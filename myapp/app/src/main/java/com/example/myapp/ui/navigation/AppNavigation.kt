package com.example.myapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.example.myapp.ui.screens.*

// ໂຄງສ້າງ Navigation ຫຼັກ
@Composable
fun AppNavigation(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        // <<<<<<<<<<<< ປ່ຽນຈຸດເລີ່ມຕົ້ນມາເປັນ "auth" <<<<<<<<<<<<
        startDestination = "auth",
        modifier = modifier
    ) {
        // ກຣາຟຂອງໜ້າຈໍ Authentication
        authGraph(navController)

        // ກຣາຟຂອງໜ້າຈໍຫຼັກໃນແອັບ
        mainGraph(navController)
    }
}

// ກຸ່ມໜ້າຈໍສຳລັບການລັອກອິນ (Nested Graph)
fun NavGraphBuilder.authGraph(navController: NavHostController) {
    navigation(startDestination = "auth_check", route = "auth") {
        composable("auth_check") { AuthCheckScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
    }
}

// ກຸ່ມໜ້າຈໍຫຼັກຂອງແອັບ (Nested Graph)
fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    navigation(startDestination = "dashboard", route = "main") {
        composable("dashboard") { DashboardScreen(navController) }
        composable("add_transaction") { AddTransactionScreen(navController) }
        composable("history") { TransactionHistoryScreen(navController) }
        composable("reports") { ReportsScreen(navController) }
    }
}
