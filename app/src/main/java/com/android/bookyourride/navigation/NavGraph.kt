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
import com.android.bookyourride.ui.nickname.NicknameScreen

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
        composable(
            "nickname/{label}/{locationName}/{aqi}",
            arguments = listOf(
                navArgument("label") { type = NavType.StringType },
                navArgument("locationName") { type = NavType.StringType },
                navArgument("aqi") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val label = backStackEntry.arguments?.getString("label") ?: ""
            val locationName = backStackEntry.arguments?.getString("locationName") ?: ""
            val aqi = backStackEntry.arguments?.getInt("aqi") ?: 0
            NicknameScreen(
                navController = navController,
                label = label,
                locationName = locationName,
                aqi = aqi
            )
        }
        composable("history") {
            HistoryScreen(navController = navController)
        }
    }
}
