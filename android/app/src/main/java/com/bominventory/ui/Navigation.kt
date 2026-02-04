package com.bominventory.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bominventory.R
import com.bominventory.ui.screens.component.ComponentDetailScreen
import com.bominventory.ui.screens.component.ComponentListScreen
import com.bominventory.ui.screens.import_data.ImportScreen
import com.bominventory.ui.screens.project.ProjectListScreen
import com.bominventory.ui.screens.scanner.ScannerScreen
import com.bominventory.ui.screens.settings.SettingsScreen

sealed class Screen(
    val route: String,
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Inventory : Screen(
        route = "inventory",
        titleRes = R.string.nav_inventory,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2
    )
    
    object Projects : Screen(
        route = "projects",
        titleRes = R.string.nav_projects,
        selectedIcon = Icons.Filled.Folder,
        unselectedIcon = Icons.Outlined.Folder
    )
    
    object Scanner : Screen(
        route = "scanner",
        titleRes = R.string.nav_scanner,
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt
    )
    
    object Import : Screen(
        route = "import",
        titleRes = R.string.nav_import,
        selectedIcon = Icons.Filled.Upload,
        unselectedIcon = Icons.Outlined.Upload
    )
    
    object Settings : Screen(
        route = "settings",
        titleRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
    
    object ComponentDetail : Screen(
        route = "component/{componentId}",
        titleRes = R.string.nav_inventory,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2
    ) {
        fun createRoute(componentId: Long) = "component/$componentId"
    }
}

val bottomNavItems = listOf(
    Screen.Inventory,
    Screen.Projects,
    Screen.Scanner,
    Screen.Import,
    Screen.Settings
)

@Composable
fun BomInventoryNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { 
                        it.route == screen.route 
                    } == true
                    
                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = stringResource(screen.titleRes)
                            )
                        },
                        label = { Text(stringResource(screen.titleRes)) },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Inventory.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Inventory.route) {
                ComponentListScreen(
                    onComponentClick = { componentId ->
                        navController.navigate(Screen.ComponentDetail.createRoute(componentId))
                    },
                    onAddClick = {
                        navController.navigate(Screen.ComponentDetail.createRoute(-1))
                    }
                )
            }
            
            composable(Screen.Projects.route) {
                ProjectListScreen()
            }
            
            composable(Screen.Scanner.route) {
                ScannerScreen(
                    onComponentScanned = { componentId ->
                        navController.navigate(Screen.ComponentDetail.createRoute(componentId))
                    }
                )
            }
            
            composable(Screen.Import.route) {
                ImportScreen()
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen()
            }
            
            composable(
                route = Screen.ComponentDetail.route,
                arguments = listOf(
                    navArgument("componentId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                val componentId = backStackEntry.arguments?.getLong("componentId") ?: -1
                ComponentDetailScreen(
                    componentId = componentId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
