package com.android.bookyourride.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.android.bookyourride.ui.bookingsummary.BookingSummaryScreen
import com.android.bookyourride.ui.history.HistoryScreen
import com.android.bookyourride.ui.home.HomeScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController = navController)
        }
        composable(
            "bookingSummary/{bookingId}",
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) {
            BookingSummaryScreen(navController = navController)
        }
        composable("history") {
            HistoryScreen(navController = navController)
        }
    }
}
