package com.devsstream.cafpos.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.devsstream.cafpos.feature.order.OrdersScreen
import com.devsstream.cafpos.feature.order.PosScreen
import com.devsstream.cafpos.feature.sales.SummaryScreen

sealed class CafPosRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Pos : CafPosRoute("pos", "POS", Icons.Default.PointOfSale)
    data object Orders : CafPosRoute("orders", "Orders", Icons.Default.ReceiptLong)
    data object Summary : CafPosRoute("summary", "Summary", Icons.Default.BarChart)
}

@Composable
fun CafPosNavHost() {
    val navController = rememberNavController()
    val items = listOf(CafPosRoute.Pos, CafPosRoute.Orders, CafPosRoute.Summary)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CafPosRoute.Pos.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CafPosRoute.Pos.route) { PosScreen() }
            composable(CafPosRoute.Orders.route) { OrdersScreen() }
            composable(CafPosRoute.Summary.route) { SummaryScreen() }
        }
    }
}
