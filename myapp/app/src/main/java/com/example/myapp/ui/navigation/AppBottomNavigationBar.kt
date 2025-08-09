package com.example.myapp.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AppBottomNavigationBar(navController: NavController) {
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        // ປຸ່ມທີ 1: ໜ້າຫຼັກ
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Dashboard, contentDescription = "ໜ້າຫຼັກ") },
            label = { Text("ໜ້າຫຼັກ") },
            selected = currentRoute == "dashboard", // ຈະເປັນສີເຂັ້ມເມື່ອຢູ່ໜ້ານີ້
            onClick = {
                navController.navigate("dashboard") {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
        )
        // ປຸ່ມທີ 2: ປະຫວັດ
        NavigationBarItem(
            icon = { Icon(Icons.Filled.History, contentDescription = "ປະຫວັດ") },
            label = { Text("ປະຫວັດ") },
            selected = currentRoute == "history",
            onClick = {
                navController.navigate("history") {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
        )
        // ປຸ່ມທີ 3: ລາຍງານ
        NavigationBarItem(
            icon = { Icon(Icons.Filled.Assessment, contentDescription = "ລາຍງານ") },
            label = { Text("ລາຍງານ") },
            selected = currentRoute == "reports",
            onClick = {
                navController.navigate("reports") {
                    popUpTo(navController.graph.startDestinationId)
                    launchSingleTop = true
                }
            }
        )
    }
}
