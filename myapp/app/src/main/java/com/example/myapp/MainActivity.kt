package com.example.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapp.ui.navigation.AppBottomNavigationBar
import com.example.myapp.ui.navigation.AppNavigation
import com.example.myapp.ui.theme.MyappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyappTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    // ດຶງຂໍ້ມູນເສັ້ນທາງປັດຈຸບັນເພື່ອກວດສອບ
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentParentRoute = navBackStackEntry?.destination?.parent?.route

    // ກໍານົດວ່າຈະໃຫ້ສະແດງ Bottom Bar ຫຼືບໍ່
    val showBottomBar = currentParentRoute == "main"

    Scaffold(
        bottomBar = {
            // <<<<<<<<<<<< ສະແດງ Bottom Bar ສະເພາະເມື່ອ showBottomBar ເປັນ true <<<<<<<<<<<<
            if (showBottomBar) {
                AppBottomNavigationBar(navController = navController)
            }
        }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
